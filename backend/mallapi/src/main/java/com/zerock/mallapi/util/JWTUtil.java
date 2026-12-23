package com.zerock.mallapi.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.io.UnsupportedEncodingException;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

public class JWTUtil {

    private static String key = "1234567890123456789012345678901234567890";

    //JWT 토큰 만들기
    public static String generateToken(Map<String,Object> valueMap , int min) throws UnsupportedEncodingException {

        SecretKey key = null;

        key= Keys.hmacShaKeyFor(JWTUtil.key.getBytes("UTF-8"));

        String jwtStr = Jwts.builder()
                .setHeader(Map.of("typ","JWT"))
                .setClaims(valueMap)
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant()))
                .setExpiration(Date.from(ZonedDateTime.now().plusMinutes(min).toInstant()))
                .signWith(key)
                .compact();

        return jwtStr;
    }

    //API요청시 해더에 있는 JWT 토큰 검사
    public static Map<String,Object> validateToken(String token) throws UnsupportedEncodingException {
        Map<String, Object> claim = null;

        SecretKey key = null;

        key= Keys.hmacShaKeyFor(JWTUtil.key.getBytes("UTF-8"));

        claim = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claim;
    }

}
