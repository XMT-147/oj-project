package com.oj.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oj.job.domain.message.Message;
import com.oj.job.mapper.message.MessageMapper;
import com.oj.job.service.IMessageService;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 14:36
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

    @Override
    public boolean batchInsert(List<Message> messageList) {
        return saveBatch(messageList);
    }
}


