package com.until;
import java.sql.*;

// 数据库连接工具
public class DBUtil {
    // MySQL5.0 正确驱动类
    public static String driver = "com.mysql.jdbc.Driver";

    public static String url = "jdbc:mysql://localhost:3306/travel_ai?useSSL=false&useUnicode=true&characterEncoding=UTF-8";
    public static String user = "root";
    public static String pwd = "x5";

    static{
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection(){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, user, pwd);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conn;
    }

    public static void closeAll(ResultSet rs, Statement st, Connection conn){
        try {
            if(rs != null){
                rs.close();
            }
            if(st != null){
                st.close();
            }
            if(conn != null){
                conn.close();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
