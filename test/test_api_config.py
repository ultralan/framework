"""
配置模块接口测试
链路：新增配置 → 列表查询 → 修改 → 删除 → DB校验
"""
import pytest
from conftest import register_cleanup, unique, DBHelper, ApiClient


class TestLlmConfigCRUD:
    """LLM 配置 CRUD 全链路"""

    _config_id = None
    _provider = unique("llm")

    def test_01_create(self, admin_api: ApiClient, db: DBHelper):
        """正向：新增 LLM 配置，DB 校验"""
        resp = admin_api.post("/system/llm-config", json={
            "provider": self._provider, "apiUrl": "https://api.example.com/v1",
            "apiKey": "sk-test-key", "model": "gpt-test", "enabled": 0, "remark": "自动化测试"
        })
        assert resp.json()["code"] == 200, resp.json()
        row = db.query_one(
            "SELECT id, enabled FROM sys_llm_config WHERE provider=%s AND deleted=0", (self._provider,))
        assert row is not None
        TestLlmConfigCRUD._config_id = row["id"]

    def test_02_create_missing_provider(self, admin_api: ApiClient):
        """逆向：缺少必填字段 provider 应失败"""
        resp = admin_api.post("/system/llm-config", json={"apiUrl": "https://x.com"})
        assert resp.json()["code"] != 200

    def test_03_list(self, admin_api: ApiClient):
        """正向：列表包含新建配置"""
        resp = admin_api.get("/system/llm-config/list")
        data = resp.json()
        assert data["code"] == 200
        assert self._provider in [c["provider"] for c in data["data"]]

    def test_04_update(self, admin_api: ApiClient, db: DBHelper):
        """正向：修改 LLM 配置，DB 校验"""
        resp = admin_api.put(f"/system/llm-config/{self._config_id}", json={
            "provider": self._provider, "remark": "已修改"
        })
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT remark FROM sys_llm_config WHERE id=%s AND deleted=0", (self._config_id,))
        assert row["remark"] == "已修改"

    def test_05_delete(self, admin_api: ApiClient, db: DBHelper):
        """正向：删除 LLM 配置（逻辑删除），DB 校验"""
        resp = admin_api.delete(f"/system/llm-config/{self._config_id}")
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT deleted FROM sys_llm_config WHERE id=%s", (self._config_id,))
        assert row["deleted"] == 1

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_llm_config WHERE id=%s", (TestLlmConfigCRUD._config_id,))
            d.close()
        register_cleanup(cleanup)

    def test_06_no_token(self, api: ApiClient):
        """安全：无 Token 访问 LLM 配置列表应失败"""
        resp = api.get("/system/llm-config/list")
        assert resp.json()["code"] != 200


class TestOssConfigCRUD:
    """OSS 配置 CRUD 全链路"""

    _config_id = None
    _provider = unique("oss")

    def test_01_create(self, admin_api: ApiClient, db: DBHelper):
        """正向：新增 OSS 配置，DB 校验"""
        resp = admin_api.post("/system/oss-config", json={
            "provider": self._provider, "endpoint": "https://oss.example.com",
            "region": "cn-test", "accessKey": "AK_TEST", "secretKey": "SK_TEST",
            "bucket": "test-bucket", "enabled": 0, "remark": "自动化测试"
        })
        assert resp.json()["code"] == 200, resp.json()
        row = db.query_one(
            "SELECT id FROM sys_oss_config WHERE provider=%s AND deleted=0",
            (self._provider,))
        assert row is not None
        TestOssConfigCRUD._config_id = row["id"]

    def test_02_create_missing_provider(self, admin_api: ApiClient):
        """逆向：缺少必填字段 provider 应失败"""
        resp = admin_api.post("/system/oss-config", json={"endpoint": "https://x.com"})
        assert resp.json()["code"] != 200

    def test_03_list(self, admin_api: ApiClient):
        """正向：列表包含新建配置"""
        resp = admin_api.get("/system/oss-config/list")
        data = resp.json()
        assert data["code"] == 200
        assert self._provider in [c["provider"] for c in data["data"]]

    def test_04_update(self, admin_api: ApiClient, db: DBHelper):
        """正向：修改 OSS 配置，DB 校验"""
        resp = admin_api.put(f"/system/oss-config/{self._config_id}", json={
            "provider": self._provider, "remark": "已修改"
        })
        assert resp.json()["code"] == 200
        row = db.query_one(
            "SELECT remark FROM sys_oss_config WHERE id=%s AND deleted=0", (self._config_id,))
        assert row["remark"] == "已修改"

    def test_05_delete(self, admin_api: ApiClient, db: DBHelper):
        """正向：删除 OSS 配置（逻辑删除），DB 校验"""
        resp = admin_api.delete(f"/system/oss-config/{self._config_id}")
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT deleted FROM sys_oss_config WHERE id=%s", (self._config_id,))
        assert row["deleted"] == 1

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_oss_config WHERE id=%s", (TestOssConfigCRUD._config_id,))
            d.close()
        register_cleanup(cleanup)

    def test_06_no_token(self, api: ApiClient):
        """安全：无 Token 访问 OSS 配置列表应失败"""
        resp = api.get("/system/oss-config/list")
        assert resp.json()["code"] != 200
