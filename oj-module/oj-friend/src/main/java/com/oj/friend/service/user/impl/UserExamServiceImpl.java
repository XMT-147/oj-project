package com.oj.friend.service.user.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.common.core.enums.ExamListType;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.core.utils.ThreadLocalUtil;
import com.oj.common.security.exception.ServiceException;
import com.oj.common.security.service.TokenService;
import com.oj.friend.domain.exam.Exam;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
import com.oj.friend.domain.exam.vo.ExamVO;
import com.oj.friend.domain.user.UserExam;
import com.oj.friend.domain.user.vo.UserVO;
import com.oj.friend.manager.ExamCacheManager;
import com.oj.friend.manager.UserCacheManager;
import com.oj.friend.mapper.exam.ExamMapper;
import com.oj.friend.mapper.user.UserExamMapper;
import com.oj.friend.service.user.IUserExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/31 16:19
 */
@Service
public class UserExamServiceImpl implements IUserExamService {

    @Autowired
    private ExamMapper examMapper;

    @Autowired
    private UserExamMapper userExamMapper;

    @Autowired
    private TokenService tokenService;

    @Value("${jwt.secret}")
    private String secret;

    @Autowired
    private ExamCacheManager examCacheManager;

    @Autowired
    private UserCacheManager userCacheManager;

    /**
     * 报名
     * 报名条件:1.用户必须处于登录状态
     *        2.不能报名不存在的比赛
     *        3.不能重复报名
     *        4.已经开赛的竞赛不能报名
     */

    @Override
    public int enter(String token, Long examId) {
//        //获取当前用户的status信息
//        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);//1.获取用户id
//        UserVO user = userCacheManager.getUserById(userId);//根据id去缓存查该id对应的用户信息
//        if(user.getStatus()==0){
//            throw new ServiceException(ResultCode.FAILED_USER_BANNED);
//        }


        //1.用户必须处于登录状态(网关处逻辑已判断)

        //2.不能报名不存在的比赛
        Exam exam = examMapper.selectById(examId);
        if(exam==null){
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }

        //3.不能重复报名
        if(exam.getStartTime().isBefore(LocalDateTime.now())){
            throw new ServiceException(ResultCode.EXAM_STARTED);
        }
        //4.已经开赛的竞赛不能报名
//        Long userId=tokenService.getUserId(token,secret);
        //这里用ThreadLocal来存通过请求头获取的userId
        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        UserExam userExam = userExamMapper.selectOne(new LambdaQueryWrapper<UserExam>()
                .eq(UserExam::getExamId, examId)
                .eq(UserExam::getUserId, userId));

        if(userExam!=null){
            throw new ServiceException(ResultCode.USER_EXAM_HAS_ENTER);
        }
        examCacheManager.addUserExamCache(userId,examId);  //调用将数据存入缓存的方法(在ExamCacheManager统一管理了)

        userExam=new UserExam();
        userExam.setUserId(userId);
        userExam.setExamId(examId);
        return userExamMapper.insert(userExam);
    }

    //先查缓存中(u:e:l:用户id)  若查到则返回给前端
    //若查不到,则去数据库中查,并且将数据库中查到的数据同步到缓存
    @Override
    public TableDataInfo list(ExamQueryDTO examQueryDTO) {
        //从redis当中获取竞赛列表的数据
        Long userId=ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        examQueryDTO.setType(ExamListType.USER_EXAM_LIST.getValue());
        Long total  = examCacheManager.getListSize(ExamListType.USER_EXAM_LIST.getValue(),userId);
        List<ExamVO> examVOList;
        if(total==null || total <=0){//若redis中查不到,则去数据库中查
            PageHelper.startPage(examQueryDTO.getPageNum(), examQueryDTO.getPageSize());

            examVOList=userExamMapper.selectUserExamList(userId);//从数据库当中去查询竞赛列表数据
            examCacheManager.refreshCache(ExamListType.USER_EXAM_LIST.getValue(),userId);//刷新缓存(redis),将数据库中查到的结果同步到缓存中(redis)
            total = new PageInfo<>(examVOList).getTotal();//从数据库中查总页数
        }else{//若redis中查到了,则直接从redis(缓存)中拿数据
            examVOList = examCacheManager.getExamVOList(examQueryDTO, userId);
            total  = examCacheManager.getListSize(examQueryDTO.getType(), userId);

        }
        if(CollectionUtil.isEmpty(examVOList)){
            return TableDataInfo.empty();
        }

        return TableDataInfo.success(examVOList,total);
    }
}

