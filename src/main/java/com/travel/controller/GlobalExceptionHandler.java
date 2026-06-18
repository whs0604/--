package com.travel.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public String badRequest(IllegalArgumentException e,Model m){m.addAttribute("message",e.getMessage());return "error/400";}
    @ExceptionHandler(Exception.class)
    public String error(Exception e,Model m){m.addAttribute("message","系统暂时无法处理该请求，请稍后重试");return "error/500";}
}
