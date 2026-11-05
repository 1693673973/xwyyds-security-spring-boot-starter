package com.xwyyds.annotation1;

import java.util.List;

/**
 * 类默认级别配置、方法级别覆盖
 */
@RoledAccessControl("ADMIN")
//@DataPermissionControl(resourceType = DataPermissionControl.ResourceType.AGGREGATE)
public class Controller {

    private final CacheService cacheService = new CacheService();

    public String getUserName() {
        return "xwyyds";
    }


    //---------------------------------------------
    //  获取当前用户的所有权限
    //  通过AOP，对方法返回值进行过滤 或者 在SQL层面执行过滤
    //
    //  一个方法的执行，包含许多的流程，这些流程的执行者并不一定是当前用户，可能有多个执行者，数据权限控制针对的是这些执行者。
    //  我们的@DataPermission注解不需要resource属性
    //
    //
    //  去银行取钱：
    //  1.排队取票
    //  2.工作人员叫号，然后告诉工作人员要取多少前
    //  3.工作人员去取钱，然后递给你
    //  4.结束取钱
    //
    //  用户注册账号：
    //  1.先在内存中创建账号
    //  2.用户仓储服务（需要管理员角色），保存账号
    //
    //  方法内部的服务调用，默认为对应的角色。
    //---------------------------------------------
    @PermissionAccessControl("Book:read")
//    @DataPermissionControl(resource = "Book")//你只能获取id>10的书（行级）。你无法获取到书的出版社信息（列级）。
    public List<Book> getInfos() {
        List<Book> cached = getInfosFromCache("book");
        if (!cached.isEmpty()) {
            return cached;
        }

        return List.of();
    }

    //---------------------------------------------
    //  权限控制时机
    //  1.来源层面（性能最好，推荐）
    //  2.返回值层面（性能较差，无法处理分页问题）
    //---------------------------------------------
    private List<Book> getInfosFromCache(String key) {
        String value = cacheService.get(key);
        return List.of(new Book(1, value));
    }

    record Book(int id, String name) {

    }

    static class CacheService {
        String get(String key) {
            return "Cached value";
        }
    }
}
