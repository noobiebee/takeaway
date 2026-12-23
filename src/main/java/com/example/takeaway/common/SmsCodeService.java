package com.example.takeaway.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 手机短信验证码（本地模拟发送）。
 *
 * <p>当前不接真实短信服务商：验证码生成后打印到后端控制台，同时由发送接口直接返回给前端，
 * 方便本地测试。接入真实短信时，把 send 方法里的日志替换成短信 SDK 调用即可。</p>
 *
 * <p>验证码保存在本机内存中，5 分钟内有效；同一手机号 60 秒内只能发送一次；
 * 连续输错 5 次后作废。与图片验证码一样，多实例部署时需要改用 Redis 等共享存储。</p>
 */
@Component
public class SmsCodeService {

    private static final Logger log = LoggerFactory.getLogger(SmsCodeService.class);

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final int CODE_LENGTH = 6;

    /** 有效期：5 分钟 */
    private static final long EXPIRE_MILLIS = 5 * 60 * 1000L;

    /** 同一手机号重发间隔：60 秒 */
    private static final long SEND_INTERVAL_MILLIS = 60 * 1000L;

    /** 最多允许输错的次数，超过后验证码作废 */
    private static final int MAX_ATTEMPTS = 5;

    /** 内存中最多保留的验证码数量，超过后先清理过期数据 */
    private static final int MAX_ENTRIES = 10000;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, SmsCode> codeStore = new ConcurrentHashMap<>();

    /**
     * 发送验证码：校验手机号格式和重发间隔后生成 6 位数字
     *
     * @return 模拟模式下返回验证码本身，供前端和接口测试使用
     */
    public String send(String phone) {
        String normalized = checkPhone(phone);
        long now = System.currentTimeMillis();

        SmsCode previous = codeStore.get(normalized);
        if (previous != null && previous.sentAt + SEND_INTERVAL_MILLIS > now) {
            long waitSeconds = (previous.sentAt + SEND_INTERVAL_MILLIS - now) / 1000 + 1;
            throw new BusinessException(ApiStatus.BAD_REQUEST, "发送太频繁，请 " + waitSeconds + " 秒后再试");
        }

        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        cleanupIfNeeded();
        codeStore.put(normalized, new SmsCode(code.toString(), now + EXPIRE_MILLIS, now, 0));

        log.info("【模拟短信】手机号 {} 的验证码：{}，5 分钟内有效", normalized, code);
        return code.toString();
    }

    /**
     * 校验验证码：成功后立即作废，防止同一个验证码被重复使用
     */
    public void validate(String phone, String code) {
        String normalized = checkPhone(phone);
        if (code == null || code.isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "请输入短信验证码");
        }

        SmsCode smsCode = codeStore.get(normalized);
        if (smsCode == null || smsCode.expireAt < System.currentTimeMillis()) {
            codeStore.remove(normalized);
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "验证码已过期，请重新获取");
        }
        if (!smsCode.code.equals(code.trim())) {
            int attempts = smsCode.attempts + 1;
            if (attempts >= MAX_ATTEMPTS) {
                codeStore.remove(normalized);
                throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "验证码错误次数过多，请重新获取");
            }
            codeStore.put(normalized, new SmsCode(smsCode.code, smsCode.expireAt, smsCode.sentAt, attempts));
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "短信验证码错误");
        }
        codeStore.remove(normalized);
    }

    /**
     * 校验手机号格式，返回去掉首尾空格的手机号
     */
    private String checkPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "请输入手机号");
        }
        String normalized = phone.trim();
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "手机号格式不正确");
        }
        return normalized;
    }

    /**
     * 数量达到上限时清理已过期的验证码，防止内存无限增长
     */
    private void cleanupIfNeeded() {
        if (codeStore.size() < MAX_ENTRIES) {
            return;
        }
        long now = System.currentTimeMillis();
        codeStore.entrySet().removeIf(entry -> entry.getValue().expireAt < now);
    }

    /**
     * 不可变记录：验证码答案、过期时间、发送时间、已输错次数
     */
    private record SmsCode(String code, long expireAt, long sentAt, int attempts) {
    }
}
