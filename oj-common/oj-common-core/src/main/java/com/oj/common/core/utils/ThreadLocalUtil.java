package com.oj.common.core.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/31 17:30
 */

/**
 * 【线程上下文工具类】
 * 作用：在一次请求内，免传参共享数据（如 userId、TraceId），并支持异步线程池透传。
 *
 * 用法：
 * 1. 存：THreadLocalUtil.set("userId", 1001);
 * 2. 取：Long id = THreadLocalUtil.get("userId", Long.class);
 *
 * ⚠️ 铁律：请求结束（拦截器 afterCompletion）必须调 THreadLocalUtil.remove()，防内存泄漏和串号！
 */
public class ThreadLocalUtil {
    private static final TransmittableThreadLocal<Map<String, Object>> THREAD_LOCAL = new TransmittableThreadLocal<>();

    public static void set(String key, Object value) {
        Map<String, Object> map = getLocalMap();
        map.put(key, value == null ? StrUtil.EMPTY : value);
    }

    public static <T> T get(String key, Class<T> clazz) {
        Map<String, Object> map = getLocalMap();
        return (T) map.getOrDefault(key, null);
    }

    public static Map<String, Object> getLocalMap() {
        Map<String, Object> map = THREAD_LOCAL.get();
        if (map == null) {
            map = new ConcurrentHashMap<String, Object>();
            THREAD_LOCAL.set(map);
        }
        return map;
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }
}

