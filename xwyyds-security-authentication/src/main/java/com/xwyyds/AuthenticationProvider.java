package com.xwyyds;

import com.xwyyds.exception.AuthenticationException;

/**
 * 提供具体的认证能力
 */
public interface AuthenticationProvider {
    Authentication authenticate(Authentication authentication) throws AuthenticationException;
}
