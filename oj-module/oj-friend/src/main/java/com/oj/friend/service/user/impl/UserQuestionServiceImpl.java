package com.oj.friend.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;


import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.oj.api.RemoteJudgeService;
import com.oj.api.domain.UserExeResult;
import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.api.domain.vo.UserQuestionResultVO;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.domain.R;
import com.oj.common.core.enums.ProgramType;
import com.oj.common.core.enums.QuestionResType;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.core.utils.ThreadLocalUtil;
import com.oj.common.security.exception.ServiceException;
import com.oj.friend.domain.question.Question;
import com.oj.friend.domain.question.QuestionCase;
import com.oj.friend.domain.question.es.QuestionES;
import com.oj.friend.domain.user.UserSubmit;
import com.oj.friend.domain.user.dto.UserSubmitDTO;

import com.oj.friend.elasticsearch.QuestionRepository;
import com.oj.friend.mapper.question.QuestionMapper;
import com.oj.friend.mapper.user.UserSubmitMapper;
import com.oj.friend.rabbit.JudgeProducer;
import com.oj.friend.service.user.IUserQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;



/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/8 16:26
 */
@Service
public class UserQuestionServiceImpl implements IUserQuestionService {

    @Autowired
    private QuestionRepository questionRepository;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private RemoteJudgeService remoteJudgeService;
    @Autowired
    private JudgeProducer judgeProducer;
    @Autowired
    private UserSubmitMapper userSubmitMapper;


    @Override
    public R<UserQuestionResultVO> submit(UserSubmitDTO submitDTO) {
        Integer programType = submitDTO.getProgramType();
        if (ProgramType.JAVA.getValue().equals(programType)) {
            //按照java逻辑处理
            JudgeSubmitDTO judgeSubmitDTO = assembleJudgeSubmitDTO(submitDTO);
            //通过 OpenFeign 在用户服务(oj-friend)调用远程判题服务(oj-judge)执行Java 代码判题
            return remoteJudgeService.doJudgeJavaCode(judgeSubmitDTO);
        }
        throw new ServiceException(ResultCode.FAILED_NOT_SUPPORT_PROGRAM);
    }

    @Override
    public boolean rabbitSubmit(UserSubmitDTO submitDTO) {
        //1.先对前端传来的参数进行封装
        Integer programType = submitDTO.getProgramType();
        if (ProgramType.JAVA.getValue().equals(programType)) {
            //按照java逻辑处理
            JudgeSubmitDTO judgeSubmitDTO = assembleJudgeSubmitDTO(submitDTO);
        //2.将判题任务发送到 RabbitMQ 消息队列中
            judgeProducer.produceMsg(judgeSubmitDTO);
            return true;
        }
        throw new ServiceException(ResultCode.FAILED_NOT_SUPPORT_PROGRAM);
    }

    @Override
    public UserQuestionResultVO exeResult(Long examId, Long questionId, String currentTime) {
        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        UserSubmit userSubmit= userSubmitMapper.selectCurrentUserSubmit(userId,examId,questionId,currentTime);
        UserQuestionResultVO resultVO = new UserQuestionResultVO();
        if(userSubmit ==null){
            resultVO.setPass(QuestionResType.IN_JUDGE.getValue());
        }else{
            resultVO.setPass(userSubmit.getPass());
            resultVO.setExeMessage(userSubmit.getExeMessage());
            if(StrUtil.isNotEmpty(userSubmit.getCaseJudgeRes())){
                resultVO.setUserExeResultList(JSON.parseArray(userSubmit.getCaseJudgeRes(), UserExeResult.class));
            }
        }
        return resultVO;
    }

    private JudgeSubmitDTO assembleJudgeSubmitDTO(UserSubmitDTO submitDTO) {
        //先从ES中查
        Long questionId = submitDTO.getQuestionId();
        //若查不出来则返回的是orElse里的值,这里也就是null
        QuestionES questionES = questionRepository.findById(questionId).orElse(null);//加orElse是因为findById返回的是optional对象
        JudgeSubmitDTO judgeSubmitDTO=new JudgeSubmitDTO();
        if(questionES != null) {
            BeanUtil.copyProperties(questionES,judgeSubmitDTO);

        }else{//再去数据库里查
            Question question = questionMapper.selectById(questionId);
            BeanUtil.copyProperties(question,judgeSubmitDTO);
            //查到后,同步给ES,下次就可以在ES里查
            questionES =new QuestionES();
            BeanUtil.copyProperties(question,questionES);
            questionRepository.save(questionES);
        }
        judgeSubmitDTO.setUserId(ThreadLocalUtil.get(Constants.USER_ID,Long.class));
        judgeSubmitDTO.setExamId(submitDTO.getExamId());
        judgeSubmitDTO.setProgramType(submitDTO.getProgramType());

        judgeSubmitDTO.setUserCode(codeConnect(submitDTO.getUserCode(),questionES.getMainFuc()));
        List<QuestionCase> questionCaseList = JSONUtil.toList(questionES.getQuestionCase(), QuestionCase.class);
        List<String> inputList = questionCaseList.stream().map(QuestionCase::getInput).collect(Collectors.toList());
        judgeSubmitDTO.setInputList(inputList);
        List<String> outputList = questionCaseList.stream().map(QuestionCase::getOutput).collect(Collectors.toList());
        judgeSubmitDTO.setOutputList(outputList);
        return judgeSubmitDTO;
    }
    //用户输入的代码拼接main函数的方法
    private String codeConnect(String userCode, String mainFunc) {
        String targetCharacter = "}";
        int targetLastIndex = userCode.lastIndexOf(targetCharacter);
        if (targetLastIndex != -1) {
            return userCode.substring(0, targetLastIndex) + "\n" + mainFunc + "\n" + userCode.substring(targetLastIndex);
        }
        throw new ServiceException(ResultCode.FAILED);
    }
}

