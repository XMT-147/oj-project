package com.oj.job.service;

import com.oj.job.domain.message.Message;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 14:35
 */
public interface IMessageService {
    boolean batchInsert(List<Message> messageTextList);
}

