package com.oj.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oj.common.core.domain.R;
import com.oj.common.core.enums.ResultCode;
import com.oj.system.controller.LoginResult;
import com.oj.system.domain.SysUser;
import com.oj.system.mapper.SysUserMapper;
import com.oj.system.service.ISysUserService;
import com.oj.system.utils.BCryptUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/17 16:14
 */
@Service
public class ISysUserServiceImpl implements ISysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;  //在tb_sys_user 表里获取数据
    @Override
    public R<Void> login(String userAccount, String password) {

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
                        .select(SysUser::getPassword)   //查密码这列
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
            //登录成功后,调用方法,给客户端返回一个Token

            //封装后
            return R.ok();
        }
        //登录失败
//        loginResult.setCode(ResultCode.FAILED_LOGIN.getCode());
//        loginResult.setMsg(ResultCode.FAILED_LOGIN.getMsg());
//        return loginResult;
        //封装后
        return R.fail(ResultCode.FAILED_LOGIN);
    }
}

