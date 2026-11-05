package com.xwyyds.annotation;

import java.util.List;

@RequiresRoles(hasRole = "ADMIN", condition = "time between 00:00 and 07:00")
//@AccessControl(condition = "hasRole('ADMIN')")//静态访问控制，访问控制对象为：当前类
@AccessControl("hasRole('ADMIN')")

@DataPermissionControl(resource = "BookMapper")//会对这个类进行数据权限控制，控制你能够访问里面的哪些方法
public interface BookMapper {

    @RequiresPermissions(hasPermission = "tb_book:add", condition = "time between 00:00 and 07:00")
    @AccessControl("hasPermission(tb_book:write)")
    void addBook(Book book);

    @DataPermissionControl(resource = "tb_book", actions = "read", condition = "currentTime between 00:00 and 07:00")
    Book getBook(int id);

    //已配置的权限：
    //tb_book : read : type = '漫画书' : * : price     你无法看到漫画书的价格
    //tb_book : read : id>10 or type = '漫画书'  你可以读取漫画书 或 id>10的书籍
    @DataPermissionControl(resource = "tb_book", actions = "read")
//表明方法执行过程中，会对tb_book数据进行权限控制
    List<Book> getBooks();

    void deleteBook(int id);

    record Book(int id, String name, double price) {
    }

}
