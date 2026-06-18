package com.travel.controller;

import com.travel.dao.InteractionDao;
import com.travel.dao.StrategyDao;
import com.travel.entity.*;
import com.travel.service.UploadService;
import com.travel.util.InputUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/strategy")
public class StrategyController {
    private final StrategyDao dao;private final InteractionDao interaction;private final UploadService upload;
    public StrategyController(StrategyDao dao,InteractionDao interaction,UploadService upload){this.dao=dao;this.interaction=interaction;this.upload=upload;}
    @GetMapping public String list(@RequestParam(defaultValue="")String keyword,@RequestParam(defaultValue="1")int page,Model m){
        keyword=InputUtil.clean(keyword,50);m.addAttribute("result",dao.page(keyword,Math.max(1,page),8,"approved",null));m.addAttribute("keyword",keyword);return "strategy/list";}
    @GetMapping("/{id}")public String detail(@PathVariable int id,Model m,HttpSession session){Strategy s=dao.find(id);if(s==null)return "error/404";
        User u=(User)session.getAttribute("loginUser");if(!"approved".equals(s.getAuditStatus())&&(u==null||(!u.getId().equals(s.getUserId())&&!"admin".equals(u.getRole()))))return "error/404";
        dao.increaseView(id);if(u!=null)m.addAttribute("favorite",interaction.isFavorite(u.getId(),"strategy",id));m.addAttribute("strategy",s);m.addAttribute("comments",interaction.comments("strategy",id,false));return "strategy/detail";}
    @GetMapping("/create")public String createPage(){return "strategy/form";}
    @PostMapping("/create")public String create(String title,String destination,String tags,String summary,String content,@RequestParam(required=false)MultipartFile cover,HttpSession session,Model m){
        try{User u=(User)session.getAttribute("loginUser");Strategy s=new Strategy();s.setUserId(u.getId());s.setTitle(InputUtil.clean(title,150));s.setDestination(InputUtil.clean(destination,100));
            s.setTags(InputUtil.clean(tags,200));s.setSummary(InputUtil.clean(summary,500));s.setContent(InputUtil.clean(content,10000));s.setCoverUrl(upload.save(cover));
            if(s.getTitle().isEmpty()||s.getContent().isEmpty())throw new IllegalArgumentException("标题和正文不能为空");dao.insert(s);return "redirect:/strategy/mine";}
        catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());return "strategy/form";}}
    @GetMapping("/mine")public String mine(HttpSession s,Model m){User u=(User)s.getAttribute("loginUser");m.addAttribute("result",dao.page("",1,100,null,u.getId()));return "strategy/mine";}
    @PostMapping("/delete")public String delete(int id,HttpSession s){User u=(User)s.getAttribute("loginUser");dao.delete(id,u.getId(),"admin".equals(u.getRole()));return "redirect:/strategy/mine";}
}
