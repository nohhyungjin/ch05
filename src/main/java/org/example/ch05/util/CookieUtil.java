package org.example.ch05.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.SerializationUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.Base64;

public class CookieUtil {

    // 1. 요청 객체(request)에서 쿠키를 찾아 반환
    public static Cookie findCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(name)) {
                return cookie;
            }
        }
        return null;
    }

    // 2. 쿠키를 직렬화(serialize)하여 Base64로 인코딩한 값으로 응답(response)에 추가
    public static void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    // 3. 쿠키의 이름을 받아 해당 쿠키를 삭제 (maxAge=0으로 설정)
    public static void deleteCookie(HttpServletRequest request, HttpServletResponse response, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(name)) {
                cookie.setValue("");
                cookie.setPath("/");
                cookie.setMaxAge(0); // 유효기간을 0으로 설정하여 삭제
                response.addCookie(cookie);
            }
        }
    }

    // 4. 객체를 직렬화하여 Base64 문자열로 변환
    public static String serialize(Object object) {
        return Base64.getEncoder()
                .encodeToString(SerializationUtils.serialize(object));
    }

    // 5. Base64로 인코딩된 문자열을 역직렬화(deserialize)하여 객체로 변환
    // (영상 05:06부터 나오는 제네릭 타입<T> 사용)
    public static <T> T deserialize(Cookie cookie, Class<T> cls) {
        byte[] decodedBytes = Base64.getUrlDecoder().decode(cookie.getValue());
        try (ByteArrayInputStream bis = new ByteArrayInputStream(decodedBytes);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            Object object = ois.readObject();
            return cls.cast(object); // 읽어온 객체를 지정된 클래스(cls) 타입으로 캐스팅
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("쿠키 역직렬화 중 오류 발생", e);
        }
    }
}