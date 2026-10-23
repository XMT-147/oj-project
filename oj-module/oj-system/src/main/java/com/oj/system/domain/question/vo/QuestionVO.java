package com.oj.system.domain.question.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 20:39
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionVO {
    //前端 JavaScript 的 Number 类型无法安全存储 19 位的 Long 型 ID，导致精度截断，
    // 因此后端从数据库中查出来的ID必须将 Long 类型的 ID 序列化为 String 字符串再返回给前端。
    @JsonSerialize(using = ToStringSerializer.class)
    private Long questionId;

    private String title;

    private Integer difficulty;

    private String createName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

