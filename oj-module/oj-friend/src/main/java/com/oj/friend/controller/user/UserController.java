package com.oj.friend.controller.user;

import com.oj.common.core.constants.HttpConstants;
import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.friend.domain.user.dto.UserDTO;
import com.oj.friend.domain.user.dto.UserUpdateDTO;
import com.oj.friend.domain.user.vo.UserVO;
import com.oj.friend.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/24 11:16
 */
@RestController
@RequestMapping("/user")
public class UserController extends BaseController {

    @Autowired
    private IUserService userService;

    @PostMapping("/sendCode")
    private R<Void> sendCode(@RequestBody UserDTO userDTO) {
        return toR(userService.sendCode(userDTO));
    }

    @PostMapping("/code/login")  //为了安全用Post
    public R<String> sendLogin(@RequestBody UserDTO userDTO) {
        return R.ok(userService.sendLogin(userDTO.getPhone(), userDTO.getCode()));
    }

    //用户登录退出
    @DeleteMapping("/logout")
    public R<Void> logout(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return toR(userService.logout(token));
    }

    @GetMapping("/info")          //因为 token（登录凭证）是放在请求头里传给后端的，@RequestHeader 就是用来从请求头里把 token 取出来的
    public R<LoginUserVO> info(@RequestHeader(HttpConstants.AUTHENTICATION) String token){
        return userService.info(token);
    }

    //个人中心
    @GetMapping("/detail")
    public R<UserVO> detail(){
        return R.ok(userService.detail());
    }

    //个人中心信息修改
    @PutMapping("/edit")
    public R<Void> edit(@RequestBody UserUpdateDTO userUpdateDTO){
        return toR(userService.edit(userUpdateDTO));
    }

    //上传文件更新头像
    @PutMapping("/head-image/update")
    public R<Void> updateHeadImage(@RequestBody UserUpdateDTO userUpdateDTO){
        return toR(userService.updateHeadImage(userUpdateDTO.getHeadImage()));

    }


}
