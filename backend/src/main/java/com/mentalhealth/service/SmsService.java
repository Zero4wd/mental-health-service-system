package com.mentalhealth.service;

/**
 * 短信服务接口（支持多提供商：腾讯云/阿里云/短信宝等）
 * 在 application.yml 中配置 sms.provider 选择实际提供商
 */
public interface SmsService {

    /**
     * 发送验证码短信
     * @param phone  手机号
     * @param code   6位验证码
     * @return 发送成功返回 null；失败返回错误信息
     */
    String sendVerifyCode(String phone, String code);
}
