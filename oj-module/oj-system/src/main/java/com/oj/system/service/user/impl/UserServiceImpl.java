package com.oj.system.service.user.impl;

import com.github.pagehelper.PageHelper;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.security.exception.ServiceException;
import com.oj.system.domain.user.User;
import com.oj.system.domain.user.dto.UserDTO;
import com.oj.system.domain.user.dto.UserQueryDTO;
import com.oj.system.domain.user.vo.UserVO;
import com.oj.system.manager.UserCacheManager;
import com.oj.system.mapper.user.UserMapper;
import com.oj.system.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:11
 */
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserCacheManager userCacheManager;


    @Override
    public List<UserVO> list(UserQueryDTO userQueryDTO) {
        PageHelper.startPage(userQueryDTO.getPageNum(), userQueryDTO.getPageSize());
        //3.查数据库返回数据
        return userMapper.selectUserList(userQueryDTO);

    }

    @Override
    public int updateStatus(UserDTO userDTO) {
        User user = userMapper.selectById(userDTO.getUserId());
        if(user==null){
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);//用户不存在
        }
        //把前端传过来的 userDTO 对象里的 status 字段值，塞进刚从数据库查出来的 user 对象里。
        //这是内存里的赋值操作，还没有写进数据库,相当于你在内存里对查出来的这个用户实体说：“把你的状态改成前端传过来的那个新状态"
        user.setStatus(userDTO.getStatus());

        userCacheManager.updateStatus(user.getUserId(),userDTO.getStatus());
        //更新到数据库里
        return userMapper.updateById(user);
    }
}

