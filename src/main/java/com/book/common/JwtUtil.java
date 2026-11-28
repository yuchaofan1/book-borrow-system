package com.book.common;

import com.book.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JWT（HS256）实现，避免额外引入三方依赖。
 * token 只放用户 id 和过期时间，角色与启用状态每次请求从数据库读取。
 */
@Component
public class JwtUtil {
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-hours:24}")
    private long expireHours;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String createToken(User user) {
        try {
            long now = System.currentTimeMillis() / 1000;
            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", user.getId());
            claims.put("username", user.getUsername());
            claims.put("iat", now);
            claims.put("exp", now + expireHours * 3600);
            String payload = encode(objectMapper.writeValueAsBytes(claims));
            String unsigned = encode(HEADER.getBytes(StandardCharsets.UTF_8)) + "." + payload;
            return unsigned + "." + encode(hmac(unsigned));
        } catch (Exception e) {
            throw new RuntimeException("生成登录令牌失败", e);
        }
    }

    /**
     * 校验签名与过期时间，成功返回用户 id，失败返回 null。
     */
    public Integer verifyAndGetUserId(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(hmac(unsigned), actual)) return null;

            byte[] json = Base64.getUrlDecoder().decode(parts[1]);
            Map<?, ?> claims = objectMapper.readValue(json, Map.class);
            Object exp = claims.get("exp");
            if (!(exp instanceof Number)) return null;
            if (((Number) exp).longValue() * 1000 < System.currentTimeMillis()) return null;
            Object sub = claims.get("sub");
            if (!(sub instanceof Number)) return null;
            return ((Number) sub).intValue();
        } catch (Exception e) {
            return null;
        }
    }

    private String encode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private byte[] hmac(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }
}
