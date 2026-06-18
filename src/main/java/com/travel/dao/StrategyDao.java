package com.travel.dao;

import com.travel.entity.PageResult;
import com.travel.entity.Strategy;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class StrategyDao extends JdbcSupport {
    public PageResult<Strategy> page(String keyword,int page,int size,String status,Integer userId){
        String where=" WHERE 1=1"+(status==null?"":" AND s.audit_status=?")+(userId==null?"":" AND s.user_id=?")+
                (keyword.isEmpty()?"":" AND (s.title LIKE ? OR s.destination LIKE ? OR s.tags LIKE ?)");
        return execute(c->{PreparedStatement cp=c.prepareStatement("SELECT COUNT(*) FROM strategy s"+where);
            int idx=bind(cp,status,userId,keyword);ResultSet cr=cp.executeQuery();cr.next();int total=cr.getInt(1);close(cr,cp);
            PreparedStatement ps=c.prepareStatement("SELECT s.*,u.nickname author_name FROM strategy s JOIN `user` u ON u.id=s.user_id"+where+" ORDER BY s.id DESC LIMIT ?,?");
            idx=bind(ps,status,userId,keyword);ps.setInt(idx++,(page-1)*size);ps.setInt(idx,size);ResultSet rs=ps.executeQuery();
            List<Strategy> list=new ArrayList<>();while(rs.next())list.add(map(rs));close(rs,ps);return new PageResult<>(list,page,size,total);});
    }
    public Strategy find(int id){
        return execute(c->{PreparedStatement ps=c.prepareStatement("SELECT s.*,u.nickname author_name FROM strategy s JOIN `user` u ON u.id=s.user_id WHERE s.id=?");
            ps.setInt(1,id);ResultSet rs=ps.executeQuery();Strategy s=rs.next()?map(rs):null;close(rs,ps);return s;});
    }
    public void increaseView(int id){execute(c->{PreparedStatement ps=c.prepareStatement("UPDATE strategy SET view_count=view_count+1 WHERE id=?");ps.setInt(1,id);ps.executeUpdate();ps.close();return null;});}
    public void insert(Strategy s){execute(c->{PreparedStatement ps=c.prepareStatement("INSERT INTO strategy(user_id,title,destination,tags,summary,content,cover_url,audit_status) VALUES(?,?,?,?,?,?,?,'pending')");
        ps.setInt(1,s.getUserId());ps.setString(2,s.getTitle());ps.setString(3,s.getDestination());ps.setString(4,s.getTags());
        ps.setString(5,s.getSummary());ps.setString(6,s.getContent());ps.setString(7,s.getCoverUrl());ps.executeUpdate();ps.close();return null;});}
    public void delete(int id,int userId,boolean admin){execute(c->{c.setAutoCommit(false);try{
        PreparedStatement own=c.prepareStatement(admin?"SELECT id FROM strategy WHERE id=?":"SELECT id FROM strategy WHERE id=? AND user_id=?");
        own.setInt(1,id);if(!admin)own.setInt(2,userId);ResultSet rs=own.executeQuery();boolean allowed=rs.next();close(rs,own);
        if(allowed){PreparedStatement a=c.prepareStatement("DELETE FROM comment WHERE target_type='strategy' AND target_id=?");a.setInt(1,id);a.executeUpdate();a.close();
            PreparedStatement b=c.prepareStatement("DELETE FROM favorite WHERE target_type='strategy' AND target_id=?");b.setInt(1,id);b.executeUpdate();b.close();
            PreparedStatement ps=c.prepareStatement("DELETE FROM strategy WHERE id=?");ps.setInt(1,id);ps.executeUpdate();ps.close();}
        c.commit();}catch(SQLException e){c.rollback();throw e;}return null;});}
    public void audit(int id,String status){execute(c->{PreparedStatement ps=c.prepareStatement("UPDATE strategy SET audit_status=? WHERE id=?");ps.setString(1,status);ps.setInt(2,id);ps.executeUpdate();ps.close();return null;});}
    private int bind(PreparedStatement ps,String status,Integer userId,String keyword)throws SQLException{int i=1;if(status!=null)ps.setString(i++,status);if(userId!=null)ps.setInt(i++,userId);if(!keyword.isEmpty()){String k="%"+keyword+"%";ps.setString(i++,k);ps.setString(i++,k);ps.setString(i++,k);}return i;}
    private Strategy map(ResultSet r)throws SQLException{Strategy s=new Strategy();s.setId(r.getInt("id"));s.setUserId(r.getInt("user_id"));s.setAuthorName(r.getString("author_name"));
        s.setTitle(r.getString("title"));s.setDestination(r.getString("destination"));s.setTags(r.getString("tags"));s.setSummary(r.getString("summary"));
        s.setContent(r.getString("content"));s.setCoverUrl(r.getString("cover_url"));s.setAuditStatus(r.getString("audit_status"));s.setViewCount(r.getInt("view_count"));s.setCreateTime(r.getTimestamp("create_time"));return s;}
}
