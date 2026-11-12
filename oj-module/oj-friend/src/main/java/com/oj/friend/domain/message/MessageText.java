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
@TableName("tb_message_text")
@Data
public class MessageText extends BaseEntity {

    @TableId(value = "TEXT_ID", type = IdType.ASSIGN_ID)
    private Long textId;

    private String messageTitle;

    private String messageContent;

//    @TableField(exist = false)
//    private Long recId;
}

