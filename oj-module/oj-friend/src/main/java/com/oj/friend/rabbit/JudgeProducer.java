package com.oj.friend.rabbit;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/11 13:21
 */
import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.common.core.constants.RabbitMQConstants;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.security.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JudgeProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**生产者
     *
     * @param judgeSubmitDTO
     */
    public void produceMsg(JudgeSubmitDTO judgeSubmitDTO) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConstants.OJ_WORK_QUEUE, judgeSubmitDTO);
        } catch (Exception e) {
            log.error("生产者发送消息异常", e);
            throw new ServiceException(ResultCode.FAILED_RABBIT_PRODUCE);
        }
    }
}
