package com.travel.controller;

import com.travel.entity.User;
import com.travel.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.*;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService service;public AuthController(UserService service){this.service=service;}
    @GetMapping("/login")public String loginPage(){return "auth/login";}
    @PostMapping("/login")public String login(String username,String password,HttpServletRequest req,Model m){
        try{User u=service.login(username,password);req.changeSessionId();req.getSession().setAttribute("loginUser",u);return "redirect:/";}
        catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());return "auth/login";}
    }
    @GetMapping("/register")public String registerPage(){return "auth/register";}
    @PostMapping("/register")public String register(String username,String password,String nickname,String phone,String email,Model m){
        try{service.register(username,password,nickname,phone,email);m.addAttribute("success","注册成功，请登录");return "auth/login";}
        catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());return "auth/register";}
    }
    @PostMapping("/logout")public String logout(HttpSession s){s.invalidate();return "redirect:/";}
}
