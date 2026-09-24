package com.oj.system.test.domain;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/16 13:19
 */
@TableName("test")          //MyBatis-Plus指路牌
public class TestDomain {
    private Integer testId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getTestId() {
        return testId;
    }

    public void setTestId(Integer testId) {
        this.testId = testId;
    }

    private String title;
    private String content;
}

