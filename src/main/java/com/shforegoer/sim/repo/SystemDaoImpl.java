package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.CustomParams;
import com.shforegoer.sim.model.TestProject;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * System related configuration
 */
@Component
public class SystemDaoImpl extends BdkeBasicDaoImpl {

    /**
     * Find current project url
     * @return
     */
    public String getCurrentProjectUrl() {
        return this.connProvider.getUrl();
    }

    /**
     * Switch current project url
     * @return
     */
    public void switchProjectUrl(String url) {
//        this.connProvider.vacuumDB();
        this.connProvider.setUrl(url);
    }

    /**
     * insert new Workspace record
     * @param entity
     * @return
     * @throws SQLException
     */
    public TestProject insertWorkspaces(TestProject entity) throws SQLException {
        if (null == entity) {
            return null;
        }
        String sql = "INSERT INTO workspace(name, url, remark)"
                + " VALUES(?, ?, ?)";
        ResultSetHandler<TestProject> rsh = new BeanHandler<>(TestProject.class);
        TestProject result = this.queryRunner.insert(this.getSysConnection(), sql, rsh, entity.getProjectName(), entity.getDbUrl(), null);
        return result;
    }

    /**
     * 查询所有记录
     * @return
     * @throws SQLException
     */
    public List<TestProject> selectAllWorkspace() throws SQLException {
        String sql = "SELECT name as projectName, url as dbUrl FROM workspace";
        ResultSetHandler<List<TestProject>> rsh = new BeanListHandler<>(TestProject.class);
        return this.queryRunner.query(this.getSysConnection(), sql, rsh);
    }

    /**
     * 根据 name 查询记录
     * @return
     * @throws SQLException
     */
    public TestProject selectWorkspaceByName(String name) throws SQLException {
        String sql = "SELECT name as projectName, url as dbUrl FROM workspace WHERE name=?";
        ResultSetHandler<TestProject> rsh = new BeanHandler<>(TestProject.class);
        return this.queryRunner.query(this.getSysConnection(), sql, rsh, name);
    }

    /**
     * 根据 name 查询记录
     * @return
     * @throws SQLException
     */
    public int removeWorkspaceByName(String name) throws SQLException {
        String sql = "DELETE FROM workspace WHERE name=?";
        return this.queryRunner.update(this.getSysConnection(), sql, name);
    }

    /**
     * 根据 name 查询记录
     * @return
     * @throws SQLException
     */
    public CustomParams selectSystemByName(String name) throws SQLException {
        String sql = "SELECT name as name, value as value FROM system WHERE name=?";
        ResultSetHandler<CustomParams> rsh = new BeanHandler<>(CustomParams.class);
        return this.queryRunner.query(this.getSysConnection(), sql, rsh, name);
    }

    /**
     * 根据 name 更新记录
     * @return
     * @throws SQLException
     */
    public int updateSystemByName(CustomParams param) throws SQLException {
        String sql = "UPDATE system SET value=? WHERE name=?";
        return this.queryRunner.update(this.getSysConnection(), sql, param.getValue(), param.getName());
    }

}
