package com.xwyyds.annotation1;

import java.lang.annotation.*;

/**
 * 所有权限控制注解都应该标记的元注解，因为所有的权限控制是有条件的。
 */
@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface PermissionCondition {
    /**
     * 用于使权限控制有条件的 Spring 表达式语言 (SpEL) 表达式。如果条件求值为 true，则进行权限控制。
     *
     * <p>默认值为 ""，表示始终进行权限控制。
     * SpEL 表达式在专用上下文中求值，该上下文提供以下元数据：
     * <ul>
     * <li> {@code #root.method}、{@code #root.target} 分别用于引用
     *      {@link java.lang.reflect.Method 方法}、目标对象。</li>
     * <li>方法名称 ({@code #root.methodName}) 和目标类 ({@code #root.targetClass}) 的快捷方式也可用。</li>
     * <li>方法参数可通过索引访问。例如，第二个参数可通过 {@code #root.args[1]}、{@code #p1} 或 {@code #a1} 访问。
     * 如果信息可用，参数也可通过名称访问。</li>
     * </ul>
     *
     */
    String value() default "";

}
