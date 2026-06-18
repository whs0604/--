package com.travel.controller;

import com.travel.dao.InteractionDao;
import com.travel.dao.ScenicDao;
import com.travel.entity.*;
import com.travel.util.InputUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/scenic")
public class ScenicController {
    private final ScenicDao dao;private final InteractionDao interaction;
    public ScenicController(ScenicDao dao,InteractionDao interaction){this.dao=dao;this.interaction=interaction;}
    @GetMapping public String list(@RequestParam(defaultValue="")String keyword,@RequestParam(defaultValue="")String category,
                                   @RequestParam(defaultValue="1")int page,Model m){
        keyword=InputUtil.clean(keyword,50);category=InputUtil.clean(category,30);m.addAttribute("result",dao.page(keyword,category,Math.max(1,page),9,false));
        m.addAttribute("keyword",keyword);m.addAttribute("category",category);return "scenic/list";
    }
    @GetMapping("/{id}")public String detail(@PathVariable int id,Model m,HttpSession session){
        Scenic s=dao.find(id);if(s==null)return "error/404";dao.increaseView(id);User u=(User)session.getAttribute("loginUser");
        if(u!=null){interaction.recordBrowse(u.getId(),id);m.addAttribute("favorite",interaction.isFavorite(u.getId(),"scenic",id));}
        m.addAttribute("scenic",s);m.addAttribute("comments",interaction.comments("scenic",id,false));return "scenic/detail";
    }
}
