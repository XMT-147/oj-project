package com.oj.judge.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oj.api.domain.UserExeResult;
import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.api.domain.vo.UserQuestionResultVO;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.constants.JudgeConstants;
import com.oj.common.core.enums.CodeRunStatus;
import com.oj.judge.domain.SandBoxExecuteResult;
import com.oj.judge.domain.UserSubmit;
import com.oj.judge.mapper.UserSubmitMapper;
import com.oj.judge.service.IJudgeService;
import com.oj.judge.service.ISandBoxPoolService;
import com.oj.judge.service.ISandBoxService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.CoderResult;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 11:42
 */
@Service
public class JudgeServiceImpl implements IJudgeService {

    @Autowired
    private ISandBoxService sandBoxService;
    @Autowired
    private UserSubmitMapper userSubmitMapper;
    @Autowired
    private ISandBoxPoolService sandBoxPoolService;
    @Override
    public UserQuestionResultVO doJudgeJavaCode(JudgeSubmitDTO judgeSubmitDTO) {
        SandBoxExecuteResult sandBoxExecuteResult =
                sandBoxPoolService.exeJavaCode(judgeSubmitDTO.getUserId(),judgeSubmitDTO.getUserCode(),judgeSubmitDTO.getInputList());
        UserQuestionResultVO userQuestionResultVO = new UserQuestionResultVO();
        if(sandBoxExecuteResult != null && CodeRunStatus.SUCCEED.equals(sandBoxExecuteResult.getRunStatus())){
            //比对1.直接结果,2.时间限制,3.空间限制
            userQuestionResultVO=doJudge(judgeSubmitDTO, sandBoxExecuteResult, userQuestionResultVO);

        }else {//代码执行失败的处理
            userQuestionResultVO.setPass(Constants.FALSE);
            if (sandBoxExecuteResult!=null){
                userQuestionResultVO.setExeMessage(sandBoxExecuteResult.getExeMessage());
            }else{
                userQuestionResultVO.setExeMessage(CodeRunStatus.UNKNOWN_FAILED.getMsg());
            }
            userQuestionResultVO.setScore(JudgeConstants.ERROR_SCORE);

        }
        saveUserSubmit(judgeSubmitDTO, userQuestionResultVO);
        return userQuestionResultVO;
    }

    private UserQuestionResultVO doJudge(JudgeSubmitDTO judgeSubmitDTO,
                                SandBoxExecuteResult sandBoxExecuteResult,
                                UserQuestionResultVO userQuestionResultVO) {


        List<String> exeOutputList = sandBoxExecuteResult.getOutputList();
        List<String> outputList = judgeSubmitDTO.getOutputList();
        if(outputList.size() != exeOutputList.size()){
            userQuestionResultVO.setScore(JudgeConstants.ERROR_SCORE);
            userQuestionResultVO.setPass(Constants.FALSE);
            userQuestionResultVO.setExeMessage(CodeRunStatus.NOT_ALL_PASSED.getMsg());
            return userQuestionResultVO;
        }
            List<UserExeResult> userExeResultList=new ArrayList<>();
        boolean passed = resultCpmpare(judgeSubmitDTO, outputList, exeOutputList, userExeResultList);
        return assembleUserQuestionResultVO(judgeSubmitDTO, sandBoxExecuteResult, userQuestionResultVO, userExeResultList, passed);

    }

    private static UserQuestionResultVO assembleUserQuestionResultVO(JudgeSubmitDTO judgeSubmitDTO,
                                                                     SandBoxExecuteResult sandBoxExecuteResult,
                                                                     UserQuestionResultVO userQuestionResultVO,
                                                                     List<UserExeResult> userExeResultList,
                                                                     boolean passed) {
        userQuestionResultVO.setUserExeResultList(userExeResultList);
        if (!passed) {
            userQuestionResultVO.setPass(Constants.FALSE);
            userQuestionResultVO.setScore(JudgeConstants.ERROR_SCORE);
            userQuestionResultVO.setExeMessage(CodeRunStatus.NOT_ALL_PASSED.getMsg());
            return userQuestionResultVO;
        }
        //判断是否超出空间限制
        if (sandBoxExecuteResult.getUseMemory() > judgeSubmitDTO.getSpaceLimit()){
            userQuestionResultVO.setPass(Constants.FALSE);
            userQuestionResultVO.setScore(JudgeConstants.ERROR_SCORE);
            userQuestionResultVO.setExeMessage(CodeRunStatus.OUT_OF_MEMORY.getMsg());
            return userQuestionResultVO;

        }
        //判断是否超出时间限制
        if (sandBoxExecuteResult.getUseTime() > judgeSubmitDTO.getTimeLimit()){
            userQuestionResultVO.setPass(Constants.FALSE);
            userQuestionResultVO.setScore(JudgeConstants.ERROR_SCORE);
            userQuestionResultVO.setExeMessage(CodeRunStatus.OUT_OF_TIME.getMsg());
            return userQuestionResultVO;

        }
        //到这里,时间空间都没有超出限制,通过后计算得分(由难度决定)
        userQuestionResultVO.setPass(Constants.TRUE);
        int core= judgeSubmitDTO.getDifficulty() * JudgeConstants.DEFAULT_SCORE;
        userQuestionResultVO.setScore(core);
        return userQuestionResultVO;
    }

    private static boolean resultCpmpare(JudgeSubmitDTO judgeSubmitDTO, List<String> outputList, List<String> exeOutputList, List<UserExeResult> userExeResultList) {
        boolean passed=true;
        for (int index = 0; index < outputList.size(); index++) {
            String output= outputList.get(index);
            String exeOutPut= exeOutputList.get(index);
            String input = judgeSubmitDTO.getInputList().get(index);
            UserExeResult userExeResult=new UserExeResult();
            userExeResult.setInput(input);
            userExeResult.setOutput(output);
            userExeResult.setExeOutput(exeOutPut);
            userExeResultList.add(userExeResult);
            if(!output.equals(exeOutPut)){
                passed=false;
            }
        }
        return passed;
    }

    private void saveUserSubmit(JudgeSubmitDTO judgeSubmitDTO, UserQuestionResultVO userQuestionResultVO) {


        UserSubmit userSubmit = new UserSubmit();
        BeanUtil.copyProperties(userQuestionResultVO, userSubmit);
        userSubmit.setUserId(judgeSubmitDTO.getUserId());
        userSubmit.setQuestionId(judgeSubmitDTO.getQuestionId());
        userSubmit.setExamId(judgeSubmitDTO.getExamId());
        userSubmit.setProgramType(judgeSubmitDTO.getProgramType());
        userSubmit.setUserCode(judgeSubmitDTO.getUserCode());
        userSubmit.setCaseJudgeRes(JSON.toJSONString(userQuestionResultVO.getUserExeResultList()));
        userSubmit.setCreateBy(judgeSubmitDTO.getUserId());
        userSubmitMapper.delete(new LambdaQueryWrapper<UserSubmit>()
                .eq(UserSubmit::getUserId, judgeSubmitDTO.getUserId())
                .eq(UserSubmit::getQuestionId, judgeSubmitDTO.getQuestionId())
                .isNull(judgeSubmitDTO.getExamId()==null,UserSubmit::getExamId)
                .eq(judgeSubmitDTO.getExamId() !=null,UserSubmit::getExamId, judgeSubmitDTO.getExamId()));
        userSubmitMapper.insert(userSubmit);
    }
}

