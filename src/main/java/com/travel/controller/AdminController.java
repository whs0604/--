package com.travel.controller;

import com.travel.dao.*;
import com.travel.entity.*;
import com.travel.service.UploadService;
import com.travel.util.InputUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserDao users;private final ScenicDao scenics;private final StrategyDao strategies;private final InteractionDao interactions;private final UploadService upload;
    private final ContentDao content;
    public AdminController(UserDao users,ScenicDao scenics,StrategyDao strategies,InteractionDao interactions,UploadService upload,ContentDao content){this.users=users;this.scenics=scenics;this.strategies=strategies;this.interactions=interactions;this.upload=upload;this.content=content;}
    @GetMapping public String dashboard(Model m){m.addAttribute("counts",content.dashboardCounts());m.addAttribute("apiLogs",content.recentApiLogs());return "admin/dashboard";}
    @GetMapping("/users")public String users(Model m){m.addAttribute("users",users.listAll());return "admin/users";}
    @PostMapping("/users/status")public String userStatus(int id,String status){users.updateStatus(id,"inactive".equals(status)?"inactive":"active");return "redirect:/admin/users";}
    @GetMapping("/scenics")public String scenics(Model m){m.addAttribute("result",scenics.page("","",1,200,true));return "admin/scenics";}
    @GetMapping("/scenics/form")public String scenicForm(@RequestParam(required=false)Integer id,Model m){if(id!=null)m.addAttribute("scenic",scenics.find(id));return "admin/scenic-form";}
    @PostMapping("/scenics/save")public String scenicSave(@RequestParam(required=false)Integer id,String name,String city,String category,String tags,String address,String summary,String content,
            String ticketPrice,String openTime,String status,@RequestParam(required=false)MultipartFile image,Model m){
        try{Scenic s=id==null?new Scenic():scenics.find(id);s.setId(id);s.setName(InputUtil.clean(name,100));s.setCity(InputUtil.clean(city,50));s.setCategory(InputUtil.clean(category,50));s.setTags(InputUtil.clean(tags,200));
            s.setAddress(InputUtil.clean(address,200));s.setSummary(InputUtil.clean(summary,500));s.setContent(InputUtil.clean(content,10000));s.setTicketPrice(new BigDecimal(ticketPrice));
            s.setOpenTime(InputUtil.clean(openTime,100));String path=upload.save(image);if(!path.isEmpty())s.setImageUrl(path);s.setStatus("offline".equals(status)?"offline":"online");scenics.save(s);return "redirect:/admin/scenics";}
        catch(RuntimeException e){m.addAttribute("error",e.getMessage());return "admin/scenic-form";}}
    @PostMapping("/scenics/delete")public String scenicDelete(int id){scenics.delete(id);return "redirect:/admin/scenics";}
    @GetMapping("/strategies")public String strategies(Model m){m.addAttribute("result",strategies.page("",1,200,null,null));return "admin/strategies";}
    @PostMapping("/strategies/audit")public String audit(int id,String status){strategies.audit(id,"approved".equals(status)?"approved":"rejected");return "redirect:/admin/strategies";}
    @GetMapping("/comments")public String comments(Model m){m.addAttribute("comments",interactions.comments(null,0,true));return "admin/comments";}
    @PostMapping("/comments/status")public String commentStatus(int id,String status){interactions.updateCommentStatus(id,"hidden".equals(status)?"hidden":"visible");return "redirect:/admin/comments";}
    @GetMapping("/api-logs")public String apiLogs(Model m){m.addAttribute("logs",content.recentApiLogs());return "admin/api-logs";}
    @GetMapping("/audit-logs")public String auditLogs(Model m){m.addAttribute("logs",content.recentAuditLogs());return "admin/audit-logs";}
}
