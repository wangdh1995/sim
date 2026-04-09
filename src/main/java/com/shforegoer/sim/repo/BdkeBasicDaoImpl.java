package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.CustomParams;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanHandler;

import java.sql.Connection;

/**
 *
 */
public abstract class BdkeBasicDaoImpl {

    protected final QueryRunner queryRunner;
    
    protected ConnectionProvider connProvider;
    
    /**
     * 初始化持久化层
     */
    protected BdkeBasicDaoImpl() {
        this.queryRunner = new QueryRunner();
        this.connProvider = ConnectionProvider.getInstance();
        /**
         * 从系统数据库中读取上次连接的业务数据库链接URL
         */
        try {
            String sql = "SELECT name as name, value as value FROM system WHERE name='active_db_url'";
            ResultSetHandler<CustomParams> rsh = new BeanHandler<>(CustomParams.class);
            CustomParams param = this.queryRunner.query(this.getSysConnection(), sql, rsh);
            if (null != param) {
                this.connProvider.setUrl(param.getValue());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
	
    /**
     * @return business db connection
     */
    protected Connection getConnection() {
    	return this.connProvider.getConnection();
    }

    /**
     * @return system db connection
     */
    protected Connection getSysConnection() {
        return this.connProvider.getSysConnection();
    }
}
