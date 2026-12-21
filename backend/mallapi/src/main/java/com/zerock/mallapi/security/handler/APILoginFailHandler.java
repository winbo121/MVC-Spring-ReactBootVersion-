package com.zerock.mallapi.security.handler; // 로그인 성공/실패 후 응답을 만드는 핸들러를 handler 패키지에 둔다.

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

@Log4j2
public class APILoginFailHandler implements AuthenticationFailureHandler { // API용 로그인 실패 처리기. CustomSecurityConfig의 formLogin().failureHandler()에 등록되어, 인증 실패 시 Security가 이 클래스의 onAuthenticationFailure()를 호출한다. 기본 실패 처리는 로그인 페이지로 리다이렉트하므로, React가 받을 수 있게 JSON을 직접 응답한다.
    @Override // AuthenticationFailureHandler의 실패 처리 메서드를 재정의한다. 로그인 실패가 확정되면 프레임워크가 자동으로 호출한다.
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException { // request: 실패한 요청, response: 클라이언트 응답, exception: 실패 이유(BadCredentialsException, UsernameNotFoundException 등)


        Gson gson = new Gson();

        String jsonStr = gson.toJson(Map.of("error", "ERROR_LOGIN"));
        response.setContentType("application/json"); // 응답 본문이 JSON임을 브라우저/React에 알린다. 이 헤더가 없으면 클라이언트가 일반 텍스트로 오해할 수 있다.
        PrintWriter printWriter = response.getWriter(); // 응답 본문에 글을 쓸 수 있는 출력 스트림을 연다.
        printWriter.println(jsonStr); // 만들어 둔 JSON 문자열을 응답 본문에 쓴다. React는 이 본문을 파싱해서 에러 메시지를 처리한다.
        printWriter.close(); // 출력 스트림을 닫아 응답 전송을 마무리한다. 핸들러가 여기서 끝나므로 추가 리다이렉트는 일어나지 않는다.
    }
}
