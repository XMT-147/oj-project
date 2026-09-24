package com.oj.common.redis.config;
import com.alibaba.fastjson2.JSON;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.charset.Charset;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/24 18:20
 */

//通过fastJson对redis当中存储的数据进行序列化和反序列化
    //Redis 本身只认识“字符串”或“字节数组”，它不认识 Java 对象
    //当我们想往 Redis 里存一个 Java 对象时，必须经过“序列化（对象 -> 字节/字符串）”
// 从 Redis 里取出来时，必须经过“反序列化（字节/字符串 -> 对象）
public class JsonRedisSerializer<T> implements RedisSerializer<T> {

    public static final Charset DEFAULT_CHARSET = Charset.forName("UTF-8");

    private Class<T> clazz;

    public JsonRedisSerializer(Class<T> clazz) {
        super();
        this.clazz = clazz;
    }

    //序列化(对象->字节/字符串)
    @Override
    public byte[] serialize(T t) throws SerializationException {
        if (t == null) {
            return new byte[0];
        }
        return JSON.toJSONString(t).getBytes(DEFAULT_CHARSET);
    }


    //反序列化(字节/字符串->对象)
    @Override
    public T deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length <= 0) {
            return null;
        }
        String str = new String(bytes, DEFAULT_CHARSET);

        return JSON.parseObject(str, clazz);
    }
}

