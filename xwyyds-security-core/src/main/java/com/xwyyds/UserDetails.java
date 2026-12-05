package com.xwyyds;

import org.jspecify.annotations.Nullable;

import java.io.Serializable;
import java.util.Collection;

/**
 * 用户认证过程中需要的详细信息
 */
public interface UserDetails {

    Serializable getId();

    String getUsername();

    @Nullable String getPassword();

    Collection<GrantedPermission> getPermissions();

    default boolean isEnabled() {//管理员手动禁用
        return true;
    }

    default boolean isAccountNonLocked() {//失败次数锁定、风控锁定
        return true;
    }

    default boolean isCredentialsNonExpired() {//每隔一段时间强制要求修改密码
        return true;
    }
    default boolean isAccountNonExpired() {//临时账号，
        return true;
    }


}
