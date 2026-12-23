package com.zerock.mallapi.security.filter;

import com.zerock.mallapi.dto.MemberDTO;
import com.zerock.mallapi.util.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Log4j2
public class JWTCheckFilter extends OncePerRequestFilter {

    //JWT토큰을 체크하지 않는것들을 추가하는 곳
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {

        String path = request.getRequestURI();

        log.info("checkoutUrl"+path);

        if(path.startsWith("/api/member/")){
            return true;
        }

        return false;
    }

    //JWT 토큰을 체크하는 곳
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeaderStr = request.getHeader("Authorization");

        String accessToken = authHeaderStr.substring(7);

        Map<String,Object> claims = JWTUtil.validateToken(accessToken);

        log.info(claims);

        String email = (String) claims.get("email");
        String pw = (String) claims.get("pw");
        String nickName = (String) claims.get("nickName");
        boolean social = (boolean) claims.get("social");
        List<String> roleNames = (List<String>) claims.get("roleNames");

        MemberDTO memberDTO = new MemberDTO( email, pw, nickName, social,
                roleNames);

        ////사용자 권한별로 API를 조회를 할수있고 없고를 결정할수 있습니다.
        UsernamePasswordAuthenticationToken authenticationToken
                = new UsernamePasswordAuthenticationToken(memberDTO,pw,memberDTO.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);
    }
}
