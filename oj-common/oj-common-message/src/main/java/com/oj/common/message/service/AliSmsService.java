package com.oj.common.message.service;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/25 17:36
 */
import com.alibaba.fastjson2.JSON;
import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: xuming
 * @description: 阿里云号码认证服务（免签名测试短信）
 * @date: 2026/10/25
 */
@Component
@Slf4j
public class AliSmsService {

    // 注意：你在 AliSmsConfig 里定义的 Bean 名字叫 aliClient
    @Autowired
    private Client aliClient;

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否发送成功
     */
    public boolean sendMobileCode(String phone, String code) {
        try {
            // 构造请求，加上 SignName
            SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                    .setPhoneNumber(phone)
                    .setSignName("速通互联验证码")
                    .setTemplateCode("100001")
                    // 👇 把这里的 JSON 加上 "min":"5"
                    .setTemplateParam("{\"code\":\"" + code + "\",\"min\":\"5\"}");

            // 调用发送接口
            SendSmsVerifyCodeResponse response = aliClient.sendSmsVerifyCode(request);

            // 打印阿里云返回的完整 JSON 响应日志
            log.info("阿里云短信发送响应: {}", JSON.toJSONString(response));

            // 只要没有抛出异常，就认为请求成功发到了阿里云
            return true;

        } catch (Exception e) {
            // 捕获异常并打印错误原因
            log.error("短信发送失败，手机号: {}，失败原因: {}", phone, e.getMessage());
            return false;
        }
    }
}
//import com.alibaba.fastjson2.JSON;
//import com.aliyun.dysmsapi20170525.Client;
//import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
//import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
//import com.aliyun.dysmsapi20170525.models.SendSmsResponseBody;
//import com.google.gson.Gson;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Component
//@Slf4j
//public class AliSmsService {
//
//    @Autowired
//    private Client aliClient;
//
//    //业务配置
//    @Value("${sms.aliyun.templateCode:}")
//    private String templateCode;
//
//    @Value("${sms.aliyun.sing-name:}")
//    private String singName;
//
//    /**
//     * 发送短信验证码
//     *
//     * @param phone
//     * @param code
//     */
//    public boolean sendMobileCode(String phone, String code) {
//        Map<String, String> params = new HashMap<>();
//        params.put("code", code);
//        return sendTempMessage(phone, singName, templateCode, params);
//    }
//
//    /**
//     * 发送模板消息
//     *
//     * @param phone
//     * @param singName
//     * @param templateCode
//     * @param params
//     */
//    public boolean sendTempMessage(String phone, String singName, String templateCode,
//                                   Map<String, String> params) {
//        SendSmsRequest sendSmsRequest = new SendSmsRequest();
//        sendSmsRequest.setPhoneNumbers(phone);
//        sendSmsRequest.setSignName(singName);
//        sendSmsRequest.setTemplateCode(templateCode);
//        sendSmsRequest.setTemplateParam(JSON.toJSONString(params));
//        try {
//            SendSmsResponse sendSmsResponse = aliClient.sendSms(sendSmsRequest);
//            SendSmsResponseBody responseBody = sendSmsResponse.getBody();
//            if (!"OK".equalsIgnoreCase(responseBody.getCode())) {
//                log.error("短信{} 发送失败，失败原因:{}.... ", JSON.toJSONString(sendSmsRequest), responseBody.getMessage());
//                return false;
//            }
//            return true;
//        }  catch (Exception e) {
//            log.error("短信{} 发送失败，失败原因:{}.... ",  JSON.toJSONString(sendSmsRequest), e.getMessage());
//            return false;
//        }
//    }
//
//
//}

