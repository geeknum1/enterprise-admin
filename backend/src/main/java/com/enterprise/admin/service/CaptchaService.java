package com.enterprise.admin.service;

import com.enterprise.admin.dto.response.CaptchaVO;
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
 * 图形验证码服务，使用内存存储（单机部署，无需 Redis）。
 */
@Component
public class CaptchaService {

    /** 验证码有效期（秒） */
    private static final long EXPIRE_SECONDS = 300;

    /** 验证码字符集，去除易混淆字符 */
    private static final char[] CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();

    /** 图片宽度 */
    private static final int WIDTH = 120;

    /** 图片高度 */
    private static final int HEIGHT = 40;

    private final Map<String, CaptchaEntry> store = new ConcurrentHashMap<>();

    private final SecureRandom random = new SecureRandom();

    /**
     * 生成图形验证码。
     *
     * @return 验证码信息
     */
    public CaptchaVO generate() {
        cleanup();
        String key = UUID.randomUUID().toString().replace("-", "");
        String code = randomCode();
        store.put(key, new CaptchaEntry(code, System.currentTimeMillis() + EXPIRE_SECONDS * 1000));
        return new CaptchaVO(key, "data:image/png;base64," + renderImage(code), EXPIRE_SECONDS);
    }

    /**
     * 校验验证码，校验成功或失败后立即失效。
     *
     * @param key  验证码标识
     * @param code 用户输入
     * @return 是否校验通过
     */
    public boolean validate(String key, String code) {
        if (key == null || code == null || key.isBlank() || code.isBlank()) {
            return false;
        }
        CaptchaEntry entry = store.remove(key);
        if (entry == null || entry.expireAt < System.currentTimeMillis()) {
            return false;
        }
        return entry.code.equalsIgnoreCase(code.trim());
    }

    /**
     * 清理过期验证码。
     */
    private void cleanup() {
        long now = System.currentTimeMillis();
        store.entrySet().removeIf(item -> item.getValue().expireAt < now);
    }

    /**
     * 生成随机验证码。
     *
     * @return 4 位验证码
     */
    private String randomCode() {
        StringBuilder builder = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            builder.append(CHARS[random.nextInt(CHARS.length)]);
        }
        return builder.toString();
    }

    /**
     * 绘制验证码图片并转为 Base64。
     *
     * @param code 验证码
     * @return PNG Base64
     */
    private String renderImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(244, 244, 245));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);

            for (int i = 0; i < 8; i++) {
                graphics.setColor(randomColor(150, 220));
                graphics.setStroke(new BasicStroke(1f));
                graphics.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                        random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }

            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            for (int i = 0; i < code.length(); i++) {
                int x = 18 + i * 26;
                int y = 30 + random.nextInt(4);
                double theta = (random.nextDouble() - 0.5) * 0.5;
                graphics.setColor(randomColor(0, 90));
                graphics.rotate(theta, x, y);
                graphics.drawString(String.valueOf(code.charAt(i)), x, y);
                graphics.rotate(-theta, x, y);
            }

            for (int i = 0; i < 40; i++) {
                graphics.setColor(randomColor(120, 200));
                graphics.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
            }
        } finally {
            graphics.dispose();
        }
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("验证码图片生成失败", e);
        }
    }

    /**
     * 生成指定范围随机颜色。
     *
     * @param min 最小值
     * @param max 最大值
     * @return 颜色
     */
    private Color randomColor(int min, int max) {
        int bound = max - min;
        return new Color(min + random.nextInt(bound), min + random.nextInt(bound), min + random.nextInt(bound));
    }

    /**
     * 验证码缓存项。
     */
    private static final class CaptchaEntry {

        private final String code;

        private final long expireAt;

        private CaptchaEntry(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }
}
