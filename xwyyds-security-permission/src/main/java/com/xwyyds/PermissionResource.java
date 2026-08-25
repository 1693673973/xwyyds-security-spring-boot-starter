package com.xwyyds;


/**
 * 权限资源的统一抽象
 * <p>后台的某个接口，数据库中的某个表、某条记录、某个字段，前端的某个页面、页面的某个部分、某个按钮、某个功能，等等
 * <p>它们都可以看作权限资源，我们可以对其进行权限控制。
 * <p>我们需要找到权限资源的本质？名称+类型+来源
 */
public interface PermissionResource {

    /**
     * 获取资源名称
     *
     * @return 资源名称
     */
    String getName();

    /**
     * 获取资源类型。
     *
     * @return 资源类型字符串，可以是API资源、菜单资源、数据资源，等等。
     */
    ResourceType getType();

    /**
     * 获取资源来源。
     *
     * @return 资源来源，可以是数据库中的某一条记录，前端的某个页面或按钮，等等。
     */
    String getSource();

}
