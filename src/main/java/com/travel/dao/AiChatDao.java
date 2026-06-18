package com.travel.dao;

import com.travel.entity.AiChat;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class AiChatDao extends JdbcSupport {
    public void insert(AiChat a){execute(c->{PreparedStatement ps=c.prepareStatement("INSERT INTO ai_chat(user_id,question,answer,chat_type,call_status,provider_name) VALUES(?,?,?,?,?,?)");
        ps.setInt(1,a.getUserId());ps.setString(2,a.getQuestion());ps.setString(3,a.getAnswer());ps.setString(4,a.getChatType());ps.setString(5,a.getCallStatus());ps.setString(6,a.getProviderName());ps.executeUpdate();ps.close();return null;});}
    public List<AiChat> list(int userId){return execute(c->{PreparedStatement ps=c.prepareStatement("SELECT * FROM ai_chat WHERE user_id=? ORDER BY id DESC LIMIT 50");ps.setInt(1,userId);
        ResultSet rs=ps.executeQuery();List<AiChat> list=new ArrayList<>();while(rs.next()){AiChat a=new AiChat();a.setId(rs.getInt("id"));a.setUserId(userId);a.setQuestion(rs.getString("question"));a.setAnswer(rs.getString("answer"));
            a.setChatType(rs.getString("chat_type"));a.setCallStatus(rs.getString("call_status"));a.setProviderName(rs.getString("provider_name"));a.setCreateTime(rs.getTimestamp("create_time"));list.add(a);}close(rs,ps);return list;});}
}
