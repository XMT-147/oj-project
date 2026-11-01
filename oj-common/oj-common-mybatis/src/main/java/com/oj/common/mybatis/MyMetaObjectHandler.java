package com.oj.common.mybatis;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.utils.ThreadLocalUtil;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

//eyJhbGciOiJIUzUxMiJ9.eyJ1c2VySWQiOjIxMTUwNTkwODc4OTM3Mzc0NzMsInVzZXJLZXkiOiJlMjA3MzZjZS0yZWZmLTRlNGYtYWI5ZC1lNWM0NDAwZWJlM2IifQ.HTNxZyTmipg6M1Z5j8XpIo19w9Bxs7mhB8xsDOUpTvSSv6-IRox2c_Bm68pUXm7CEj-15FlERmkOlMB8TTQpPw
/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/3 18:59
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        //创建人 获取当前用户用户id 如何获取当前调用接口的用户的id呢？
        this.strictInsertFill(metaObject, "createBy", Long.class, ThreadLocalUtil.get(Constants.USER_ID,long.class));
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updateBy", Long.class, ThreadLocalUtil.get(Constants.USER_ID,long.class));
    }
}

