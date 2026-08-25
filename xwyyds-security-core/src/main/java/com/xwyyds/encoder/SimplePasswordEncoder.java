package com.xwyyds.encoder;

import cn.hutool.crypto.SecureUtil;

public class SimplePasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(String rowPassword) {
        return SecureUtil.md5(rowPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return SecureUtil.md5(rawPassword).equals(encodedPassword);
    }
}
