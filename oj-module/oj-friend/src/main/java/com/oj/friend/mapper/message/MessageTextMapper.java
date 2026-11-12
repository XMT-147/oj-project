package com.oj.friend.mapper.message;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj.friend.domain.message.MessageText;
import com.oj.friend.domain.message.vo.MessageTextVO;


import java.util.List;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:51
 */
public interface MessageTextMapper extends BaseMapper<MessageText> {


    List<MessageTextVO> selectUserMsgList(Long userId);
}



