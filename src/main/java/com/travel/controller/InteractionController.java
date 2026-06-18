package com.travel.controller;

import com.travel.dao.InteractionDao;
import com.travel.entity.User;
import com.travel.util.InputUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.*;

@Controller
public class InteractionController {
    private final InteractionDao dao;public InteractionController(InteractionDao dao){this.dao=dao;}
    @PostMapping("/comment/add")public String comment(String targetType,int targetId,int rating,String content,HttpSession s,HttpServletRequest req){
        User u=(User)s.getAttribute("loginUser");targetType=validType(targetType);content=InputUtil.clean(content,1000);
        if(rating<1||rating>5)throw new IllegalArgumentException("评分须为1-5");dao.addComment(u.getId(),targetType,targetId,rating,content);
        return "redirect:/"+targetType+"/"+targetId;
    }
    @PostMapping("/favorite/toggle")public String favorite(String targetType,int targetId,HttpSession s){
        User u=(User)s.getAttribute("loginUser");targetType=validType(targetType);dao.toggleFavorite(u.getId(),targetType,targetId);return "redirect:/"+targetType+"/"+targetId;
    }
    private String validType(String type){if(!"scenic".equals(type)&&!"strategy".equals(type))throw new IllegalArgumentException("非法目标类型");return type;}
}
