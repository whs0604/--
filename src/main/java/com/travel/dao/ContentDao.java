package com.travel.dao;

import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

@Repository
public class ContentDao extends JdbcSupport {
    private static final Map<String, String> TABLES = new LinkedHashMap<>();
    private static final Map<String, List<String>> COLUMNS = new LinkedHashMap<>();
    static {
        TABLES.put("destination", "destination");
        TABLES.put("food", "food");
        TABLES.put("restaurant", "restaurant");
        TABLES.put("accommodation", "accommodation_area");
        TABLES.put("tip", "travel_tip");
        TABLES.put("itinerary", "itinerary_template");
        TABLES.put("media", "media_asset");
        COLUMNS.put("destination", Arrays.asList("name","slug","province","adcode","intro","best_season","suggested_days","budget_level","cover_url","latitude","longitude","featured","status"));
        COLUMNS.put("food", Arrays.asList("destination_id","name","category","description","taste","avg_price","recommend_area","image_url","status"));
        COLUMNS.put("restaurant", Arrays.asList("destination_id","name","address","latitude","longitude","rating","avg_cost","specialties","image_url","source","amap_poi_id","status"));
        COLUMNS.put("accommodation", Arrays.asList("destination_id","name","advantages","disadvantages","suitable_for","transport_score","avg_price","image_url","status"));
        COLUMNS.put("tip", Arrays.asList("destination_id","title","tip_type","content","severity","status"));
        COLUMNS.put("itinerary", Arrays.asList("destination_id","title","days","theme","budget","summary","cover_url","status"));
        COLUMNS.put("media", Arrays.asList("biz_type","biz_id","url","alt_text","source","sort_order","status"));
    }

    public List<Map<String,Object>> list(String type) {
        String table = table(type);
        return execute(c -> query(c, "SELECT t.*,d.name destination_name FROM " + table + " t LEFT JOIN destination d ON " +
                destinationJoin(type) + " ORDER BY t.id DESC", Collections.emptyList()));
    }

    public Map<String,Object> find(String type, int id) {
        String table = table(type);
        return execute(c -> {
            List<Map<String,Object>> rows = query(c, "SELECT * FROM " + table + " WHERE id=?", Collections.singletonList(id));
            return rows.isEmpty() ? null : rows.get(0);
        });
    }

    public int save(String type, Integer id, Map<String,Object> values) {
        String table = table(type);
        List<String> allowed = COLUMNS.get(type);
        LinkedHashMap<String,Object> safe = new LinkedHashMap<>();
        for (String column : allowed) if (values.containsKey(column)) safe.put(column, values.get(column));
        if (safe.isEmpty()) throw new IllegalArgumentException("没有可保存的字段");
        return execute(c -> {
            if (id == null) {
                StringBuilder cols=new StringBuilder(), marks=new StringBuilder();
                List<Object> params=new ArrayList<>();
                for(Map.Entry<String,Object> e:safe.entrySet()){if(cols.length()>0){cols.append(',');marks.append(',');}cols.append('`').append(e.getKey()).append('`');marks.append('?');params.add(e.getValue());}
                PreparedStatement ps=c.prepareStatement("INSERT INTO "+table+"("+cols+") VALUES("+marks+")",Statement.RETURN_GENERATED_KEYS);
                bind(ps,params);ps.executeUpdate();ResultSet rs=ps.getGeneratedKeys();int result=rs.next()?rs.getInt(1):0;close(rs,ps);return result;
            }
            StringBuilder sets=new StringBuilder();List<Object> params=new ArrayList<>();
            for(Map.Entry<String,Object> e:safe.entrySet()){if(sets.length()>0)sets.append(',');sets.append('`').append(e.getKey()).append("`=?");params.add(e.getValue());}
            params.add(id);PreparedStatement ps=c.prepareStatement("UPDATE "+table+" SET "+sets+" WHERE id=?");bind(ps,params);ps.executeUpdate();ps.close();return id;
        });
    }

    public void delete(String type,int id){execute(c->{PreparedStatement ps=c.prepareStatement("DELETE FROM "+table(type)+" WHERE id=?");ps.setInt(1,id);ps.executeUpdate();ps.close();return null;});}

    public List<Map<String,Object>> destinations(boolean publishedOnly) {
        return execute(c -> query(c,"SELECT * FROM destination"+(publishedOnly?" WHERE status='published'":"")+" ORDER BY featured DESC,id DESC",Collections.emptyList()));
    }

    public Map<String,Object> destinationBySlug(String slug) {
        return execute(c->{List<Map<String,Object>> rows=query(c,"SELECT * FROM destination WHERE slug=? AND status='published'",Collections.singletonList(slug));return rows.isEmpty()?null:rows.get(0);});
    }

    public Map<String,Object> destinationByQuestion(String question) {
        for(Map<String,Object> d:destinations(true)){String name=String.valueOf(d.get("name"));if(question!=null&&question.contains(name))return d;}
        return null;
    }

    public List<Map<String,Object>> byDestination(String type,int destinationId) {
        String table=table(type);
        if("destination".equals(type)||"media".equals(type))return Collections.emptyList();
        return execute(c->query(c,"SELECT * FROM "+table+" WHERE destination_id=? AND status='published' ORDER BY id DESC",Collections.singletonList(destinationId)));
    }

    public List<Map<String,Object>> scenicsByDestination(int destinationId) {
        return execute(c->query(c,"SELECT * FROM scenic WHERE destination_id=? AND status='online' ORDER BY view_count DESC,id DESC",Collections.singletonList(destinationId)));
    }

    public List<Map<String,Object>> itineraryItems(int templateId) {
        return execute(c->query(c,"SELECT * FROM itinerary_item WHERE template_id=? ORDER BY day_no,sort_order,id",Collections.singletonList(templateId)));
    }

    public Map<String,Long> dashboardCounts() {
        return execute(c->{Map<String,Long> m=new LinkedHashMap<>();String[] tables={"user","destination","scenic","food","restaurant","strategy","comment","ai_chat"};
            for(String t:tables){PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM `"+t+"`");ResultSet rs=ps.executeQuery();rs.next();m.put(t,rs.getLong(1));close(rs,ps);}return m;});
    }

    public List<Map<String,Object>> recentApiLogs(){return execute(c->query(c,"SELECT * FROM api_call_log ORDER BY id DESC LIMIT 100",Collections.emptyList()));}
    public List<Map<String,Object>> recentAuditLogs(){return execute(c->query(c,"SELECT a.*,u.nickname admin_name FROM admin_audit_log a LEFT JOIN `user` u ON u.id=a.admin_id ORDER BY a.id DESC LIMIT 100",Collections.emptyList()));}

    public void logApi(String provider,String apiName,String summary,int status,boolean success,long duration,String error){
        execute(c->{PreparedStatement ps=c.prepareStatement("INSERT INTO api_call_log(provider,api_name,request_summary,status_code,success,duration_ms,error_message) VALUES(?,?,?,?,?,?,?)");
            ps.setString(1,provider);ps.setString(2,apiName);ps.setString(3,limit(summary,500));ps.setInt(4,status);ps.setInt(5,success?1:0);ps.setInt(6,(int)Math.min(duration,Integer.MAX_VALUE));ps.setString(7,limit(error,500));ps.executeUpdate();ps.close();return null;});
    }
    public void logAudit(int adminId,String module,String action,Integer targetId,String detail,String ip){
        execute(c->{PreparedStatement ps=c.prepareStatement("INSERT INTO admin_audit_log(admin_id,module,action,target_id,detail,ip) VALUES(?,?,?,?,?,?)");
            ps.setInt(1,adminId);ps.setString(2,module);ps.setString(3,action);if(targetId==null)ps.setNull(4,Types.INTEGER);else ps.setInt(4,targetId);ps.setString(5,limit(detail,500));ps.setString(6,limit(ip,50));ps.executeUpdate();ps.close();return null;});
    }

    private String table(String type){String t=TABLES.get(type);if(t==null)throw new IllegalArgumentException("未知内容类型");return t;}
    private String destinationJoin(String type){if("destination".equals(type))return "d.id=t.id";if("media".equals(type))return "1=0";return "d.id=t.destination_id";}
    private String limit(String s,int max){if(s==null)return null;return s.length()>max?s.substring(0,max):s;}
    private void bind(PreparedStatement ps,List<Object> params)throws SQLException{for(int i=0;i<params.size();i++){Object v=params.get(i);if(v==null||"".equals(v))ps.setNull(i+1,Types.VARCHAR);else ps.setObject(i+1,v);}}
    private List<Map<String,Object>> query(Connection c,String sql,List<Object> params)throws SQLException{
        PreparedStatement ps=c.prepareStatement(sql);bind(ps,params);ResultSet rs=ps.executeQuery();List<Map<String,Object>> list=new ArrayList<>();ResultSetMetaData md=rs.getMetaData();
        while(rs.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=md.getColumnCount();i++)row.put(md.getColumnLabel(i).toLowerCase(),rs.getObject(i));list.add(row);}close(rs,ps);return list;
    }
}
