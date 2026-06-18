package com.travel.dao;

import com.travel.entity.PageResult;
import com.travel.entity.Scenic;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

@Repository
public class ScenicDao extends JdbcSupport {
    public PageResult<Scenic> page(String keyword, String category, int page, int size, boolean admin) {
        String where=(admin?" WHERE 1=1":" WHERE s.status='online'")+
                (keyword.isEmpty()?"":" AND (s.name LIKE ? OR s.city LIKE ? OR s.tags LIKE ?)")+
                (category.isEmpty()?"":" AND s.category=?");
        return execute(c -> {
            int total;
            PreparedStatement count=c.prepareStatement("SELECT COUNT(*) FROM scenic s"+where);
            bindFilter(count,keyword,category); ResultSet cr=count.executeQuery(); cr.next(); total=cr.getInt(1); close(cr,count);
            String sql="SELECT s.*,COALESCE((SELECT AVG(rating) FROM comment WHERE target_type='scenic' AND target_id=s.id AND status='visible'),0) avg_rating FROM scenic s"+
                    where+" ORDER BY s.id DESC LIMIT ?,?";
            PreparedStatement ps=c.prepareStatement(sql); int i=bindFilter(ps,keyword,category);
            ps.setInt(i++,Math.max(0,(page-1)*size)); ps.setInt(i,size);
            ResultSet rs=ps.executeQuery(); List<Scenic> list=new ArrayList<>(); while(rs.next()) list.add(map(rs));
            close(rs,ps); return new PageResult<>(list,page,size,total);
        });
    }

    public Scenic find(int id) {
        return execute(c -> {
            PreparedStatement ps=c.prepareStatement("SELECT s.*,COALESCE((SELECT AVG(rating) FROM comment WHERE target_type='scenic' AND target_id=s.id AND status='visible'),0) avg_rating FROM scenic s WHERE s.id=?");
            ps.setInt(1,id); ResultSet rs=ps.executeQuery(); Scenic s=rs.next()?map(rs):null; close(rs,ps); return s;
        });
    }

    public void increaseView(int id) {
        execute(c->{PreparedStatement ps=c.prepareStatement("UPDATE scenic SET view_count=view_count+1 WHERE id=?");
            ps.setInt(1,id); ps.executeUpdate(); ps.close(); return null;});
    }

    public void save(Scenic s) {
        execute(c -> {
            boolean insert=s.getId()==null;
            String sql=insert?"INSERT INTO scenic(name,city,category,tags,address,summary,content,ticket_price,open_time,image_url,status,latitude,longitude,amap_poi_id) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)":
                    "UPDATE scenic SET name=?,city=?,category=?,tags=?,address=?,summary=?,content=?,ticket_price=?,open_time=?,image_url=?,status=?,latitude=?,longitude=?,amap_poi_id=? WHERE id=?";
            PreparedStatement ps=c.prepareStatement(sql); bindScenic(ps,s); if(!insert) ps.setInt(15,s.getId());
            ps.executeUpdate(); ps.close(); return null;
        });
    }

    public void delete(int id) {
        execute(c->{c.setAutoCommit(false);try{
            PreparedStatement a=c.prepareStatement("DELETE FROM comment WHERE target_type='scenic' AND target_id=?");a.setInt(1,id);a.executeUpdate();a.close();
            PreparedStatement b=c.prepareStatement("DELETE FROM favorite WHERE target_type='scenic' AND target_id=?");b.setInt(1,id);b.executeUpdate();b.close();
            PreparedStatement ps=c.prepareStatement("DELETE FROM scenic WHERE id=?");ps.setInt(1,id);ps.executeUpdate();ps.close();c.commit();
        }catch(SQLException e){c.rollback();throw e;}return null;});
    }

    public List<Scenic> recommendations(int userId, int limit) {
        Map<String,Integer> preferences=execute(c -> {
            String sql="SELECT s.tags,1 weight FROM browse_history b JOIN scenic s ON s.id=b.scenic_id WHERE b.user_id=? "+
                    "UNION ALL SELECT s.tags,3 FROM favorite f JOIN scenic s ON s.id=f.target_id WHERE f.user_id=? AND f.target_type='scenic' "+
                    "UNION ALL SELECT s.tags,2+cm.rating FROM comment cm JOIN scenic s ON s.id=cm.target_id WHERE cm.user_id=? AND cm.target_type='scenic'";
            PreparedStatement ps=c.prepareStatement(sql);ps.setInt(1,userId);ps.setInt(2,userId);ps.setInt(3,userId);
            ResultSet rs=ps.executeQuery();Map<String,Integer> result=new HashMap<>();
            while(rs.next()){int weight=rs.getInt("weight");String tags=rs.getString("tags");if(tags!=null)for(String tag:tags.split(",")){tag=tag.trim();if(!tag.isEmpty())result.put(tag,result.getOrDefault(tag,0)+weight);}}
            close(rs,ps);return result;
        });
        List<Scenic> candidates=new ArrayList<>(page("","",1,100,false).getItems());
        candidates.sort((a,b)->Integer.compare(recommendScore(b,preferences),recommendScore(a,preferences)));
        return candidates.subList(0,Math.min(limit,candidates.size()));
    }

    private int recommendScore(Scenic s,Map<String,Integer> preferences){
        int score=s.getViewCount()==null?0:s.getViewCount()/100;
        if(s.getTags()!=null)for(String tag:s.getTags().split(","))score+=preferences.getOrDefault(tag.trim(),0)*100;
        return score;
    }

    private int bindFilter(PreparedStatement ps,String keyword,String category)throws SQLException {
        int i=1;if(!keyword.isEmpty()){String k="%"+keyword+"%";ps.setString(i++,k);ps.setString(i++,k);ps.setString(i++,k);}
        if(!category.isEmpty())ps.setString(i++,category);return i;
    }
    private void bindScenic(PreparedStatement ps,Scenic s)throws SQLException {
        ps.setString(1,s.getName());ps.setString(2,s.getCity());ps.setString(3,s.getCategory());ps.setString(4,s.getTags());
        ps.setString(5,s.getAddress());ps.setString(6,s.getSummary());ps.setString(7,s.getContent());ps.setBigDecimal(8,s.getTicketPrice());
        ps.setString(9,s.getOpenTime());ps.setString(10,s.getImageUrl());ps.setString(11,s.getStatus());
        if(s.getLatitude()==null)ps.setNull(12,Types.DECIMAL);else ps.setDouble(12,s.getLatitude());
        if(s.getLongitude()==null)ps.setNull(13,Types.DECIMAL);else ps.setDouble(13,s.getLongitude());
        ps.setString(14,s.getAmapPoiId());
    }
    private Scenic map(ResultSet r)throws SQLException {
        Scenic s=new Scenic();s.setId(r.getInt("id"));s.setName(r.getString("name"));s.setCity(r.getString("city"));
        s.setCategory(r.getString("category"));s.setTags(r.getString("tags"));s.setAddress(r.getString("address"));
        s.setSummary(r.getString("summary"));s.setContent(r.getString("content"));s.setTicketPrice(r.getBigDecimal("ticket_price"));
        s.setOpenTime(r.getString("open_time"));s.setImageUrl(r.getString("image_url"));s.setViewCount(r.getInt("view_count"));
        s.setStatus(r.getString("status"));s.setCreateTime(r.getTimestamp("create_time"));s.setAvgRating(r.getDouble("avg_rating"));
        double lat=r.getDouble("latitude");if(!r.wasNull())s.setLatitude(lat);double lng=r.getDouble("longitude");if(!r.wasNull())s.setLongitude(lng);s.setAmapPoiId(r.getString("amap_poi_id"));return s;
    }
}
