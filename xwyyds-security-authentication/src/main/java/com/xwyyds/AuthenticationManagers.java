package com.xwyyds;

import org.jspecify.annotations.Nullable;

/**
 * 统一访问具体{@code AuthenticationManager}的入口
 */
public interface AuthenticationManagers {

    /**
     * 获取一个支持该{@code Authentication}的{@code AuthenticationManager}
     *
     * @param authenticationType 认证主体的类型
     * @return 如果没有支持该认证主体类型的{@code AuthenticationManager}，返回{@code null}
     */
    @Nullable <T extends Authentication> AuthenticationManager getAuthenticationManager(Class<T> authenticationType);


}
