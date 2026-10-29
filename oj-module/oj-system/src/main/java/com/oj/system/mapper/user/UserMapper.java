package com.oj.system.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.oj.system.domain.user.User;
import com.oj.system.domain.user.dto.UserQueryDTO;
import com.oj.system.domain.user.vo.UserVO;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:12
 */
public interface UserMapper extends BaseMapper<User> {
    List<UserVO> selectUserList(UserQueryDTO userQueryDTO);
}

