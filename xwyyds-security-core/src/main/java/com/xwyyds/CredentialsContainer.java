package com.xwyyds;

/**
 * 所有持有凭证信息的认证主体需要实现的接口
 * <p>提供擦除敏感数据的能力
 */
public interface CredentialsContainer {

    void eraseCredentials();
}
