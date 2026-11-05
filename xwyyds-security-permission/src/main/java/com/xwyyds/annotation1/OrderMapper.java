package com.xwyyds.annotation1;

import java.util.List;

@RequiresRoles("ADMIN")
@FunctionPermission(condition = "")
//我今天会对这本书的读写操作进行数据权限控制，按约定，你今天只能看书的1-10页
@DataPermission(resource = "book", actions = {"read", "write"}, condition = "today")
public interface OrderMapper {

    @RequiresPermissions("order:read")
    @RequiresRoles(any = {"ROLE_11", "ROLE_22"})
    @DataPermission(resource = "tb_order", actions = "read")
    Order getOrder(int id);

    @RequiresPermissions(any = {"order:read,write:id>1", "orderItem:read,write:id>2"})
    @RequiresRoles(all = {"ROLE_1", "ROLE_2"})
    void save(Order order);

    @RequiresPermissions(all = {"order:read,write:id>11", "orderItem:read,write:id>22"})
    @DataPermission(resource = "order", actions = "delete")
    Order deleteOrder(int id);

    @RequiresRead("tb_order")
    List<Order> getOrders();

    @RequiresWrite("tb_order")
    @DataPermission(resource = "tb_order", actions = {"read", "write"})
    void saveOrders();

    record Order() {
    }
}
