package com.xwyyds.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * 表示当前方法或类中的所有方法是限定了数据范围的。
 */

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScoped {
    /**
     * {@link #action()}的别名
     * @see #action()
     */
    @AliasFor("action") String value() default "";

    /**
     * 描述对什么资源进行数据范围限定。
     * <p>默认值为{@code ""}，若当前注解标记在方法上，并且当前属性为{@code ""}，
     * 则会尝试去类的层级结构上查找{@link DataScoped}注解，然后继承并覆盖相关属性。
     * <p>如果任然无法确定具体的资源名称，将抛出{@link com.xwyyds.DataPermissionException}
     *
     * @return 资源名称
     */
    String resource() default "";

    /**
     * 描述对资源的什么操作进行数据范围限定。
     * <p>默认值为{@code ""}，若当前注解标记在方法上，并且当前属性为{@code ""}，
     * 则会尝试去类的层级结构上查找{@link DataScoped}注解，然后继承并覆盖相关属性。
     * <p>如果任然无法确定具体的资源名称，将抛出{@link com.xwyyds.DataPermissionException}
     *
     * @return 资源动作
     */
    @AliasFor("value") String action() default "";

    /**
     *
     * @return
     */
    Mode mode() default Mode.RETURN_VALUE;

    enum Mode {
        SOURCE,
        RETURN_VALUE
    }
}
