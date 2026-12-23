package com.zerock.mallapi.controller;

import com.zerock.mallapi.dto.PageRequestDTO;
import com.zerock.mallapi.dto.PageResponseDTO;
import com.zerock.mallapi.dto.TodoDTO;
import com.zerock.mallapi.service.TodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/api/todo")
public class TodoController {

    private final TodoService todoService;

    @PreAuthorize("hasAnyRole('ROLE_ADMIN')") // ADMIN 권한만 API 조회 가능 (ROLE_ 앞에 붙은 이유는 MemberDTO에서 생성자에서 붙혀주어서 그렇게 되었습니다.)
    @GetMapping("/{tno}")
    public TodoDTO get(@PathVariable(name="tno") Long tno){
        return todoService.get(tno);
    }

    @GetMapping("/list")
    public PageResponseDTO<TodoDTO> list(PageRequestDTO pageRequestDTO){
        return todoService.list(pageRequestDTO);
    }

    @PostMapping("/regist")
    public Map<String,String> register (@RequestBody TodoDTO todoDTO){

        /*
         -- localhost:8080/api/todo/regist  포스트로 JSON 형식으로 요청
        {
            "title" : "test55804",
            "writer" : "ghostwriter",
            "dueDate" : "2024-03-05"
        }
        */

        todoService.register(todoDTO);

        return Map.of("Result","Success");
    }

    @PutMapping("/{tno}")
    public  Map<String,String> update(@RequestBody TodoDTO todoDTO){
        todoService.update(todoDTO);
        return Map.of("Result","Update");
    }

    @DeleteMapping("/{tno}")
    public  Map<String,String> delete(@PathVariable(name="tno") Long tno){
        todoService.delete(tno);
        return Map.of("Result","Delete");
    }
}
