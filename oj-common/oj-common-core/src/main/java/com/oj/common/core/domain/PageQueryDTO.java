package com.oj.common.core.domain;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/12 10:24
 */
@Data
public class PageQueryDTO {


    private Integer pageNum=1;//第几页         必传
    private Integer pageSize=10;//每页显示的题目数量  必传
}

