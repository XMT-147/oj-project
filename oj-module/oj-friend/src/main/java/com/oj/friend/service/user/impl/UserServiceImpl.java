package com.oj.friend.service.user.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oj.common.core.constants.CacheConstants;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.constants.HttpConstants;
import com.oj.common.core.domain.LoginUser;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.core.enums.UserIdentity;
import com.oj.common.core.enums.UserStatus;
import com.oj.common.message.service.AliSmsService;
import com.oj.common.redis.service.RedisService;
import com.oj.common.security.exception.ServiceException;
import com.oj.common.security.service.TokenService;
import com.oj.friend.domain.user.User;
import com.oj.friend.domain.user.dto.UserDTO;
import com.oj.friend.mapper.user.UserMapper;
import com.oj.friend.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/24 11:24
 */
@Service
public class UserServiceImpl implements IUserService {

    //限制每个验证码的有效时间
    @Value("${sms.code-expiration:5}")
    private Long phoneCodeExpiration;

    //限制一天内的获取验证码的次数
    @Value("${sms.send-limit:10}")
    private Integer sendLimit;

    //验证码的逻辑可以在测试和正式上线间切换,方便测试,加个开关
    @Value("${sms.is-send:false}")
    private boolean isSend;  //开关打开:true  关闭;false

    @Value("${jwt.secret}")   //在nacos里配置jwt的secret,后续变更方便
    private String secret;



    @Autowired
    private AliSmsService aliSmsService;//引入阿里云短信服务
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TokenService tokenService;

    @Override
    public boolean sendCode(UserDTO userDTO) {
        if (!checkPhone(userDTO.getPhone())) {
            throw new ServiceException(ResultCode.FAILED_USER_PHONE);
        }
        //让用户在1min内只能获取一次,防止操作频繁
        String phoneCodeKey = getPhoneCodeKey(userDTO.getPhone());
        Long expire = redisService.getExpire(phoneCodeKey, TimeUnit.SECONDS);
        if (expire != null && (phoneCodeExpiration * 60 - expire) < 60) { //例:300s-250s=50s<60
            throw new ServiceException(ResultCode.FAILED_FREQUENT);
        }
        //每天用户获取的验证码的获取次数有一个限制,如50次(这里方便测试,设置3次),第二天重置   计数  String  key: c:t:手机号  value: count
        String codeTimeKey = getCodeTimeKey(userDTO.getPhone());
        Long sendTimes = redisService.getCacheObject(codeTimeKey, Long.class);
        if (sendTimes != null && sendTimes >= sendLimit) {
            throw new ServiceException(ResultCode.FAILED_TIME_LIMIT);
        }


        //hutool工具箱里的随机生成6位验证码
        //这里用三目运算符来对开关进行操作 isSend默认false,验证码是123456,则是测试用,当上线时改成true,则可正常使用
        String code = isSend? RandomUtil.randomNumbers(6) : Constants.DEFAULT_CODE;
        //生成的code需要存储到redis中并设置过期时间,用String类型 ,  key: p:c:手机号    value: code
        redisService.setCacheObject(phoneCodeKey, code, phoneCodeExpiration, TimeUnit.MINUTES);
        if(isSend){//当isSend开关为true的时候,说明是上线用,则发送短信给用户这个功能才需要用到
            //用阿里云短信服务发送短信给用户
            boolean sendMobileCode = aliSmsService.sendMobileCode(userDTO.getPhone(), code);
            if (!sendMobileCode) {
                throw new ServiceException(ResultCode.FAILED_SEND_CODE);
            }
        }

        //计数+1
        redisService.increment(codeTimeKey);
        if (sendTimes == null) {//若为空,则说明这是当天第一次发起获取验证码的请求
            //这行代码是在计算“距离今天半夜 24 点（也就是明天 0 点），还剩下多少秒”
            long seconds = ChronoUnit.SECONDS.between(LocalDateTime.now(),
                    LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0));
            redisService.expire(codeTimeKey, seconds, TimeUnit.SECONDS);
        }
        return true;
    }

    //验证码登录
    @Override
    public String sendLogin(String phone, String code) {

        checkCode(phone, code);
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone));
        if (user == null) {//说明是新用户
            //注册逻辑
            user = new User();
            user.setPhone(phone);
            user.setStatus(UserStatus.Normal.getValue());
            userMapper.insert(user);
        }
        //登录前生成一个token给用户(这里通过phone从数据库查出的这一条数据user,那user的id等字段)
        return tokenService.createToken(user.getUserId(),
                secret, UserIdentity.ORDINARY.getValue(),
                user.getNickName(),user.getHeadImage());
    }

//    User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
//            .eq(User::getPhone, phone));
//        if(user!=null){//说明是老用户
//            //1.验证码比对
//        String phoneCodeKey = getPhoneCodeKey(phone);//假设手机号是 13800138000，那这行执行完：phoneCodeKey = "p:c:13800138000"
//        //从redis中获取key: p:c:手机号  对应的 value: 验证码
//        String cacheCode = redisService.getCacheObject(phoneCodeKey, String.class);
//        //判断验证码在redis中是否为空
//        if (StrUtil.isEmpty(cacheCode)) {
//            throw new ServiceException(ResultCode.FAILED_INVALID_CODE);
//        }
//        //redis中的验证码和前端传来(用户输入的)验证码做比较
//        if (!cacheCode.equals(code)) {
//            throw new ServiceException(ResultCode.FAILED_ERROR_CODE);
//        }
//        //走到这说明验证码比对成功了,需要删掉redis里的这个验证码
//        redisService.deleteObject(phoneCodeKey);
//         }
//
//        登录前生成一个token给用户(这里通过phone从数据库查出的这一条数据user,那user的id等字段)
//        return tokenService.createToken(user.getUserId(),
//                secret, UserIdentity.ORDINARY.getValue(),
//                user.getNickName());
//    }

    //用户退出登录
    @Override
    public boolean logout(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return tokenService.deleteLoginUser(token,secret);
    }

    @Override
    public R<LoginUserVO> info(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        LoginUser loginUser = tokenService.getLoginUser(token, secret);
        if(loginUser==null){
            return R.fail();
        }
        //将获取的信息返回给前端
        LoginUserVO loginUserVO = new LoginUserVO();// 新建一个给前端的空壳
        loginUserVO.setNickName(loginUser.getNickName());
        loginUserVO.setHeadImage(loginUser.getHeadImage());
        return R.ok(loginUserVO);// 返回

    }

    //验证码比对:redis中的验证码VS前端传来的验证码
    private void checkCode(String phone, String code) {
        //1.验证码比对
        String phoneCodeKey = getPhoneCodeKey(phone);//假设手机号是 13800138000，那这行执行完：phoneCodeKey = "p:c:13800138000"
        //从redis中获取key: p:c:手机号  对应的 value: 验证码
        String cacheCode = redisService.getCacheObject(phoneCodeKey, String.class);
        //判断验证码在redis中是否为空
        if (StrUtil.isEmpty(cacheCode)) {
            throw new ServiceException(ResultCode.FAILED_INVALID_CODE);
        }
        //redis中的验证码和前端传来(用户输入的)验证码做比较
        if (!cacheCode.equals(code)) {
            throw new ServiceException(ResultCode.FAILED_ERROR_CODE);
        }
        //走到这说明验证码比对成功了,需要删掉redis里的这个验证码
        redisService.deleteObject(phoneCodeKey);
    }

    //拼出"这个手机号对应的验证码在 Redis 里的 key"，也就是"验证码存在 R
// edis 哪个位置"。
    private String getPhoneCodeKey(String phone) {
        return CacheConstants.PHONE_CODE_KEY+phone;  // key: p:c:手机号
    }


    private String getCodeTimeKey(String phone) {
        return CacheConstants.CODE_TIME_KEY+phone;//key c:t:手机号

    }

    //用正则表达式判断手机号格式是否合法
    public static boolean checkPhone(String phone) {
        Pattern regex = Pattern.compile("^1[2|3|4|5|6|7|8|9][0-9]\\d{8}$");
        Matcher m = regex.matcher(phone);
        return m.matches();
    }




}

