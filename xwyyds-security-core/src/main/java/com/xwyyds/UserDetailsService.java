package com.xwyyds;


import java.util.Collection;

/**
 * 检索{@code UserDetails}的服务
 */
public interface UserDetailsService {
    /**
     * 加载{@code UserDetails}
     *
     * @param identify 用户的标识符，可以是id,手机号,邮箱等可以唯一标识的字符串
     * @return 用户详情，包含权限信息
     */
    UserDetails loadUserDetails(String identify);

}
