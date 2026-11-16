package com.oj.system.service.sysuser.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.constants.HttpConstants;
import com.oj.common.core.domain.LoginUser;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.core.enums.UserIdentity;
import com.oj.common.security.exception.ServiceException;
import com.oj.common.security.service.TokenService;
import com.oj.system.domain.sysuser.SysUser;
import com.oj.system.domain.sysuser.dto.SysUserSaveDTO;
import com.oj.system.mapper.sysuser.SysUserMapper;
import com.oj.system.service.sysuser.ISysUserService;
import com.oj.system.utils.BCryptUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/17 16:14
 */
@RefreshScope              //后续变更jwt的secret时,可以不用重启oj-system服务就可以即时生效
@Service
public class SysUserServiceImpl implements ISysUserService {

    @Value("${jwt.secret}")   //在nacos里配置jwt的secret,后续变更方便
    private String secret;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysUserMapper sysUserMapper;  //在tb_sys_user 表里获取数据
    @Override
    public R<String> login(String userAccount, String password) {

       //int a=100/0;  //测试异常的测试用例
        //1.前端传来 userAccount 和 password,先按账号通过数据库查出这个用户对应的密码
        //queryWrapper —— 条件构造器,,是QueryWrapper<SysUser> 类型的对象，用来拼 SQL 条件
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();

        //等同于SQL语句:
        /*SELECT password FROM tb_sys_user WHERE user_account = '你传进来的账号'*/
        //含义:从 tb_sys_user 表里，找出"账号 = userAccount"的那条记录，<<返回它的 password 字段>>
        //用SysUser实体类数据,用SysUser类来接受
        SysUser sysUser = sysUserMapper.selectOne(
                queryWrapper
                        .select(SysUser::getUserId,SysUser::getPassword,SysUser::getNickName)   //①查userId(雪花算法生成的)后续放到jwt里需要用到,②查密码这列
                        .eq(SysUser::getUserAccount, userAccount));  //查账户这列,userAccount这个值


        //将数据库拿到的密码和用户输入的密码做比对
//        R loginResult=new R();
        //用户为空
        if(sysUser==null){       //用户为空,或者用户名不对都走这里
//            loginResult.setCode(ResultCode.FAILED_USER_NOT_EXISTS.getCode());
//            loginResult.setMsg(ResultCode.FAILED_USER_NOT_EXISTS.getMsg());
//            return loginResult;     //返回的是一个LoginResult对象,它会被 Spring 自动转换成 JSON 返回给前端。
            //封装后
            return R.fail(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        //登录成功
        if(BCryptUtils.matchesPassword(password, sysUser.getPassword())){
//            loginResult.setCode(ResultCode.SUCCESS.getCode());
//            loginResult.setMsg(ResultCode.SUCCESS.getMsg());
//            return loginResult;



            //1.封装成R
            // 2.将登录成功后,
            // 调用封装好的方法createToken(接收用户ID、密钥和身份，生成一个 JWT，并将该用户的身份信息以 userKey 为标识存入 Redis，最后把 JWT 返回给调用方),给客户端返回一个Token
            return R.ok(tokenService.createToken(sysUser.getUserId(),
                    secret, UserIdentity.ADMIN.getValue(), sysUser.getNickName(),null));  //将token返回给客户端
        }
        //登录失败
//        loginResult.setCode(ResultCode.FAILED_LOGIN.getCode());
//        loginResult.setMsg(ResultCode.FAILED_LOGIN.getMsg());
//        return loginResult;
        //封装后
        return R.fail(ResultCode.FAILED_LOGIN);
    }

    @Override
    public int add(SysUserSaveDTO sysUserSaveDTO) {
        //将sysUserSaveDTO转成数据库需要的类型,这里的insert()需要一个entity实体类型

        List<SysUser> sysUserList = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserAccount, sysUserSaveDTO.getUserAccount()));
        //不为空返回ture
        if(CollectionUtil.isNotEmpty(sysUserList)){
            //用户已经存在
            //自定义异常
            throw new ServiceException(ResultCode.AILED_USER_EXISTS);
        }

        SysUser sysUser=new SysUser();
        sysUser.setUserAccount(sysUserSaveDTO.getUserAccount());
        sysUser.setPassword(BCryptUtils.encryptPassword(sysUserSaveDTO.getPassword()));
        sysUser.setCreateBy(Constants.SYSTEM_USER_ID);
        //用了mybatis-puls自动填充功能,就可以不用写这两行
//        sysUser.setCreateBy(100L);     //创建人:这里先写个100L,后续在搞  如何获取当前调用接口的用户的id呢?
//        sysUser.setCreateTime(LocalDateTime.now());
        return sysUserMapper.insert(sysUser);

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
        loginUserVO.setNickName(loginUser.getNickName());// 新建一个给前端的空壳
        return R.ok(loginUserVO);// 返回

    }

    @Override
    public boolean logout(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return tokenService.deleteLoginUser(token,secret);
    }
}

