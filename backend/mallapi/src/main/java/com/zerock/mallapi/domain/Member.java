package com.zerock.mallapi.domain;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Member {

    @Id
    private  String email;

    private  String pw;

    private String nickName;

    private boolean social;

    @ElementCollection
    @Builder.Default
    private List<MemberRole> memberRoleList = new ArrayList<>();

    public void addRole(MemberRole memberRole){
        memberRoleList.add(memberRole);
    }

    public void clearRole(){
        memberRoleList.clear();
    }

    public void changeSocial(boolean social){
        this.social = social;
    }

    public void changeNickname(String nickName) {
        this.nickName = nickName;
    }

    public void changePw(String pw){
        this.pw = pw;
    }

}
