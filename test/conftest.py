"""
共享 Fixtures：DBHelper、ApiClient（带调用记录）、管理员登录、数据清理、报告钩子
"""
import json
import pymysql
import requests
import pytest
import uuid
from pytest_html import extras

BASE_URL = "http://localhost:8888"
DB_CONFIG = dict(host="localhost", port=3306, user="root", password="123456",
                 database="framework", charset="utf8mb4", cursorclass=pymysql.cursors.DictCursor)


class DBHelper:
    def __init__(self):
        self.conn = pymysql.connect(**DB_CONFIG)

    def query(self, sql, args=None):
        with self.conn.cursor() as cur:
            cur.execute(sql, args)
            return cur.fetchall()

    def query_one(self, sql, args=None):
        with self.conn.cursor() as cur:
            cur.execute(sql, args)
            return cur.fetchone()

    def execute(self, sql, args=None):
        with self.conn.cursor() as cur:
            cur.execute(sql, args)
            self.conn.commit()

    def close(self):
        self.conn.close()


class ApiClient:
    """HTTP 客户端，自动记录每次请求的 接口/入参/响应 供报告使用"""

    def __init__(self, headers=None):
        self.headers = headers or {}
        self.calls = []  # [{method, url, input, output, status_code}]

    def _req(self, method, path, **kwargs):
        url = f"{BASE_URL}{path}"
        req_input = kwargs.get("json") or kwargs.get("params") or kwargs.get("data") or None
        resp = requests.request(method, url, headers=self.headers, **kwargs)
        try:
            body = resp.json()
        except Exception:
            body = resp.text
        self.calls.append({
            "method": method.upper(),
            "url": path,
            "input": req_input,
            "output": body,
            "status_code": resp.status_code,
        })
        return resp

    def get(self, path, **kw):    return self._req("GET", path, **kw)
    def post(self, path, **kw):   return self._req("POST", path, **kw)
    def put(self, path, **kw):    return self._req("PUT", path, **kw)
    def delete(self, path, **kw): return self._req("DELETE", path, **kw)

    def last(self):
        return self.calls[-1] if self.calls else None


# ---------- Fixtures ----------

@pytest.fixture(scope="session")
def db():
    helper = DBHelper()
    yield helper
    helper.close()


@pytest.fixture(scope="session")
def admin_token():
    resp = requests.post(f"{BASE_URL}/auth/login", json={"username": "string", "password": "string"})
    data = resp.json()
    assert data["code"] == 200, f"管理员登录失败: {data}"
    return data["data"]["accessToken"]


@pytest.fixture(scope="session")
def admin_headers(admin_token):
    return {"Authorization": admin_token, "Content-Type": "application/json"}


@pytest.fixture
def api():
    """每条用例独立的无认证客户端"""
    return ApiClient()


@pytest.fixture
def admin_api(admin_headers):
    """每条用例独立的管理员客户端"""
    return ApiClient(headers=admin_headers)


# ---------- 数据清理 ----------
_cleanup_actions: list = []


def register_cleanup(fn):
    _cleanup_actions.append(fn)


@pytest.fixture(scope="session", autouse=True)
def global_teardown(db):
    yield
    for fn in reversed(_cleanup_actions):
        try:
            fn()
        except Exception as e:
            print(f"[CLEANUP WARN] {e}")


def unique(prefix="test"):
    return f"{prefix}_{uuid.uuid4().hex[:8]}"


# ---------- pytest-html 报告钩子：注入 API 调用详情 ----------

def _fmt(obj):
    if obj is None:
        return "-"
    if isinstance(obj, (dict, list)):
        return json.dumps(obj, ensure_ascii=False, indent=2)
    return str(obj)


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    if call.when != "call":
        return

    # 收集本条用例中所有 ApiClient 的调用记录
    calls = []
    for fixture_name in ("api", "admin_api"):
        client = item.funcargs.get(fixture_name)
        if client and hasattr(client, "calls"):
            calls.extend(client.calls)

    if not calls:
        return

    extra = getattr(report, "extra", [])
    for c in calls:
        html = (
            '<table style="border-collapse:collapse;width:100%;font-size:13px;margin:4px 0">'
            '<tr><th style="border:1px solid #ddd;padding:4px;width:80px;background:#f5f5f5">接口</th>'
            f'<td style="border:1px solid #ddd;padding:4px"><b>{c["method"]}</b> {c["url"]}</td></tr>'
            '<tr><th style="border:1px solid #ddd;padding:4px;background:#f5f5f5">请求入参</th>'
            f'<td style="border:1px solid #ddd;padding:4px"><pre>{_fmt(c["input"])}</pre></td></tr>'
            '<tr><th style="border:1px solid #ddd;padding:4px;background:#f5f5f5">实际响应</th>'
            f'<td style="border:1px solid #ddd;padding:4px"><pre>{_fmt(c["output"])}</pre></td></tr>'
            '<tr><th style="border:1px solid #ddd;padding:4px;background:#f5f5f5">期望结果</th>'
            f'<td style="border:1px solid #ddd;padding:4px">{c.get("expect", "见断言")}</td></tr>'
            '</table>'
        )
        extra.append(extras.html(html))
    report.extra = extra
