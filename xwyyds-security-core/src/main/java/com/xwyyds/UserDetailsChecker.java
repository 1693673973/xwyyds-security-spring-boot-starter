package com.xwyyds;

/**
 * 认证执行前后，对{@code UserDetails}进行后置检查的回调
 */
public interface UserDetailsChecker {

    void check(UserDetails userDetails);

}
