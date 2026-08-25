package com.xwyyds.encoder;

/**
 * 密码加密者
 */
public interface PasswordEncoder {
    /**
     * 加密密码
     */
    String encode(String rowPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
