package com.xwyyds.annotation1;

import java.util.Collection;

@RoledAccessControl("ADMIN")
@DataPermissionControl(resource = "tb_user", mode = DataPermissionControl.Mode.SOURCE)//表示类里面的所有动作，都是限定了数据范围的，都是对tb_user资源进行数据范围限定
public interface UserMapper {

    @PermissionAccessControl(hasPermissions = {"tb_user:read", "userInfo:read"})
    @DataPermissionControl("read")
//表示需要对该动作进行数据权限控制，控制之前你需要告诉我当前是针对哪个资源的什么操作
    Collection<UserDO> getAll();

    @PermissionAccessControl("tb_user:delete")
    @DataPermissionControl("delete")
    void deleteUser(long userId);

    record UserDO(String name) {
    }
}




