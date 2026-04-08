"""
认证模块接口测试
链路：注册 → 登录 → 获取信息 → 刷新令牌 → 登出 → 验证已登出
"""
import pytest
from conftest import register_cleanup, unique, DBHelper, ApiClient


class TestAuthLifecycle:
    """认证全链路联调测试"""

    _username = unique("auth")
    _password = "Test@12345"
    _user_id = None
    _access_token = None
    _refresh_token = None

    def test_01_register(self, api: ApiClient, db: DBHelper):
        """正向：注册新用户，DB 校验落库"""
        resp = api.post("/auth/register", json={
            "username": self._username, "password": self._password, "nickname": "测试用户"
        })
        data = resp.json()
        assert data["code"] == 200, data

        row = db.query_one("SELECT id, nickname, deleted FROM sys_user WHERE username=%s", (self._username,))
        assert row is not None
        assert row["deleted"] == 0
        TestAuthLifecycle._user_id = row["id"]

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_user_role WHERE user_id=%s", (TestAuthLifecycle._user_id,))
            d.execute("DELETE FROM sys_user WHERE id=%s", (TestAuthLifecycle._user_id,))
            d.close()
        register_cleanup(cleanup)

    def test_02_register_duplicate(self, api: ApiClient):
        """逆向：重复用户名注册应失败"""
        resp = api.post("/auth/register", json={
            "username": self._username, "password": self._password
        })
        assert resp.json()["code"] != 200

    def test_03_register_short_password(self, api: ApiClient):
        """逆向：密码过短应失败"""
        resp = api.post("/auth/register", json={
            "username": unique("short"), "password": "123"
        })
        assert resp.json()["code"] != 200

    def test_04_register_short_username(self, api: ApiClient):
        """逆向：用户名过短应失败"""
        resp = api.post("/auth/register", json={
            "username": "ab", "password": "123456"
        })
        assert resp.json()["code"] != 200

    def test_05_login(self, api: ApiClient):
        """正向：登录获取双 Token"""
        resp = api.post("/auth/login", json={
            "username": self._username, "password": self._password
        })
        data = resp.json()
        assert data["code"] == 200, data
        assert "accessToken" in data["data"]
        assert "refreshToken" in data["data"]
        TestAuthLifecycle._access_token = data["data"]["accessToken"]
        TestAuthLifecycle._refresh_token = data["data"]["refreshToken"]

    def test_06_login_wrong_password(self, api: ApiClient):
        """逆向：错误密码登录应失败"""
        resp = api.post("/auth/login", json={
            "username": self._username, "password": "wrong_pwd"
        })
        assert resp.json()["code"] != 200

    def test_07_get_user_info(self, api: ApiClient):
        """正向：携带 Token 获取当前用户信息"""
        api.headers = {"Authorization": self._access_token}
        resp = api.get("/user/info")
        data = resp.json()
        assert data["code"] == 200, data
        assert data["data"]["username"] == self._username

    def test_08_get_user_info_no_token(self, api: ApiClient):
        """安全：未携带 Token 应失败"""
        resp = api.get("/user/info")
        assert resp.json()["code"] != 200

    def test_09_refresh_token(self, api: ApiClient):
        """正向：使用 refreshToken 刷新获取新 Token"""
        resp = api.post("/auth/refresh", json={
            "refreshToken": self._refresh_token
        })
        data = resp.json()
        assert data["code"] == 200, data
        assert "accessToken" in data["data"]
        TestAuthLifecycle._access_token = data["data"]["accessToken"]
        TestAuthLifecycle._refresh_token = data["data"]["refreshToken"]

    def test_10_refresh_token_invalid(self, api: ApiClient):
        """逆向：无效 refreshToken 应失败"""
        resp = api.post("/auth/refresh", json={
            "refreshToken": "invalid_token_value"
        })
        assert resp.json()["code"] != 200

    def test_11_logout(self, api: ApiClient):
        """正向：登出"""
        api.headers = {"Authorization": self._access_token}
        resp = api.post("/auth/logout")
        assert resp.json()["code"] == 200

    def test_12_access_after_logout(self, api: ApiClient):
        """安全：登出后旧 Token 应失效"""
        api.headers = {"Authorization": self._access_token}
        resp = api.get("/user/info")
        assert resp.json()["code"] != 200
