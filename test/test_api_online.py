"""
在线用户管理接口测试
链路：登录产生在线用户 → 查询在线列表 → 踢人下线 → 封禁 → 解封
"""
import pytest
from conftest import register_cleanup, unique, DBHelper, ApiClient


class TestOnlineUser:
    """在线用户管理测试"""

    _username = unique("online")
    _password = "Test@12345"
    _user_id = None
    _user_token = None

    def test_01_setup_user(self, api: ApiClient, db: DBHelper):
        """前置：注册并登录一个测试用户"""
        api.post("/auth/register", json={
            "username": self._username, "password": self._password
        })
        row = db.query_one(
            "SELECT id FROM sys_user WHERE username=%s AND deleted=0",
            (self._username,))
        TestOnlineUser._user_id = row["id"]

        resp = api.post("/auth/login", json={
            "username": self._username, "password": self._password
        })
        assert resp.json()["code"] == 200
        TestOnlineUser._user_token = resp.json()["data"]["accessToken"]

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_user_role WHERE user_id=%s", (TestOnlineUser._user_id,))
            d.execute("DELETE FROM sys_user WHERE id=%s", (TestOnlineUser._user_id,))
            d.close()
        register_cleanup(cleanup)

    def test_02_online_list(self, admin_api: ApiClient):
        """正向：在线用户列表"""
        resp = admin_api.get("/system/online/list")
        data = resp.json()
        assert data["code"] == 200
        assert isinstance(data["data"], list)

    def test_03_online_list_no_token(self, api: ApiClient):
        """安全：无 Token 查询在线列表应失败"""
        resp = api.get("/system/online/list")
        assert resp.json()["code"] != 200

    def test_04_kickout(self, admin_api: ApiClient):
        """正向：踢人下线"""
        resp = admin_api.post(f"/system/online/kickout/{self._user_id}")
        assert resp.json()["code"] == 200

    def test_05_verify_kicked(self, api: ApiClient):
        """验证：被踢用户 Token 已失效"""
        api.headers = {"Authorization": self._user_token}
        resp = api.get("/user/info")
        assert resp.json()["code"] != 200

    def test_06_ban_user(self, admin_api: ApiClient):
        """正向：封禁用户"""
        resp = admin_api.post(f"/system/online/ban/{self._user_id}", params={"seconds": 60})
        assert resp.json()["code"] == 200

    def test_07_banned_cannot_login(self, api: ApiClient):
        """验证：被封禁用户无法登录"""
        resp = api.post("/auth/login", json={
            "username": self._username, "password": self._password
        })
        assert resp.json()["code"] != 200

    def test_08_unban_user(self, admin_api: ApiClient):
        """正向：解封用户"""
        resp = admin_api.post(f"/system/online/unban/{self._user_id}")
        assert resp.json()["code"] == 200

    def test_09_login_after_unban(self, api: ApiClient):
        """验证：解封后可正常登录"""
        resp = api.post("/auth/login", json={
            "username": self._username, "password": self._password
        })
        assert resp.json()["code"] == 200
