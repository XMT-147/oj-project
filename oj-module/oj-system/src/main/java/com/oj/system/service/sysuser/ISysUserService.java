package com.oj.system.service.sysuser;

import com.oj.common.core.domain.R;
import com.oj.common.core.domain.vo.LoginUserVO;
import com.oj.system.domain.sysuser.dto.SysUserSaveDTO;

public interface ISysUserService {
    R<String> login(String userAccount, String password);

    R<LoginUserVO> info(String token);

    boolean logout(String token);


    int add(SysUserSaveDTO sysUserSaveDTO);


}



