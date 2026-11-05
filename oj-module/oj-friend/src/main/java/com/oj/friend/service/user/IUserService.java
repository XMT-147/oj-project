package com.oj.friend.service.user;

import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.friend.domain.user.dto.UserDTO;
import com.oj.friend.domain.user.dto.UserUpdateDTO;
import com.oj.friend.domain.user.vo.UserVO;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/24 11:24
 */
public interface IUserService {

    boolean sendCode(UserDTO userDTO);

    String sendLogin(String phone, String code);

    boolean logout(String token);

    R<LoginUserVO> info(String token);

    UserVO detail();

    int edit(UserUpdateDTO userUpdateDTO);

    int updateHeadImage(String headImage);

}

