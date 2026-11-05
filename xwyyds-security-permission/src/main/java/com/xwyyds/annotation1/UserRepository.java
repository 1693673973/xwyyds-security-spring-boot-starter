package com.xwyyds.annotation1;

@RoledAccessControl("ADMIN")
@DataPermissionControl(resource = "user")
public interface UserRepository {

    @PermissionAccessControl({"user:write", "role:read"})
    boolean save(User user);//内部可能执行增删改等操作，甚至调用多个Mapper，此时进行数据权限控制应该下沉到这些Mapper内部，因此在该方法上添加DataPermissionControl注解是没有意义的

    @PermissionAccessControl("user:read")
    @DataPermissionControl("read")//需要对该动作进行数据权限控制，该方法是针对user资源的read操作
    User get(long userId);

    @PermissionAccessControl("user:delete")
    boolean delete(long userId);

    record User(long id, String name) {
    }
}
