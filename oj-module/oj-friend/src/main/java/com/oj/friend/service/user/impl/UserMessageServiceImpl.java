package com.oj.friend.service.user.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.domain.PageQueryDTO;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.common.core.enums.ExamListType;
import com.oj.common.core.utils.ThreadLocalUtil;
import com.oj.friend.domain.exam.vo.ExamVO;
import com.oj.friend.domain.message.vo.MessageTextVO;
import com.oj.friend.manager.MessageCacheManager;
import com.oj.friend.mapper.message.MessageTextMapper;
import com.oj.friend.service.user.IUserMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/12 15:06
 */
@Service
public class UserMessageServiceImpl implements IUserMessageService {

    @Autowired
    private MessageCacheManager messageCacheManager;

    @Autowired
    private MessageTextMapper messageTextMapper;


    @Override
    public TableDataInfo list(PageQueryDTO dto) {
        //从redis当中获取竞赛列表的数据
        Long userId= ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        Long total  = messageCacheManager.getListSize(userId);
        List<MessageTextVO> messageTextVOList;
        if(total==null || total <=0){//若redis中查不到,则去数据库中查
            PageHelper.startPage(dto.getPageNum(), dto.getPageSize());
            messageTextVOList=messageTextMapper.selectUserMsgList(userId);//从数据库当中去查询竞赛列表数据
            messageCacheManager.refreshCache(userId);//刷新缓存(redis),将数据库中查到的结果同步到缓存中(redis)
            total = new PageInfo<>(messageTextVOList).getTotal();//从数据库中查总页数
        }else{//若redis中查到了,则直接从redis(缓存)中拿数据
            messageTextVOList = messageCacheManager.getMsgTextVOList(dto,userId);
        }
        if(CollectionUtil.isEmpty(messageTextVOList)){
            return TableDataInfo.empty();
        }

        return TableDataInfo.success(messageTextVOList,total);
    }
}

