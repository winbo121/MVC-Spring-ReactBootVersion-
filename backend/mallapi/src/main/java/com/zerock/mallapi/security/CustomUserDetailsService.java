package com.zerock.mallapi.security; // 인증에 필요한 사용자 조회 로직을 security 패키지에 둔다.


import com.zerock.mallapi.domain.Member;
import com.zerock.mallapi.dto.MemberDTO;
import com.zerock.mallapi.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@RequiredArgsConstructor // memberRepository를 생성자로 주입받는다. 필드가 final이라서 생성 이후 다른 저장소로 바뀌지 않는다.
@Service // Spring 컨테이너에 CustomUserDetailsService Bean을 올린다. 폼 로그인 필터가 사용자 조회가 필요할 때 이 Bean의 loadUserByUsername()을 호출한다.
@Log4j2
public class CustomUserDetailsService implements UserDetailsService { // UserDetailsService를 구현해야 Spring Security가 "우리 DB에서 회원을 찾는 방법"으로 인식한다.

    private final MemberRepository memberRepository;

    @Override // UserDetailsService에 정의된 메서드를 재정의한다. 로그인 필터가 username(여기서는 이메일)을 넘기면 이 메서드가 실행된다.
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException { // username은 로그인 폼의 아이디 값이다. 이 프로젝트에서는 Member의 PK인 email을 username으로 사용한다. 반환한 UserDetails의 비밀번호와 권한으로 Security가 인증을 진행한다.

        Member member = memberRepository.getWithRoles(username); // 이메일로 회원을 조회한다. @EntityGraph 덕분에 memberRoleList(권한)까지 함께 가져와서, 이후 지연 로딩 오류 없이 권한을 꺼낼 수 있다.

        if(member == null){
            throw new UsernameNotFoundException("Not Found"); // 사용자 없음 예외를 던진다. Spring Security는 이를 로그인 실패로 보고 APILoginFailHandler를 호출한다. 존재 여부를 자세히 알려 주지 않으려고 메시지는 "Not Found"로 짧게 둔다.
        }

        MemberDTO memberDTO = new MemberDTO(
                member.getEmail(),
                member.getPw(),
                member.getNickName(),
                member.isSocial(),
                member.getMemberRoleList().stream()
                        .map(memberRole -> memberRole.name()).collect(Collectors.toList()));
        log.info(memberDTO);
        return memberDTO;
    }
}
