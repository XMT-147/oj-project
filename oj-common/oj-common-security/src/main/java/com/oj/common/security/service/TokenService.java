package com.oj.common.security.service;

import cn.hutool.core.lang.UUID;
import com.oj.common.core.constants.CacheConstants;
import com.oj.common.core.constants.JwtConstants;
import com.oj.common.redis.service.RedisService;
import com.oj.common.core.domain.LoginUser;
import com.oj.common.core.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/27 18:27
 */
@Service
@Slf4j
//操作用户登录Token的方法
public class TokenService {

@Autowired
private RedisService redisService;

    public String  createToken(Long userId,String secret,Integer identity,String nickName,String headImage){
        //登录成功后,调用方法,给客户端返回一个Token
        //1.用jwt存用户的唯一标识,userId
        //带 userId 是告诉服务端“我是谁”，用来识别用户身份；带 userKey 是告诉服务端“我是哪一次登录”，用来控制这次登录会话是否有效（能不能被踢下线、过期没）

        //<1>准备一个 Map，用来装要放进 JWT 的数据（claims）
        Map<String,Object> claims=new HashMap<>();
        //<2>生成 userKey（UUID，本次登录唯一）
        String userKey = UUID.fastUUID().toString();
        //<3>把 userId（雪花算法，用户唯一标识）放进 claims(jwt)
        claims.put(JwtConstants.LOGIN_USER_ID,userId);
        //<4>把 userKey（本次登录标识）也放进 claims(jwt)
        claims.put(JwtConstants.LOGIN_USER_KEY, userKey);
        //<5>用 claims + secret 生成 JWT
        String token = JwtUtils.createToken(claims, secret);


        //用第三方机制中存储用户的敏感信息://identity:1.表示普通用户   2,表示管理用户
        //已经有序列化类,用Redis里的String数据结构
        //key必须保证唯一,便于维护,统一前缀:logintoken:userId  userId是通过雪花算法生成的唯一标识,这里用新的一种方法hutool里的UUID

        String tokenKey= getTokenKey(userKey);
        LoginUser loginUser=new LoginUser();
        loginUser.setIdentity(identity);
        loginUser.setNickName(nickName);
        loginUser.setHeadImage(headImage);
        //将key-value写入redis里存
        redisService.setCacheObject(tokenKey,loginUser,CacheConstants.EXP, TimeUnit.MINUTES);

        return token;
    }

    //延长token的有效时间,就是延长redis当中从存储的用于用户身份认证的敏感信息的有效时间 操作redis :token->唯一标识

    //在身份认证通过之后才会调用,在每个请求到达controller层之前!!   --->所以在拦截器中调用
    public void extendToken(Claims claims){
//        Claims claims;
//        try {
//            claims = JwtUtils.parseToken(token, secret); //获取令牌中信息 解析payload中信息,payload里存这用户的唯一标识信息
//            if (claims == null) {
//                //TODO
//                log.error("解析token,{},出现异常",token);
//                return;
//            }
//        } catch (Exception e) {
//            //TODO
//            log.error("解析token,{},出现异常",token,e);
//            return;
//
//        }
//        String userKey = JwtUtils.getUserKey(claims); //获取jwt中的key
        String userKey = getUserKey(claims);
        if(userKey==null){
            return;
        }
        String tokenKey= getTokenKey(userKey);

        //720min-12h  剩余180min时进行延长
        //1.先获取redis中key的有效时间
        Long expire = redisService.getExpire(tokenKey, TimeUnit.MINUTES);
        if(expire !=null && expire < CacheConstants.REFRESH_TIME){
            //在设置回720min
            redisService.expire(tokenKey, CacheConstants.EXP, TimeUnit.MINUTES);

        }
    }



    private String getTokenKey(String userKey){
        return CacheConstants.LOGIN_TOKEN_KEY + userKey;
    }

    public LoginUser getLoginUser(String token,String secret) {
        String userKey = getUserKey(token, secret);
        if(userKey==null){
            return null;
        }
        return redisService.getCacheObject(getTokenKey(userKey),LoginUser.class);
    }

    public boolean deleteLoginUser(String token, String secret) {
        String userKey = getUserKey(token, secret);
        if(userKey==null){
            return false;
        }
        return redisService.deleteObject(getTokenKey(userKey));

    }

    public Long getUserId(Claims claims){

        if (claims == null) return null;
        return Long.valueOf(JwtUtils.getUserId(claims)); //获取jwt中的userId
    }

    public String getUserKey(Claims claims){
        if (claims == null) return null;
        return JwtUtils.getUserKey(claims); //获取jwt中的key
    }

    private String getUserKey(String token,String secret){
        Claims claims = getClaims(token, secret);
        if (claims == null) return null;
        return JwtUtils.getUserKey(claims); //获取jwt中的key
    }

    public Claims getClaims(String token, String secret) {
        Claims claims;
        try {
            claims = JwtUtils.parseToken(token, secret); //获取令牌中信息 解析payload中信息,payload里存这用户的唯一标识信息
            if (claims == null) {
                //TODO
                log.error("解析token,{},出现异常", token);
                return null;
            }
        } catch (Exception e) {
            //TODO
            log.error("解析token,{},出现异常", token,e);
            return null;

        }
        return claims;
    }


    public void refreshLoginUser(String nickName, String headImage, String userKey) {
       String tokenKey = getTokenKey(userKey);
        LoginUser loginUser = redisService.getCacheObject(tokenKey, LoginUser.class);
        loginUser.setNickName(nickName);
        loginUser.setHeadImage(headImage);
        redisService.setCacheObject(tokenKey,loginUser);
    }
}

