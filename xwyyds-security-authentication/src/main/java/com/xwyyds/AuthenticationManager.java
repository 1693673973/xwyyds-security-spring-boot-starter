package com.xwyyds;

import com.xwyyds.exception.AuthenticationException;
import com.xwyyds.exception.BadCredentialsException;
import com.xwyyds.exception.DisabledException;
import com.xwyyds.exception.LockedException;

/**
 * 提供认证管理能力
 */
public interface AuthenticationManager {

    /**
     * 尝试对传入的Authentication进行认证
     *
     * @param authentication 认证主体
     * @return 认证结果
     * @throws DisabledException 如果该账号已禁用
     * @throws LockedException 如果该账号已锁定
     * @throws BadCredentialsException 如果凭证错误
     */
    Authentication authenticate(Authentication authentication) throws AuthenticationException;
}
