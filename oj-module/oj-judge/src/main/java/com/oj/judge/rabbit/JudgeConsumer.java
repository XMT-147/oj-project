package com.oj.judge.rabbit;

import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.common.core.constants.RabbitMQConstants;
import com.oj.judge.service.IJudgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/11 13:23
 */
@
        Slf4j
@Component
public class JudgeConsumer {

    @Autowired
    private IJudgeService judgeService;

    /**消费者
     *
     * @param judgeSubmitDTO
     */
    @RabbitListener(queues = RabbitMQConstants.OJ_WORK_QUEUE)
    public void consume(JudgeSubmitDTO judgeSubmitDTO) {
        log.info("收到消息为: {}", judgeSubmitDTO);
        judgeService.doJudgeJavaCode(judgeSubmitDTO);
    }
}
