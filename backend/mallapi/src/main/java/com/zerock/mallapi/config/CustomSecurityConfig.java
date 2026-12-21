package com.zerock.mallapi.config; // 이 클래스가 속한 패키지. Spring Security 관련 설정 클래스들을 config 폴더에 모아 둔다.

import com.zerock.mallapi.security.handler.APILoginFailHandler;
import com.zerock.mallapi.security.handler.APILoginSuccessHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration // Spring에게 "이 클래스는 설정 클래스"라고 알린다. 서버 시작 시 @Bean 메서드들이 실행되어 보안 설정이 등록된다.
@Log4j2
@RequiredArgsConstructor // 나중에 JWT 필터 등을 필드로 주입할 때 생성자 주입을 쓰기 위해 붙여 둔 형태다. 지금은 필수 필드가 없다.
public class CustomSecurityConfig { // Spring Security의 보안 규칙을 정의하는 클래스. 로그인 방식, 세션, CORS, 비밀번호 암호화를 여기서 정한다.

    @Bean // 반환값인 SecurityFilterChain을 Spring Bean으로 등록한다. Spring Security는 이 Bean을 보고 모든 HTTP 요청에 보안 필터를 적용한다.
    public SecurityFilterChain filterChain(HttpSecurity http) throws  Exception{ // Spring이 HttpSecurity 객체를 넘겨 준다. 이 객체에 규칙을 하나씩 쌓은 뒤 build()로 필터 체인을 만든다.

        log.info("---------------------------security config1---------------------------"); // 보안 설정이 실제로 로딩됐는지 확인하는 시작 로그

        http.cors(httpSecurityCorsConfigurer -> { // 브라우저의 CORS 정책을 이 설정에 연결한다. React(다른 포트)에서 API를 호출하려면 CORS 허용이 필요하다.
            httpSecurityCorsConfigurer.configurationSource(corsConfigurationSource()); // 아래에서 만든 CORS 규칙 조회기를 Security에 등록한다. 요청이 오면 이 규칙으로 허용 여부를 판단한다.
        });
        http.sessionManagement(sessionConfig -> // 로그인 상태를 서버 세션으로 유지할지 정한다. REST API에서는 세션 대신 토큰을 쓰는 경우가 많다.
                sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS)); // STATELESS: 세션을 새로 만들지도, 기존 세션을 쓰지도 않는다. 요청마다 인증 정보를 다시 확인하는 방식이다.

        http.sessionManagement(httpSecuritySessionManagementConfigurer -> { // 세션 정책을 한 번 더 설정한다. 뒤에 쓴 값이 앞의 STATELESS를 덮어쓴다.
            httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.NEVER); // NEVER: Spring Security가 세션을 직접 만들지는 않는다. 이미 세션이 있으면 그 세션은 사용할 수 있다. 최종 적용 값은 이 NEVER이다.
        });

        http.csrf(config -> config.disable()); // CSRF 보호를 끈다. 브라우저 폼/세션 기반 공격을 막는 기능인데, REST API + 토큰 방식에서는 보통 끄고 사용한다. 끄지 않으면 POST 로그인이 CSRF 토큰 없이 거절될 수 있다.

        http.formLogin(config -> { // 아이디/비밀번호 폼 로그인 방식을 켠다. 기본 로그인 URL은 /login 이지만, 아래에서 API 경로로 바꾼다.
            config.loginPage("/api/member/login"); // 로그인 처리 URL을 /api/member/login 으로 지정한다. 클라이언트는 이 주소로 username, password를 POST하면 된다. 인증이 필요한데 로그인되지 않은 요청이 오면 Security가 이 경로를 로그인 페이지로 본다.
            config.successHandler(new APILoginSuccessHandler()); // 로그인 성공 시 기본 동작(리다이렉트) 대신 APILoginSuccessHandler를 호출한다. 성공 응답을 JSON으로 주기 위해 사용한다. new로 직접 만들어 Security에 넘긴다.
            config.failureHandler(new APILoginFailHandler()); // 로그인 실패 시 기본 동작(에러 페이지 이동) 대신 APILoginFailHandler를 호출한다. 실패 응답을 JSON으로 주기 위해 사용한다.
        });

        return http.build(); // 지금까지 쌓은 보안 규칙을 SecurityFilterChain으로 완성해 반환한다. 이후 모든 요청은 이 체인의 필터를 통과한다.
    }

    @Bean // CORS 규칙 조회기를 Spring Bean으로 등록한다. 위 filterChain의 cors 설정과 Spring MVC가 이 Bean을 사용한다.
    public CorsConfigurationSource corsConfigurationSource() { // 어떤 출처의 브라우저 요청을 허용할지 규칙을 만들어 반환한다.
        log.info("---------------------------security config2---------------------------"); // CORS 설정 Bean이 생성됐는지 확인하는 로그
        CorsConfiguration configuration = new CorsConfiguration(); // CORS 허용 규칙을 담을 빈 객체를 만든다. 여기에 Origin, Method, Header를 채운다.
        configuration.setAllowedOriginPatterns(Arrays.asList("*")); // 요청을 보낸 프론트엔드 주소(Origin)를 모두 허용한다. "*" 패턴이라 개발 중 포트가 달라도 호출할 수 있다. allowCredentials(true)와 함께 쓰려면 정확한 Origin 대신 패턴을 써야 한다.
        configuration.setAllowedMethods(Arrays.asList("HEAD", "GET", "POST", "PUT", "DELETE")); // 브라우저가 보낼 수 있는 HTTP 메서드를 지정한다. 로그인 POST, 조회 GET, 수정 PUT, 삭제 DELETE가 여기에 포함된다.
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type")); // 브라우저가 요청에 실을 수 있는 헤더를 지정한다. Authorization은 이후 JWT를 실을 때, Content-Type은 JSON 전송 시 필요하다.
        configuration.setAllowCredentials(true); // 쿠키나 Authorization 같은 인증 정보를 포함한 요청을 허용한다. true이면 응답에 Access-Control-Allow-Credentials가 붙는다.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource(); // URL별로 CORS 규칙을 찾아 주는 객체를 만든다. Security의 cors()가 이 객체를 사용한다.
        source.registerCorsConfiguration("/**", configuration); // 모든 경로("/**")에 위에서 만든 CORS 규칙을 적용한다. /api/member/login 도 이 규칙에 포함된다.
        return source; // 완성된 CORS 설정 조회기를 반환한다. 브라우저의 preflight(OPTIONS) 요청도 이 규칙으로 처리된다.
    }

    @Bean // PasswordEncoder를 Spring Bean으로 등록한다. Spring Security는 로그인 시 이 Bean으로 입력 비밀번호와 DB 비밀번호를 비교한다.
    public PasswordEncoder passwordEncoder(){ // 비밀번호를 어떻게 암호화하고 검증할지 정한다. CustomUserDetailsService가 DB에서 가져온 암호화된 pw와 사용자가 입력한 평문을 비교할 때 사용된다.
        return new BCryptPasswordEncoder(); // BCrypt 방식 인코더를 반환한다. 같은 비밀번호라도 매번 다른 해시가 나오고, matches()로 평문과 해시를 비교한다. 회원 가입 때 비밀번호를 저장할 때도 이 Bean을 사용한다.
    }

}
