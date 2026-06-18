package com.travel.controller;

import com.travel.dao.ScenicDao;
import com.travel.dao.StrategyDao;
import com.travel.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import javax.servlet.http.HttpSession;

@Controller
public class HomeController {
    private final ScenicDao scenicDao;private final StrategyDao strategyDao;
    public HomeController(ScenicDao scenicDao,StrategyDao strategyDao){this.scenicDao=scenicDao;this.strategyDao=strategyDao;}
    @GetMapping({"/","/home"})
    public String home(Model m,HttpSession session){
        m.addAttribute("hotScenics",scenicDao.page("","",1,6,false).getItems());
        m.addAttribute("strategies",strategyDao.page("",1,4,"approved",null).getItems());
        User u=(User)session.getAttribute("loginUser");if(u!=null)m.addAttribute("recommendations",scenicDao.recommendations(u.getId(),4));
        return "home";
    }
}
