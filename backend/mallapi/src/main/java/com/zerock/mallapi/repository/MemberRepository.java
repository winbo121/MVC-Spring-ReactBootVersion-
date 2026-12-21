package com.zerock.mallapi.repository;

import com.zerock.mallapi.domain.Member;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member,String> {

    @EntityGraph(attributePaths = "memberRoleList") //조인해서 가져오기위해서 사용
    @Query("select m from Member m where m.email = :email")
    Member getWithRoles(@Param("email") String email);

}
