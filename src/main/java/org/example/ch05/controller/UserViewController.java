package org.example.ch05.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserViewController {

    @GetMapping("/login")
    public String login() {
        return "login"; // /login 요청이 오면 login.html 파일을 반환
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup"; // /signup 요청이 오면 signup.html 파일을 반환
    }
}