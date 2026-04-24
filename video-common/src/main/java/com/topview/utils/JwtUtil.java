package com.topview.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Map;
import com.topview.constant.MessageConstant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.topview.exception.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//用于构建简易jwt的类
public class  JwtUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String DEFAULT_KEY = "landManagementSecretKey";

    // 根据用户id和过期时间构建JWT
    public static String generateToken(String userId, String secretKey, Long expireTime) {
        try {
            logger.debug("生成JWT Token，用户ID: {}", userId);
            // 创建头部信息
            String headerJson = "{\"typ\":\"JWT\",\"alg\":\"HS256\"}";
            String encodedHeader = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));

            // 创建载荷信息
            long currentTime = System.currentTimeMillis();
            long expirationTime = currentTime + expireTime;
            String payloadJson = String.format(
                    "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
                    userId, currentTime / 1000, expirationTime / 1000
            );
            String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));

            // 创建签名
            String signatureData = encodedHeader + "." + encodedPayload;
            byte[] signatureBytes = calculateHMAC(signatureData.getBytes(StandardCharsets.UTF_8), secretKey);
            String encodedSignature = base64UrlEncode(signatureBytes);

            // 组合完整的JWT
            String token = encodedHeader + "." + encodedPayload + "." + encodedSignature;
            logger.debug("JWT Token生成成功");
            return token;
        } catch (Exception e) {
            logger.error("JWT Token生成失败", e);
            throw new JwtException(MessageConstant.JWT_GENERATE_ERROR);
        }
    }

    // 使用默认密钥生成令牌
    public static String generateToken(String userId) {
        return generateToken(userId, DEFAULT_KEY, 24 * 60 * 60 * 1000L); // 默认24小时过期
    }

    // 解析JWT并返回载荷数据
    public static String parsePayload(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new JwtException(MessageConstant.JWT_INVALID);
        }

        return base64UrlDecode(parts[1]);
    }

    // 验证JWT
    public static boolean validateToken(String token, String secretKey) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                logger.debug("Token格式不正确");
                return false;
            }

            String headerAndPayload = parts[0] + "." + parts[1];
            String expectedSignature = base64UrlEncode(calculateHMAC(headerAndPayload.getBytes(StandardCharsets.UTF_8), secretKey));

            boolean valid = expectedSignature.equals(parts[2]);
            if (!valid) {
                logger.debug("Token签名验证失败");
            }
            return valid;
        } catch (Exception e) {
            logger.warn("Token验证异常", e);
            return false;
        }
    }

    // 验证令牌并检查是否过期
    public static boolean validateTokenWithExpiration(String token, String secretKey) {
        try {
            // 首先验证签名
            if (!validateToken(token, secretKey)) {
                return false;
            }

            // 然后检查是否过期
            String payloadJson = parsePayload(token);
            ObjectMapper mapper = new ObjectMapper();
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue(payloadJson, new TypeReference<Map<String, Object>>() {});

            Object expObj = payload.get("exp");
            if (expObj == null) {
                return false; // 没有过期时间字段
            }
            long exp = toLong(expObj);

            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            return exp > currentTimeSeconds;
        } catch (Exception e) {
            return false;
        }
    }

    // 从JWT中提取用户ID
    public static String getUserIdFromToken(String token) {
        try {
            String payloadJson = parsePayload(token);
            ObjectMapper mapper = new ObjectMapper();
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue(payloadJson, new TypeReference<Map<String, Object>>() {});

            return (String) payload.get("sub");
        } catch (Exception e) {
            return null;
        }
    }

    // 检查令牌是否过期
    public static boolean isTokenExpired(String token) {
        try {
            String payloadJson = parsePayload(token);
            ObjectMapper mapper = new ObjectMapper();
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue(payloadJson, new TypeReference<Map<String, Object>>() {});

            Object expObj = payload.get("exp");
            if (expObj == null) {
                return true; // 没有过期时间字段，认为已过期
            }
            long exp = toLong(expObj);

            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            return exp <= currentTimeSeconds;
        } catch (Exception e) {
            return true; // 解析出错认为已过期
        }
    }

    // Base64编码方法（JWT URL安全版本）
    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getEncoder()
                .encodeToString(bytes)
                .replace('+', '-')
                .replace('/', '_')
                .replace("=", "");
    }

    // Base64解码方法（JWT URL安全版本）
    private static String base64UrlDecode(String encodedStr) {
        // 补充缺失的填充字符
        String paddedEncodedStr = encodedStr;
        int paddingNeeded = (4 - (encodedStr.length() % 4)) % 4;
        for (int i = 0; i < paddingNeeded; i++) {
            paddedEncodedStr += "=";
        }

        // 替换URL安全的字符为标准Base64字符
        paddedEncodedStr = paddedEncodedStr.replace('-', '+').replace('_', '/');

        byte[] decodedBytes = Base64.getDecoder().decode(paddedEncodedStr);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }


    private static long toLong(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        if (obj instanceof String) {
            return Long.parseLong((String) obj);
        }
        throw new IllegalArgumentException(MessageConstant.TO_LONG_ERROR + obj);
    }

    // 计算HMAC-SHA256
    private static byte[] calculateHMAC(byte[] data, String secretKey) throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
        Mac mac = Mac.getInstance(HMAC_SHA256);
        mac.init(secretKeySpec);
        return mac.doFinal(data);
    }

    private static final int BCRYPT_COST = 12;
    private static final String BCRYPT_PREFIX = "$2a$";

    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        try {
            logger.debug("开始加密密码");
            byte[] salt = generateSalt();
            String saltStr = base64UrlEncode(salt);
            String hashed = bcryptHash(password, saltStr);
            String result = BCRYPT_PREFIX + String.format("%02d", BCRYPT_COST) + "$" + saltStr + "$" + hashed;
            logger.debug("密码加密完成");
            return result;
        } catch (Exception e) {
            logger.error("密码加密失败", e);
            throw new RuntimeException("密码加密失败", e);
        }
    }

    public static boolean verifyPassword(String password, String hashedPassword) {
        if (password == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            String[] parts = hashedPassword.split("\\$");
            if (parts.length != 4 || !parts[1].equals("2a")) {
                logger.debug("密码哈希格式不正确");
                return false;
            }
            int cost = Integer.parseInt(parts[2]);
            String salt = parts[3].substring(0, parts[3].lastIndexOf('$'));
            String hash = parts[3].substring(parts[3].lastIndexOf('$') + 1);
            String computedHash = bcryptHash(password, salt);
            boolean match = constantTimeEquals(hash, computedHash);
            if (!match) {
                logger.debug("密码验证失败");
            }
            return match;
        } catch (Exception e) {
            logger.warn("密码验证异常", e);
            return false;
        }
    }

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    private static String bcryptHash(String password, String salt) throws NoSuchAlgorithmException, InvalidKeyException {
        String saltedPassword = password + salt;
        byte[] hashed = calculateHMAC(saltedPassword.getBytes(StandardCharsets.UTF_8), salt);
        for (int i = 0; i < (1 << BCRYPT_COST); i++) {
            hashed = calculateHMAC(hashed, salt);
        }
        return base64UrlEncode(hashed);
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
