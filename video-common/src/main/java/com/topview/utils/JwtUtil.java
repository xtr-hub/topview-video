package com.topview.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import com.topview.constant.MessageConstant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.topview.exception.JwtException;

//用于构建简易jwt的类
public class  JwtUtil {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String DEFAULT_KEY = "landManagementSecretKey";

    // 根据用户id和过期时间构建JWT
    public static String generateToken(String userId, String secretKey, Long expireTime) {
        try {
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
            return encodedHeader + "." + encodedPayload + "." + encodedSignature;
        } catch (Exception e) {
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
                return false;
            }

            String headerAndPayload = parts[0] + "." + parts[1];
            String expectedSignature = base64UrlEncode(calculateHMAC(headerAndPayload.getBytes(StandardCharsets.UTF_8), secretKey));

            return expectedSignature.equals(parts[2]);
        } catch (Exception e) {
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
}
