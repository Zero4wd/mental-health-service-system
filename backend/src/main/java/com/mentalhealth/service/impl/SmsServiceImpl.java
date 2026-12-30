package com.mentalhealth.service.impl;

import com.mentalhealth.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 短信服务实现
 *
 * 支持的 provider（application.yml 中配置 sms.provider）：
 *   mock          - 仅打印日志，不真实发送（开发调试用）
 *   tencent       - 腾讯云短信（需要 sms.tencent.* 配置）
 *   aliyun        - 阿里云短信（需要 sms.aliyun.* 配置）
 *   smsbang       - 短信宝（需要 sms.smsbang.* 配置）
 *
 * 使用真实短信前，请先在对应平台申请签名和模板，填入配置。
 */
@Service
public class SmsServiceImpl implements SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);

    // === 通用配置（所有 provider 共用）===
    @Value("${sms.provider:mock}")
    private String provider;

    @Value("${sms.template-id:}")
    private String templateId;

    @Value("${sms.sign-name:}")
    private String signName;

    // === 腾讯云配置 ===
    @Value("${sms.tencent.secret-id:}")
    private String tencentSecretId;

    @Value("${sms.tencent.secret-key:}")
    private String tencentSecretKey;

    @Value("${sms.tencent.app-id:}")
    private String tencentAppId;

    @Value("${sms.tencent.region:ap-guangzhou}")
    private String tencentRegion;

    // === 阿里云配置 ===
    @Value("${sms.aliyun.access-key-id:}")
    private String aliyunAccessKeyId;

    @Value("${sms.aliyun.access-key-secret:}")
    private String aliyunAccessKeySecret;

    @Value("${sms.aliyun.sign-name:}")
    private String aliyunSignName;

    // === 短信宝配置 ===
    @Value("${sms.smsbang.uid:}")
    private String smsbangUid;

    @Value("${sms.smsbang.key:}")
    private String smsbangKey;

    @Value("${sms.smsbang.endpoint:http://api.smsbao.com/sms}")
    private String smsbangEndpoint;

    @Override
    public String sendVerifyCode(String phone, String code) {
        switch (provider.toLowerCase()) {
            case "mock":
                return sendMock(phone, code);
            case "tencent":
                return sendTencent(phone, code);
            case "aliyun":
                return sendAliyun(phone, code);
            case "smsbang":
                return sendSmsBang(phone, code);
            default:
                log.warn("未知的短信 provider [{}]，将使用 mock 模式", provider);
                return sendMock(phone, code);
        }
    }

    // ==================== mock 模式 ====================
    private String sendMock(String phone, String code) {
        // ✅ 开发调试用：打印到日志，不真实发短信
        // 生产环境切到真实 provider 后，此分支不会命中
        log.info("【MOCK SMS】发送验证码 | 手机号={} | 验证码={} | 有效期=10分钟", maskPhone(phone), code);
        return null; // null = 成功
    }

    // ==================== 腾讯云短信 ====================
    private String sendTencent(String phone, String code) {
        // 腾讯云短信发送逻辑（签名和模板需在腾讯云控制台申请）
        // 依赖腾讯云 SDK（cos-api 或 stand-alone sms sdk）
        // 如果 pom.xml 中添加了腾讯云 SDK 依赖，按以下方式调用：
        //
        // try {
        //     SmsMultiSender sender = new SmsMultiSender(
        //         Long.parseLong(tencentAppId), tencentSecretKey);
        //     SmsMultiSenderResult result = sender.send(0, "86",
        //         new String[]{phone},
        //         "【" + signName + "】您的验证码是 " + code + "，10分钟内有效。",
        //         "", "");
        //     if (result.result != 0) {
        //         return "腾讯云短信发送失败: " + result.errMsg;
        //     }
        // } catch (Exception e) {
        //     return "腾讯云短信异常: " + e.getMessage();
        // }
        //
        // 腾讯云 SDK Maven 依赖（pom.xml 中添加）：
        // <dependency>
        //   <groupId>com.tencentcloudapi</groupId>
        //   <artifactId>tencentcloud-sdk-java</artifactId>
        //   <version>3.1.6</version>
        // </dependency>

        if (tencentAppId.isEmpty() || tencentSecretKey.isEmpty()) {
            return "腾讯云短信未配置 (sms.tencent.app-id / sms.tencent.secret-key)，请在 application.yml 中填写";
        }
        log.warn("腾讯云短信已配置但 SDK 尚未集成，请在 pom.xml 添加腾讯云 SDK 依赖后启用", phone);
        return "腾讯云短信 SDK 未集成，请联系管理员";
    }

    // ==================== 阿里云短信 ====================
    private String sendAliyun(String phone, String code) {
        // 阿里云短信需要添加依赖：
        // <dependency>
        //   <groupId>com.aliyun</groupId>
        //   <artifactId>dysmsapi20170525</artifactId>
        //   <version>2.0.24</version>
        // </dependency>
        //
        // 使用示例：
        // Client client = new Client(
        //     new Config().setAccessKeyId(aliyunAccessKeyId)
        //                 .setAccessKeySecret(aliyunAccessKeySecret)
        //                 .setEndpoint("dysmsapi.aliyuncs.com"));
        // SendSmsRequest req = new SendSmsRequest()
        //     .setPhoneNumbers(phone)
        //     .setSignName(aliyunSignName)
        //     .setTemplateCode(templateId)
        //     .setTemplateParam("{\"code\":\"" + code + "\"}");
        // SendSmsResponse resp = client.sendSms(req);
        // if (!"OK".equals(resp.getBody().getCode())) {
        //     return "阿里云短信失败: " + resp.getBody().getMessage();
        // }

        if (aliyunAccessKeyId.isEmpty() || aliyunAccessKeySecret.isEmpty()) {
            return "阿里云短信未配置 (sms.aliyun.access-key-id / sms.aliyun.access-key-secret)，请在 application.yml 中填写";
        }
        log.warn("阿里云短信已配置但 SDK 尚未集成，请在 pom.xml 添加阿里云 SDK 依赖后启用", phone);
        return "阿里云短信 SDK 未集成，请联系管理员";
    }

    // ==================== 短信宝（HTTP 接入，无需 SDK） ====================
    private String sendSmsBang(String phone, String code) {
        if (smsbangUid.isEmpty() || smsbangKey.isEmpty()) {
            return "短信宝未配置 (sms.smsbang.uid / sms.smsbang.key)，请在 application.yml 中填写";
        }
        String content = "【" + signName + "】您的验证码是 " + code + "，10分钟内有效。";
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("u", smsbangUid);
            params.put("p", md5(smsbangKey).toLowerCase());
            params.put("m", phone);
            params.put("c", URLEncoder.encode(content, StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder(smsbangEndpoint).append("?");
            for (Map.Entry<String, String> e : params.entrySet()) {
                sb.append(e.getKey()).append("=").append(e.getValue()).append("&");
            }
            URL url = new URL(sb.toString());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            int rc = conn.getResponseCode();
            if (rc != 200) {
                return "短信宝 HTTP 错误: " + rc;
            }
            // 短信宝返回码：0=成功，其他见 http://www.smsbao.com/backcode.shtml
            String resp = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (!"0".equals(resp)) {
                String msg = smsbangError(resp);
                log.error("短信宝发送失败 [{}] phone={}", resp, maskPhone(phone));
                return "短信宝发送失败: " + msg;
            }
            log.info("短信宝发送成功 phone={}", maskPhone(phone));
            return null;
        } catch (Exception e) {
            log.error("短信宝请求异常 phone={}", maskPhone(phone), e);
            return "短信宝请求异常: " + e.getMessage();
        }
    }

    private static String smsbangError(String code) {
        switch (code) {
            case "30": return "密码错误";
            case "40": return "账号不存在";
            case "41": return "余额不足";
            case "42": return "账号过期";
            case "43": return "IP地址限制";
            case "50": return "内容含有敏感词";
            case "51": return "手机号码错误";
            default:   return "未知错误码: " + code;
        }
    }

    private static String md5(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
