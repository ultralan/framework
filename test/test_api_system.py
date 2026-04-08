"""
系统模块接口测试 - RBAC 全链路
链路：创建权限 → 创建角色 → 角色分配权限 → 注册用户 → 用户分配角色 → 查询验证 → 逐级清理
"""
import pytest
from conftest import register_cleanup, unique, DBHelper, ApiClient


class TestRBACLifecycle:
    """RBAC 全链路联调测试"""

    _perm_id = None
    _perm_key = unique("perm")
    _role_id = None
    _role_key = unique("role")
    _user_id = None
    _username = unique("rbac")
    _password = "Test@12345"

    # ---- 权限 ----

    def test_01_create_permission(self, admin_api: ApiClient, db: DBHelper):
        """正向：新增权限，DB 校验"""
        resp = admin_api.post("/system/permission", json={
            "permKey": self._perm_key, "permName": "测试权限"
        })
        assert resp.json()["code"] == 200, resp.json()
        row = db.query_one("SELECT id FROM sys_permission WHERE perm_key=%s AND deleted=0", (self._perm_key,))
        assert row is not None
        TestRBACLifecycle._perm_id = row["id"]

    def test_02_create_permission_no_token(self, api: ApiClient):
        """安全：无 Token 创建权限应失败"""
        resp = api.post("/system/permission", json={"permKey": unique("x"), "permName": "x"})
        assert resp.json()["code"] != 200

    def test_03_list_permissions(self, admin_api: ApiClient):
        """正向：权限列表包含新建权限"""
        resp = admin_api.get("/system/permission/list")
        data = resp.json()
        assert data["code"] == 200
        assert self._perm_key in [p["permKey"] for p in data["data"]]

    def test_04_update_permission(self, admin_api: ApiClient, db: DBHelper):
        """正向：修改权限名称，DB 校验"""
        resp = admin_api.put(f"/system/permission/{self._perm_id}", json={
            "permKey": self._perm_key, "permName": "测试权限_改"
        })
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT perm_name FROM sys_permission WHERE id=%s AND deleted=0", (self._perm_id,))
        assert row["perm_name"] == "测试权限_改"

    # ---- 角色 ----

    def test_05_create_role(self, admin_api: ApiClient, db: DBHelper):
        """正向：新增角色，DB 校验"""
        resp = admin_api.post("/system/role", json={
            "roleKey": self._role_key, "roleName": "测试角色", "status": 1
        })
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT id FROM sys_role WHERE role_key=%s AND deleted=0", (self._role_key,))
        assert row is not None
        TestRBACLifecycle._role_id = row["id"]

    def test_06_role_page(self, admin_api: ApiClient):
        """正向：分页查询角色"""
        resp = admin_api.get("/system/role/page", params={"pageNum": 1, "pageSize": 10})
        assert resp.json()["code"] == 200
        assert resp.json()["data"]["total"] >= 1

    def test_07_role_list(self, admin_api: ApiClient):
        """正向：全量角色列表包含新建角色"""
        resp = admin_api.get("/system/role/list")
        data = resp.json()
        assert data["code"] == 200
        assert self._role_key in [r["roleKey"] for r in data["data"]]

    def test_08_update_role(self, admin_api: ApiClient, db: DBHelper):
        """正向：修改角色名称，DB 校验"""
        resp = admin_api.put(f"/system/role/{self._role_id}", json={
            "roleKey": self._role_key, "roleName": "测试角色_改", "status": 1
        })
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT role_name FROM sys_role WHERE id=%s AND deleted=0", (self._role_id,))
        assert row["role_name"] == "测试角色_改"

    # ---- 分配 ----

    def test_09_assign_perms_to_role(self, admin_api: ApiClient, db: DBHelper):
        """正向：给角色分配权限，DB 校验关联表"""
        resp = admin_api.put(f"/system/role/{self._role_id}/permissions", json=[self._perm_id])
        assert resp.json()["code"] == 200
        row = db.query_one(
            "SELECT id FROM sys_role_permission WHERE role_id=%s AND permission_id=%s AND deleted=0",
            (self._role_id, self._perm_id))
        assert row is not None

    def test_10_register_user(self, api: ApiClient, db: DBHelper):
        """正向：注册测试用户"""
        resp = api.post("/auth/register", json={
            "username": self._username, "password": self._password
        })
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT id FROM sys_user WHERE username=%s AND deleted=0", (self._username,))
        TestRBACLifecycle._user_id = row["id"]

    def test_11_assign_roles_to_user(self, admin_api: ApiClient, db: DBHelper):
        """正向：给用户分配角色，DB 校验"""
        resp = admin_api.put(f"/system/user/{self._user_id}/roles", json=[self._role_id])
        assert resp.json()["code"] == 200
        row = db.query_one(
            "SELECT id FROM sys_user_role WHERE user_id=%s AND role_id=%s AND deleted=0",
            (self._user_id, self._role_id))
        assert row is not None

    # ---- 用户查询 ----

    def test_12_user_page(self, admin_api: ApiClient):
        """正向：分页查询用户"""
        resp = admin_api.get("/system/user/page", params={"pageNum": 1, "pageSize": 10})
        assert resp.json()["code"] == 200
        assert resp.json()["data"]["total"] >= 1

    def test_13_user_detail(self, admin_api: ApiClient):
        """正向：查询用户详情"""
        resp = admin_api.get(f"/system/user/{self._user_id}")
        data = resp.json()
        assert data["code"] == 200
        assert data["data"]["username"] == self._username

    def test_14_update_user(self, admin_api: ApiClient, db: DBHelper):
        """正向：修改用户昵称，DB 校验"""
        resp = admin_api.put(f"/system/user/{self._user_id}", json={"nickname": "RBAC改名"})
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT nickname FROM sys_user WHERE id=%s AND deleted=0", (self._user_id,))
        assert row["nickname"] == "RBAC改名"

    def test_15_reset_password(self, admin_api: ApiClient):
        """正向：重置用户密码"""
        resp = admin_api.put(f"/system/user/{self._user_id}/resetPwd")
        assert resp.json()["code"] == 200

    # ---- 清理（逆序） ----

    def test_90_delete_user(self, admin_api: ApiClient, db: DBHelper):
        """清理：删除测试用户，DB 校验逻辑删除"""
        resp = admin_api.delete(f"/system/user/{self._user_id}")
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT deleted FROM sys_user WHERE id=%s", (self._user_id,))
        assert row["deleted"] == 1

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_user_role WHERE user_id=%s", (TestRBACLifecycle._user_id,))
            d.execute("DELETE FROM sys_user WHERE id=%s", (TestRBACLifecycle._user_id,))
            d.close()
        register_cleanup(cleanup)

    def test_91_delete_role(self, admin_api: ApiClient, db: DBHelper):
        """清理：删除测试角色，DB 校验"""
        resp = admin_api.delete(f"/system/role/{self._role_id}")
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT deleted FROM sys_role WHERE id=%s", (self._role_id,))
        assert row["deleted"] == 1

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_role_permission WHERE role_id=%s", (TestRBACLifecycle._role_id,))
            d.execute("DELETE FROM sys_role WHERE id=%s", (TestRBACLifecycle._role_id,))
            d.close()
        register_cleanup(cleanup)

    def test_92_delete_permission(self, admin_api: ApiClient, db: DBHelper):
        """清理：删除测试权限，DB 校验"""
        resp = admin_api.delete(f"/system/permission/{self._perm_id}")
        assert resp.json()["code"] == 200
        row = db.query_one("SELECT deleted FROM sys_permission WHERE id=%s", (self._perm_id,))
        assert row["deleted"] == 1

        def cleanup():
            d = DBHelper()
            d.execute("DELETE FROM sys_permission WHERE id=%s", (TestRBACLifecycle._perm_id,))
            d.close()
        register_cleanup(cleanup)
