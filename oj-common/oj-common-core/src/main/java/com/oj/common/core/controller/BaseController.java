package com.oj.common.core.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.github.pagehelper.PageInfo;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.TableDataInfo;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/3 18:46
 */
public class BaseController {


    public R<Void> toR(int rows) {
        return rows > 0 ? R.ok() : R.fail();   //三目运算

    }

    public R<Void> toR(boolean result) {
        return result  ? R.ok() : R.fail();   //三目运算

    }

    //需要用到分页的请求DTO用它
    public TableDataInfo getTableDatainfo(List<?> list){
//        list==null || list.isEmpty()
        if(CollectionUtil.isEmpty(list)){
            return TableDataInfo.empty();
        }

        return TableDataInfo.success(list, new PageInfo(list).getTotal());
    }
}



