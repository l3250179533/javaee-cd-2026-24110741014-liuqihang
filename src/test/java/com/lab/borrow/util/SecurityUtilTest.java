package com.lab.borrow.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;

/**
 * SecurityUtil 的单元测试。
 * 关键校验：sha256Hex("123456") 必须等于 db/data.sql 中写入的初始口令摘要，
 * 否则演示账号将无法登录。
 */
public class SecurityUtilTest {

    /** db/data.sql 中预置的 SHA-256('123456')，两边必须一致。 */
    private static final String EXPECTED_123456 =
            "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    @Test
    public void sha256Of123456MatchesSeedData() {
        assertEquals(EXPECTED_123456, SecurityUtil.sha256Hex("123456"));
    }

    @Test
    public void digestIs64HexCharsLowercase() {
        String digest = SecurityUtil.sha256Hex("abc");
        assertEquals(64, digest.length());
        assertEquals(digest, digest.toLowerCase());
    }

    @Test
    public void differentInputGivesDifferentDigest() {
        assertNotEquals(SecurityUtil.sha256Hex("123456"), SecurityUtil.sha256Hex("123457"));
    }

    @Test
    public void nullInputRejected() {
        assertThrows(IllegalArgumentException.class, () -> SecurityUtil.sha256Hex(null));
    }
}
