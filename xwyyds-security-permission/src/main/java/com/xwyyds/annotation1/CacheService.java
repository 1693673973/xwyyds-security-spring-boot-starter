package com.xwyyds.annotation1;

import java.util.concurrent.TimeUnit;

public interface CacheService {
    /**
     * 设置缓存
     * @param key 键
     * @param value 值：字符串
     */
    void put(String key, String value);
    /**
     * 设置缓存
     * @param key 键
     * @param value 值：对象
     */
    void put(String key, Object value);
    /**
     * 设置缓存
     * @param key 键
     * @param value 值：字符串
     * @param timeout 超时时间
     * @param unit 时间单位
     */
    void put(String key, String value, long timeout, TimeUnit unit);
    /**
     * 设置缓存
     * @param key 键
     * @param value 值：对象
     * @param timeout 超时时间
     * @param unit 时间单位
     */
    void put(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 从缓存中获取对象
     * @param key 键
     */
    Object getObject(String key);
    /**
     * 从缓存中获取字符串
     * @param key 键
     */
    String getString(String key);
}
