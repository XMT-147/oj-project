package com.oj.friend.domain.question;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oj.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 19:45
 */

//与数据库一一对应的实体类
@TableName("tb_question")
@Data
public class Question extends BaseEntity {

    //通过雪花算法生成随机ID
    @TableId(type = IdType.ASSIGN_ID)
    private Long questionId;

    private String title;

    private Integer difficulty;

    private Long timeLimit;

    private Long spaceLimit;

    private String content;

    private String questionCase;

    private String defaultCode;

    private String mainFuc;
}

