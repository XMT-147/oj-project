package com.oj.system.service;

import com.oj.common.core.domain.R;
import com.oj.system.controller.LoginResult;

public interface ISysUserService {
    R<Void> login(String userAccount, String password);
}


