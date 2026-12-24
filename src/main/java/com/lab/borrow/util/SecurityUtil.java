package com.lab.borrow.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 口令摘要工具。
 * 本系统密码不落明文：注册时对密码做一次 SHA-256 摘要后入库，
 * 登录时对输入做同样摘要并与库中 password_hash 比对。
 */
public final class SecurityUtil {

    private SecurityUtil() {
    }

    /**
     * 计算文本的 SHA-256 十六进制摘要。
     *
     * @param raw 原始文本
     * @return 64 位小写十六进制字符串
     */
    public static String sha256Hex(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("待摘要内容不能为空");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // JDK 自带 SHA-256，理论不可达
            throw new IllegalStateException("当前 JVM 不支持 SHA-256", e);
        }
    }
}
