package com.travel.dao;

import com.until.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

abstract class JdbcSupport {
    protected interface SqlWork<T> { T run(Connection c) throws SQLException; }

    protected <T> T execute(SqlWork<T> work) {
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            return work.run(c);
        } catch (SQLException e) {
            throw new IllegalStateException("数据库操作失败", e);
        } finally {
            DBUtil.closeAll(null, null, c);
        }
    }

    protected void close(ResultSet rs, PreparedStatement ps) {
        DBUtil.closeAll(rs, ps, null);
    }
}
