package com.xwyyds;

import org.jspecify.annotations.Nullable;

import java.util.Collection;


/**
 * 描述一个认证过程中的一个认证主体
 * <p>认证成功后，通常持有授予的权限信息
 */
public interface Authentication{

    /**
     * 获取正在认证主体的身份。
     * <p>起始阶段，认证主体的状态通常为字符串，认证成功后的主体通常为{@code UserDetails}
     * <p>匿名或未登录的用户的{@code principal}通常为{@code null}
     * @return 认证主体
     */
    @Nullable Object getPrincipal();

    /**
     * 获取凭证信息
     * <p>注意：某些场景下，凭证信息属于敏感数据，需要加密处理。例如：密码认证场景
     * @return 凭证信息
     */
    @Nullable Object getCredentials();

    /**
     * 获取请求时携带的附加详细信息
     * @return 如果未携带附加详细信息，则返回{@code null}
     */
    @Nullable Object getDetails();

    /**
     * 判断当前认证主体是否已认证
     * <p>认证成功后，通常会发放一个token，已认证过的token无需再次认证
     * @return 如果token已认证，此方法返回{@code true}
     */
    boolean isAuthenticated();

    /**
     * 获取权限信息
     * @return 持有的权限信息
     */
    Collection<? extends GrantedPermission> getPermissions();

}
