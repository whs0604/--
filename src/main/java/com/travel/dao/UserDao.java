package com.travel.dao;

import com.travel.entity.User;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UserDao extends JdbcSupport {
    public User findByUsername(String username) {
        return execute(c -> {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM `user` WHERE username=?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            User user = rs.next() ? map(rs) : null;
            close(rs, ps);
            return user;
        });
    }

    public User findById(int id) {
        return execute(c -> {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM `user` WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            User user = rs.next() ? map(rs) : null;
            close(rs, ps);
            return user;
        });
    }

    public boolean insert(User u) {
        return execute(c -> {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO `user`(username,password,nickname,gender,phone,email,role,status) VALUES(?,?,?,?,?,?,'user','active')");
            ps.setString(1, u.getUsername()); ps.setString(2, u.getPassword());
            ps.setString(3, u.getNickname()); ps.setString(4, u.getGender());
            ps.setString(5, u.getPhone()); ps.setString(6, u.getEmail());
            boolean ok = ps.executeUpdate() == 1; ps.close(); return ok;
        });
    }

    public boolean updateProfile(User u) {
        return execute(c -> {
            PreparedStatement ps = c.prepareStatement("UPDATE `user` SET nickname=?,gender=?,phone=?,email=?,avatar=? WHERE id=?");
            ps.setString(1,u.getNickname()); ps.setString(2,u.getGender()); ps.setString(3,u.getPhone());
            ps.setString(4,u.getEmail()); ps.setString(5,u.getAvatar()); ps.setInt(6,u.getId());
            boolean ok=ps.executeUpdate()==1; ps.close(); return ok;
        });
    }

    public boolean updatePassword(int id, String password) {
        return execute(c -> {
            PreparedStatement ps=c.prepareStatement("UPDATE `user` SET password=? WHERE id=?");
            ps.setString(1,password); ps.setInt(2,id); boolean ok=ps.executeUpdate()==1; ps.close(); return ok;
        });
    }

    public List<User> listAll() {
        return execute(c -> {
            List<User> list=new ArrayList<>();
            PreparedStatement ps=c.prepareStatement("SELECT * FROM `user` ORDER BY id DESC");
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs)); close(rs,ps); return list;
        });
    }

    public void updateStatus(int id, String status) {
        execute(c -> { PreparedStatement ps=c.prepareStatement("UPDATE `user` SET status=? WHERE id=? AND role<>'admin'");
            ps.setString(1,status); ps.setInt(2,id); ps.executeUpdate(); ps.close(); return null; });
    }

    private User map(ResultSet rs) throws SQLException {
        User u=new User(); u.setId(rs.getInt("id")); u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password")); u.setNickname(rs.getString("nickname"));
        u.setGender(rs.getString("gender")); u.setPhone(rs.getString("phone")); u.setEmail(rs.getString("email"));
        u.setAvatar(rs.getString("avatar")); u.setRole(rs.getString("role")); u.setStatus(rs.getString("status"));
        u.setCreateTime(rs.getTimestamp("create_time")); return u;
    }
}
