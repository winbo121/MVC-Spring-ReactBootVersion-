package com.zerock.mallapi.security.handler; // 로그인 성공/실패 후 응답을 만드는 핸들러를 handler 패키지에 둔다.

import com.google.gson.Gson;
import com.zerock.mallapi.dto.MemberDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

@Log4j2
public class APILoginSuccessHandler implements AuthenticationSuccessHandler { // API용 로그인 성공 처리기. CustomSecurityConfig의 formLogin().successHandler()에 등록되어, 인증 성공 시 Security가 이 클래스의 onAuthenticationSuccess()를 호출한다. 기본 성공 처리는 페이지 리다이렉트이므로, React가 받을 수 있게 JSON을 직접 응답한다.
    @Override // AuthenticationSuccessHandler의 성공 처리 메서드를 재정의한다. 아이디/비밀번호 검증이 통과하면 프레임워크가 자동으로 호출한다.
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException { // request: 성공한 로그인 요청, response: 클라이언트 응답, authentication: 인증된 사용자 정보. principal에 MemberDTO가 들어 있다.


        log.info(authentication); // Authentication 전체 내용을 로그로 출력한다. principal, 권한, authenticated=true 인지 확인할 때 사용한다.


        MemberDTO memberDTO = (MemberDTO)authentication.getPrincipal(); // principal은 "로그인한 사용자"이다. CustomUserDetailsService가 MemberDTO를 반환했기 때문에 MemberDTO로 캐스팅할 수 있다. 캐스팅해야 getClaims() 같은 MemberDTO 전용 메서드를 호출할 수 있다.
        Map<String, Object> claims = memberDTO.getClaims(); // MemberDTO에서 email, pw, nickName, social, roleNames를 Map으로 꺼낸다. 이후 JWT payload나 로그인 응답 본문으로 쓰기 좋은 형태다.
        claims.put("accessToken", ""); // 응답 Map에 accessToken 키를 추가한다. 현재는 빈 문자열이며, 이후 JWT를 발급하면 실제 액세스 토큰 문자열을 여기에 넣는다. React는 이 토큰을 저장했다가 이후 API 요청의 Authorization 헤더에 실어 보낸다.
        claims.put("refreshToken", ""); // 응답 Map에 refreshToken 키를 추가한다. 현재는 빈 문자열이며, 이후 accessToken 재발급용 리프레시 토큰을 여기에 넣는다.
        Gson gson = new Gson(); // JSON 변환기 객체를 만든다. claims Map을 문자열로 바꿀 때 사용한다.
        String jsonStr = gson.toJson(claims); // 회원 정보 + 토큰 Map을 JSON 문자열로 변환한다. 예: {"email":"...","nickName":"...","roleNames":["USER"],"accessToken":"","refreshToken":""}
        response.setContentType("application/json"); // 응답 본문이 JSON임을 브라우저/React에 알린다. 프론트엔드가 JSON으로 파싱할 수 있게 한다.
        PrintWriter printWriter = response.getWriter(); // 응답 본문에 글을 쓸 수 있는 출력 스트림을 연다.
        printWriter.println(jsonStr); // 만들어 둔 JSON 문자열을 응답 본문에 쓴다. React 로그인 성공 콜백이 이 데이터를 받아 사용자 상태와 토큰을 저장한다.
        printWriter.close(); // 출력 스트림을 닫아 응답 전송을 마무리한다. 핸들러가 여기서 끝나므로 기본 성공 리다이렉트는 일어나지 않는다.

    }
}
