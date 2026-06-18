package com.travel.service;

import com.travel.dao.UserDao;
import com.travel.entity.User;
import com.travel.util.InputUtil;
import com.travel.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserDao dao;
    public UserService(UserDao dao){this.dao=dao;}

    public User login(String username,String password){
        if(password==null)throw new IllegalArgumentException("用户名或密码错误");
        User u=dao.findByUsername(InputUtil.clean(username,50));
        if(u==null||!"active".equals(u.getStatus())||!PasswordUtil.verify(password,u.getPassword()))
            throw new IllegalArgumentException("用户名或密码错误");
        return u;
    }
    public void register(String username,String password,String nickname,String phone,String email){
        username=InputUtil.clean(username,50);nickname=InputUtil.clean(nickname,50);phone=InputUtil.clean(phone,20);email=InputUtil.clean(email,100);
        if(!username.matches("[A-Za-z0-9_]{4,20}"))throw new IllegalArgumentException("用户名须为4-20位字母、数字或下划线");
        if(password==null||password.length()<8||password.length()>50)throw new IllegalArgumentException("密码须为8-50位");
        if(dao.findByUsername(username)!=null)throw new IllegalArgumentException("用户名已存在");
        User u=new User();u.setUsername(username);u.setPassword(PasswordUtil.hash(password));u.setNickname(nickname);
        u.setGender("other");u.setPhone(phone);u.setEmail(email);dao.insert(u);
    }
    public void updateProfile(User login,String nickname,String gender,String phone,String email,String avatar){
        login.setNickname(InputUtil.clean(nickname,50));login.setGender(InputUtil.clean(gender,10));
        login.setPhone(InputUtil.clean(phone,20));login.setEmail(InputUtil.clean(email,100));login.setAvatar(avatar);dao.updateProfile(login);
    }
    public void changePassword(User login,String oldPassword,String newPassword){
        User current=dao.findById(login.getId());if(!PasswordUtil.verify(oldPassword,current.getPassword()))throw new IllegalArgumentException("原密码错误");
        if(newPassword==null||newPassword.length()<8||newPassword.length()>50)throw new IllegalArgumentException("新密码须为8-50位");
        dao.updatePassword(login.getId(),PasswordUtil.hash(newPassword));
    }
}
