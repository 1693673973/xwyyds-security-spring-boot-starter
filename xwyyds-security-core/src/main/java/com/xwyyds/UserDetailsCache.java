package com.xwyyds;

/**
 * {@code UserDetails}缓存
 */
public interface UserDetailsCache {
    /**
     * 根据标识符去获取{@code UserDetails}
     * <p>对于整型类型的userId，请提前转换成String类型
     */
    UserDetails getByIdentity(String identity);

    void put(UserDetails userDetails);

    UserDetails remove(String identity);


}
