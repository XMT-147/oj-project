package com.oj.friend.domain.message;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oj.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 14:27
 */
@TableName("tb_message")
@Data
public class Message extends BaseEntity {

    @TableId(value = "MESSAGE_ID", type = IdType.ASSIGN_ID)
    private Long messageId;

    private Long textId;

    private Long sendId;

    private Long recId;

}
