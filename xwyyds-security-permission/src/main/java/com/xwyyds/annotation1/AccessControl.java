package com.xwyyds.annotation1;


import java.lang.annotation.*;

/**
 * 对资源进行访问控制。
 * <p>权限描述了，可以在某个资源的指定作用域内进行哪些操作。
 * <p>访问控制发生在权限鉴定之前，它是数据安全的第一道防线，它描述的是你有没有机会访问该资源。
 * <p><b>注意：</b>即使访问控制通过，也不一定代表你能够对该资源执行相应的操作。
 * <p>
 * <p>可以从哪些层面进行访问控制？
 * <ul>
 *     <li>身份层面
 *     <li>权限层面
 *     <li>其它
 * </ul>
 */
@Target({ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AccessControl {

}
