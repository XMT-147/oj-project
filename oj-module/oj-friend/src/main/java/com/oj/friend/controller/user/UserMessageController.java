package com.oj.friend.controller.user;

import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.PageQueryDTO;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.service.user.IUserMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 15:04
 */
@RestController
@RequestMapping("/user/message")
public class UserMessageController extends BaseController {

    @Autowired
    private IUserMessageService userMessageService;

    @GetMapping("/list")
    public TableDataInfo list(PageQueryDTO dto){
            return userMessageService.list(dto);
    }
}

