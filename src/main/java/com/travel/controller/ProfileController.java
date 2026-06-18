package com.travel.controller;

import com.travel.dao.InteractionDao;
import com.travel.entity.User;
import com.travel.service.UploadService;
import com.travel.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final UserService service;private final UploadService upload;private final InteractionDao interaction;
    public ProfileController(UserService service,UploadService upload,InteractionDao interaction){this.service=service;this.upload=upload;this.interaction=interaction;}
    @GetMapping public String profile(){return "profile/index";}
    @PostMapping("/update")public String update(String nickname,String gender,String phone,String email,@RequestParam(required=false)MultipartFile avatar,HttpSession s,Model m){
        User u=(User)s.getAttribute("loginUser");try{String path=upload.save(avatar);service.updateProfile(u,nickname,gender,phone,email,path.isEmpty()?u.getAvatar():path);m.addAttribute("success","资料已更新");}
        catch(RuntimeException e){m.addAttribute("error",e.getMessage());}return "profile/index";}
    @PostMapping("/password")public String password(String oldPassword,String newPassword,HttpSession s,Model m){try{service.changePassword((User)s.getAttribute("loginUser"),oldPassword,newPassword);m.addAttribute("success","密码已修改");}
        catch(RuntimeException e){m.addAttribute("error",e.getMessage());}return "profile/index";}
    @GetMapping("/favorites")public String favorites(HttpSession s,Model m){User u=(User)s.getAttribute("loginUser");m.addAttribute("favorites",interaction.favorites(u.getId()));return "profile/favorites";}
}
