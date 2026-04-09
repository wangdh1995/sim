package com.shforegoer.sim.repo;

import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.ConfigUtils;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConnectionProvider {
    public static String databaseDir = "data/";
    private static ConnectionProvider connProvider;

    private ConnectionProvider() {
        String path = getClass().getProtectionDomain().getCodeSource().getLocation().getPath();
        if (path.endsWith(".jar")) {
            path = path.substring(1, path.lastIndexOf("/") + 1);
            ConfigUtils.setConfigValue("workPath", path);
        }
    }

    private Connection sysConn;     // System config database connection

    private Connection conn;        // Project workspace data source connection

    private String url = "Default&20241011.db"; //default init datasource, such as Default.db

    private String sysUrl = "system.db";

    public void setUrl(String url) {
        this.url = url;
        this.conn = null;
    }

    public String getUrl() {
        return this.url;
    }

    public String getSysUrl() {
        return sysUrl;
    }

    public void setSysUrl(String sysUrl) {
        this.sysUrl = sysUrl;
    }

    public void commit() {
        try {
            if (!this.getConnection().getAutoCommit()) {
                this.getConnection().commit();
                this.getConnection().setAutoCommit(true);
            }
        } catch (SQLException ex) {
            try {
                this.getConnection().rollback();
            } catch (SQLException ex1) {
                Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex1);
            }
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
	 * disable AutoCommit
	 */
	public void disableAutoCommit() {
		try {
			if (this.getConnection().getAutoCommit()) {
				this.getConnection().setAutoCommit(false);
			}
		} catch (SQLException ex) {
			Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
		}
	}

    public void enableAutoCommit() {
        try {
            if (!this.getConnection().getAutoCommit()) {
                this.getConnection().setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void rollback() {
        try {
            this.getConnection().rollback();
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     *
     * @return ConnectionProvider
     */
    public static ConnectionProvider getInstance() {
        if (connProvider == null) {
            connProvider = new ConnectionProvider();
        }
        return connProvider;
    }

    /**
     * @return Connection 系统连接
     */
    public Connection getSysConnection() {
        try {
            if (this.sysConn == null) {
                Class.forName("org.sqlite.JDBC");
                String dbPath = ConfigUtils.getConfigValue("workPath") + databaseDir;
                this.sysConn = DriverManager.getConnection("jdbc:sqlite:" + dbPath + this.sysUrl);
            }
        } catch (ClassNotFoundException cnfe) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, cnfe);
        } catch (SQLException e) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, e);
        }
        return this.sysConn;
    }

    /**
     * Close DB connection
     */
    public void closeSysConnection() {
        if (this.sysConn != null) {
            try {
                this.sysConn.close();
                CommonToolUtil.println("Connection closed.");
            } catch (SQLException ex) {
                Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
    /**
     * @return Connection
     */
    public Connection getConnection() {
        try {
            if (this.conn == null) {
                Class.forName("org.sqlite.JDBC");
                String dbPath = ConfigUtils.getConfigValue("workPath") + databaseDir;
                this.conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath + this.url);
                this.restartWal();
                boolean success = this.openWalMode();
                if (success) {
                    this.setWalSizeLimit(1024);
                }
            }
        } catch (ClassNotFoundException cnfe) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, cnfe);
        } catch (SQLException e) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, e);
        }
        return this.conn;
    }

    /**
     * Close DB connection
     */
    public void closeConnection() {
        if (this.conn != null) {
            try {
                this.conn.close();
                CommonToolUtil.println("Connection of " + this.getUrl() + " is closed.");
            } catch (SQLException ex) {
                Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean restartWal() {
        Statement stmt = null;
        try {
            stmt = this.conn.createStatement();
            stmt.execute("PRAGMA wal_checkpoint(restart);");
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ex) {
                    Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        return false;
    }

    public void vacuumDB() {
        Statement stmt = null;
        try {
            stmt = this.getConnection().createStatement();
            stmt.execute("VACUUM");
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ex) {
                    Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
    }

    public boolean setWalSizeLimit(int size) {
        if (size == 0) {
            size = 1024;
        }
        Statement stmt = null;
        try {
            stmt = this.conn.createStatement();
            stmt.execute("PRAGMA journal_size_limit=" + size + ";");
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ex) {
                    Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        return false;
    }

    /**
     * 开启 SQLite 的 Write-Ahead Log 预写日志模式，大部分场景下读写性能、并发性能更佳
     * @return
     */
    public boolean openWalMode() {
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = this.conn.createStatement();
            stmt.execute("PRAGMA foreign_keys=ON;");  //SQLite默认外键是关闭的，需连接数据库后手动打开，实现级联删除
            rs = stmt.getResultSet();
            stmt.execute("PRAGMA journal_mode=WAL;");
            rs = stmt.getResultSet();
            while (rs.next()) {
                if ("wal".equalsIgnoreCase(rs.getString(1))) {
                    return true;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                if (stmt != null) {
                    stmt.close();
                }
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException ex) {
                Logger.getLogger(ConnectionProvider.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return false;
    }

}
