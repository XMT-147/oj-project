package com.oj.system.service;

import com.oj.common.core.domain.R;
import com.oj.system.domain.dto.SysUserSaveDTO;

public interface ISysUserService {
    R<String> login(String userAccount, String password);

    int add(SysUserSaveDTO sysUserSaveDTO);
}


