package com.example.takeaway.common;

import com.example.takeaway.vo.CaptchaVO;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数字验证码：生成 4 位随机数字并绘制成图片。
 * 验证码保存在本机内存中，5 分钟内有效，校验一次后立即作废；
 * 与登录失败锁定一样，多实例部署时需要改用 Redis 等共享存储。
 */
@Component
public class CaptchaService {

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;

    /** 有效期：5 分钟 */
    private static final long EXPIRE_MILLIS = 5 * 60 * 1000L;

    /** 内存中最多保留的验证码数量，超过后先清理过期数据 */
    private static final int MAX_ENTRIES = 10000;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Captcha> captchaStore = new ConcurrentHashMap<>();

    /**
     * 生成一张新验证码，返回验证码 id 和图片（Base64，可直接作为 img 的 src）
     */
    public CaptchaVO generate() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        cleanupIfNeeded();
        captchaStore.put(captchaId, new Captcha(code.toString(), System.currentTimeMillis() + EXPIRE_MILLIS));
        return new CaptchaVO(captchaId, draw(code.toString()));
    }

    /**
     * 登录前校验：无论输入对错都删除验证码，防止同一个验证码被反复尝试
     */
    public void validate(String captchaId, String code) {
        if (captchaId == null || captchaId.isBlank() || code == null || code.isBlank()) {
            throw new BusinessException(ApiStatus.BAD_REQUEST, "请输入验证码");
        }
        Captcha captcha = captchaStore.remove(captchaId);
        if (captcha == null || captcha.expireAt < System.currentTimeMillis()) {
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "验证码已过期，请点击图片刷新后重试");
        }
        if (!captcha.code.equals(code.trim())) {
            throw new BusinessException(ApiStatus.UNPROCESSABLE_ENTITY, "验证码错误");
        }
    }

    /**
     * 绘制验证码图片：浅色背景 + 干扰线 + 随机颜色的数字
     */
    private String draw(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(245, 247, 250));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            // 干扰线
            for (int i = 0; i < 6; i++) {
                g.setColor(randomColor(170, 230));
                g.setStroke(new BasicStroke(1.2f));
                g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                        random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }

            // 数字：逐个错开横坐标和高度，增加辨认难度
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
            for (int i = 0; i < code.length(); i++) {
                g.setColor(randomColor(30, 120));
                int x = 14 + i * 25;
                int y = 29 + random.nextInt(5) - 2;
                g.drawString(String.valueOf(code.charAt(i)), x, y);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new BusinessException(ApiStatus.INTERNAL_SERVER_ERROR, "验证码生成失败，请重试");
        }
    }

    /**
     * 生成指定区间内的随机颜色，避免过亮或过暗
     */
    private Color randomColor(int min, int max) {
        int range = max - min;
        return new Color(min + random.nextInt(range), min + random.nextInt(range), min + random.nextInt(range));
    }

    /**
     * 数量达到上限时清理已过期的验证码，防止内存无限增长
     */
    private void cleanupIfNeeded() {
        if (captchaStore.size() < MAX_ENTRIES) {
            return;
        }
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(entry -> entry.getValue().expireAt < now);
    }

    /**
     * 不可变记录：验证码答案与过期时间
     */
    private record Captcha(String code, long expireAt) {
    }
}
