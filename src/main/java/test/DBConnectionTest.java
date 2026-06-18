package test;

import com.until.DBUtil;

import java.sql.Connection;

public class DBConnectionTest {
    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("     数据库连接测试");
        System.out.println("=====================================");
        System.out.println();
        
        Connection conn = null;
        try {
            System.out.println("正在尝试连接数据库...");
            System.out.println("连接信息: " + DBUtil.url);
            System.out.println("用户名: " + DBUtil.user);
            System.out.println();
            
            conn = DBUtil.getConnection();
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ 数据库连接成功！");
                System.out.println("连接对象: " + conn.toString());
                System.out.println();
                System.out.println("数据库驱动版本: " + conn.getMetaData().getDriverVersion());
                System.out.println("数据库产品名称: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("数据库版本: " + conn.getMetaData().getDatabaseProductVersion());
            } else {
                System.out.println("❌ 数据库连接失败！");
            }
        } catch (Exception e) {
            System.out.println("❌ 数据库连接异常！");
            System.out.println("错误信息: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                    System.out.println();
                    System.out.println("✓ 连接已关闭");
                }
            } catch (Exception e) {
                System.out.println("关闭连接时出错: " + e.getMessage());
            }
        }
        
        System.out.println();
        System.out.println("=====================================");
        System.out.println("     测试结束");
        System.out.println("=====================================");
    }
}
