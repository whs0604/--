package com.travel.dao;

import com.travel.entity.Comment;
import com.travel.entity.Favorite;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class InteractionDao extends JdbcSupport {
    public List<Comment> comments(String type,int targetId,boolean admin){
        return execute(c->{String sql="SELECT c.*,u.nickname user_name FROM comment c JOIN `user` u ON u.id=c.user_id WHERE 1=1"+
                (type==null?"":" AND c.target_type=?")+(targetId<=0?"":" AND c.target_id=?")+(admin?"":" AND c.status='visible'")+" ORDER BY c.id DESC";
            PreparedStatement ps=c.prepareStatement(sql);int i=1;if(type!=null)ps.setString(i++,type);if(targetId>0)ps.setInt(i,targetId);
            ResultSet rs=ps.executeQuery();List<Comment> list=new ArrayList<>();while(rs.next()){Comment m=new Comment();m.setId(rs.getInt("id"));m.setUserId(rs.getInt("user_id"));
                m.setUserName(rs.getString("user_name"));m.setTargetType(rs.getString("target_type"));m.setTargetId(rs.getInt("target_id"));m.setRating(rs.getInt("rating"));
                m.setContent(rs.getString("content"));m.setStatus(rs.getString("status"));m.setCreateTime(rs.getTimestamp("create_time"));list.add(m);}close(rs,ps);return list;});
    }
    public void addComment(int userId,String type,int targetId,int rating,String content){
        execute(c->{PreparedStatement check=c.prepareStatement("SELECT id FROM comment WHERE user_id=? AND target_type=? AND target_id=?");
            check.setInt(1,userId);check.setString(2,type);check.setInt(3,targetId);ResultSet rs=check.executeQuery();
            if(rs.next()){close(rs,check);throw new IllegalArgumentException("您已经评论过该内容");}close(rs,check);
            PreparedStatement ps=c.prepareStatement("INSERT INTO comment(user_id,target_type,target_id,rating,content,status) VALUES(?,?,?,?,?,'visible')");
            ps.setInt(1,userId);ps.setString(2,type);ps.setInt(3,targetId);ps.setInt(4,rating);ps.setString(5,content);ps.executeUpdate();ps.close();return null;});
    }
    public void updateCommentStatus(int id,String status){execute(c->{PreparedStatement ps=c.prepareStatement("UPDATE comment SET status=? WHERE id=?");ps.setString(1,status);ps.setInt(2,id);ps.executeUpdate();ps.close();return null;});}
    public void toggleFavorite(int userId,String type,int targetId){
        execute(c->{PreparedStatement q=c.prepareStatement("SELECT id FROM favorite WHERE user_id=? AND target_type=? AND target_id=?");q.setInt(1,userId);q.setString(2,type);q.setInt(3,targetId);
            ResultSet rs=q.executeQuery();if(rs.next()){int id=rs.getInt(1);close(rs,q);PreparedStatement d=c.prepareStatement("DELETE FROM favorite WHERE id=?");d.setInt(1,id);d.executeUpdate();d.close();}
            else{close(rs,q);PreparedStatement i=c.prepareStatement("INSERT INTO favorite(user_id,target_type,target_id) VALUES(?,?,?)");i.setInt(1,userId);i.setString(2,type);i.setInt(3,targetId);i.executeUpdate();i.close();}return null;});
    }
    public boolean isFavorite(int userId,String type,int targetId){return execute(c->{PreparedStatement ps=c.prepareStatement("SELECT id FROM favorite WHERE user_id=? AND target_type=? AND target_id=?");
        ps.setInt(1,userId);ps.setString(2,type);ps.setInt(3,targetId);ResultSet rs=ps.executeQuery();boolean yes=rs.next();close(rs,ps);return yes;});}
    public List<Favorite> favorites(int userId){
        return execute(c->{String sql="SELECT f.*,CASE WHEN f.target_type='scenic' THEN s.name ELSE t.title END target_name,"+
                "CASE WHEN f.target_type='scenic' THEN s.image_url ELSE t.cover_url END image_url FROM favorite f "+
                "LEFT JOIN scenic s ON f.target_type='scenic' AND s.id=f.target_id LEFT JOIN strategy t ON f.target_type='strategy' AND t.id=f.target_id WHERE f.user_id=? ORDER BY f.id DESC";
            PreparedStatement ps=c.prepareStatement(sql);ps.setInt(1,userId);ResultSet rs=ps.executeQuery();List<Favorite> list=new ArrayList<>();while(rs.next()){Favorite f=new Favorite();f.setId(rs.getInt("id"));f.setUserId(userId);
                f.setTargetType(rs.getString("target_type"));f.setTargetId(rs.getInt("target_id"));f.setTargetName(rs.getString("target_name"));f.setImageUrl(rs.getString("image_url"));f.setCreateTime(rs.getTimestamp("create_time"));list.add(f);}close(rs,ps);return list;});
    }
    public void recordBrowse(int userId,int scenicId){execute(c->{PreparedStatement ps=c.prepareStatement("INSERT INTO browse_history(user_id,scenic_id) VALUES(?,?)");ps.setInt(1,userId);ps.setInt(2,scenicId);ps.executeUpdate();ps.close();return null;});}
}
