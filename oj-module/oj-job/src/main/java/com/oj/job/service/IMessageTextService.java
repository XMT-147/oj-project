package com.oj.job.service;

import com.oj.job.domain.message.MessageText;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 14:35
 */
public interface IMessageTextService {
    boolean batchInsert(List<MessageText> messageTextList);
}

