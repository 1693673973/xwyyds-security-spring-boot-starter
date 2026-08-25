package com.xwyyds.annotation;

import java.util.List;

@RoledAccessControl("USER")
public class Controller {

    @PermissionAccessControl("resourceName:read:id>10")
    public String getUserName() {
        return "xwyyds";
    }


    //---------------------------------------------
    //  获取当前用户的所有权限
    //  通过AOP，对方法返回值进行过滤 或者 在SQL层面执行过滤
    //---------------------------------------------
    @DataPermission
    public List<Book> getInfos() {
        return List.of();
    }

    record Book(int id, String name) {

    }
}
