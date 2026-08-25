package com.xwyyds;

/**
 * 验证码检查接口
 */
@FunctionalInterface
public interface VerificationCodeChecker {

    /**
     * 检查认证目标的验证码
     * @param target 认证目标，通常是用户名、手机号或邮箱等唯一标识符
     * @param verificationCode 要检查的验证码
     * @throws com.xwyyds.BadCredentialsException 如果验证码错误
     */
    void check(String target, String verificationCode);

}
