package com.xwyyds.annotation1;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * 表示当前方法或类中的所有方法是限定了数据范围的。
 */

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermissionControl {
    /**
     * {@link #action()}的别名
     * @see #action()
     */
    @AliasFor("action") String value() default "";

    /**
     * 描述对什么资源进行数据范围限定。
     * <p>默认值为{@code ""}，若当前注解标记在方法上，并且当前属性为{@code ""}，
     * 则会尝试去类的层级结构上查找{@link DataPermissionControl}注解，然后继承并覆盖相关属性。
     * <p>如果任然无法确定具体的资源名称，将抛出{@link com.xwyyds.DataPermissionException}
     *
     * @return 资源名称
     */
    String resource() default "";

    /**
     * 描述对资源的什么操作进行数据范围限定。
     * <p>默认值为{@code ""}，若当前注解标记在方法上，并且当前属性为{@code ""}，
     * 则会尝试去类的层级结构上查找{@link DataPermissionControl}注解，然后继承并覆盖相关属性。
     * <p>如果任然无法确定具体的资源名称，将抛出{@link com.xwyyds.DataPermissionException}
     *
     * @return 资源动作
     */
    @AliasFor("value") String action() default "";

    /**
     * 数据权限控制模式，默认模式为{@code Mode.RETURN_VALUE}。
     * <p>数据的来源是多种多样的，例如：数据库、外部缓存、远程资源、内存数据等等。
     * <p>解决方案分为两类，一类是交给数据源自己去处理，另一类是自己直接在内存处理。
     * @return 数据权限的控制模式
     */
    Mode mode() default Mode.RETURN_VALUE;

    enum Mode {
        SOURCE,
        RETURN_VALUE
    }
}
