package com.oj.system.controller.sysuser;

import com.oj.common.core.constants.HttpConstants;
import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.system.domain.sysuser.dto.LoginDTO;
import com.oj.system.domain.sysuser.dto.SysUserSaveDTO;
import com.oj.system.domain.sysuser.vo.SysUserVO;
import com.oj.system.service.sysuser.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/17 16:15
 */
@RestController
@RequestMapping("/sysUser")
@Tag(name="管理员接口")

public class SysUserController extends BaseController {

    @Autowired
    private ISysUserService sysUserService;

    @PostMapping("/login")

    @Operation(summary = "管理员登录",description = "根据账号密码管理员登录")
    @ApiResponse(responseCode="1000",description="操作成功")
    @ApiResponse(responseCode="2000",description="服务繁忙请稍后重试")
    @ApiResponse(responseCode="3102",description="用户不存在")
    @ApiResponse(responseCode="3103",description="用户名或密码错误")
    public R<String> login(@RequestBody LoginDTO loginDTO) {  //把账号userAccount、密码password两个参数打包成一个对象，用于接收登录请求参数。
        return sysUserService.login(loginDTO.getUserAccount(),loginDTO.getPassword());
    }


    //管理员登录退出
    @DeleteMapping("/logout")
    public R<Void> logout(@RequestHeader(HttpConstants.AUTHENTICATION) String token){
        return toR(sysUserService.logout(token));
//        if(logout){
//            return R.ok();
//        }
//        return R.fail();
    }


    @GetMapping("/info")          //因为 token（登录凭证）是放在请求头里传给后端的，@RequestHeader 就是用来从请求头里把 token 取出来的
    public R<LoginUserVO> info(@RequestHeader(HttpConstants.AUTHENTICATION) String token){
        return sysUserService.info(token);
    }


    //管理员的增删改查功能
    //1.新增
    @PostMapping("/add")
    @Operation(summary = "新增管理员",description = "根据提供的信息新增管理员")
    @ApiResponse(responseCode="1000",description="操作成功")
    @ApiResponse(responseCode="2000",description="服务繁忙请稍后重试")
    @ApiResponse(responseCode="3101",description="用户已存在")
    public R<Void> add(@Valid @RequestBody SysUserSaveDTO sysUserSaveDTO){

        return toR(sysUserService.add(sysUserSaveDTO));
    }
    //2.删除
    @DeleteMapping("/{userId}")
    @Operation(summary = "删除⽤⼾", description = "通过⽤⼾id删除⽤⼾")
    @Parameters(value = {@Parameter(name = "userId", in = ParameterIn.PATH, description = "⽤⼾ID")})
    @ApiResponse(responseCode = "1000", description = "成功删除⽤⼾")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3101", description = "⽤⼾不存在")
    public R<Void> delete(@PathVariable Long userId) {
        return null;
    }

    //3.修改
    @Operation(summary = "⽤⼾详情", description = "根据查询条件查询⽤⼾详情")
    @GetMapping("/detail")
    @Parameters(value = {
            @Parameter(name = "userId", in = ParameterIn.QUERY, description = "⽤⼾ID"),
            @Parameter(name = "sex", in = ParameterIn.QUERY, description = "⽤⼾性别")
    })
    @ApiResponse(responseCode = "1000", description = "成功获取⽤⼾信息")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3101", description = "⽤⼾不存在")
    public R<SysUserVO> detail(@RequestParam(required = true) Long userId, @RequestParam(required = false) String sex) {
        return null;
    }
}

