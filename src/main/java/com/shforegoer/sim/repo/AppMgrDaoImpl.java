package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.ApplicationPO;
import com.shforegoer.sim.model.PO.HardwarePO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * Application 模型持久化
 */
@Component
public class AppMgrDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 Application 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertAppEntities(List<ApplicationPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO application(id, name, guid, hardware, hd_type, period, partition_id, memory_size, " +
                "cpu, core, ip_address, mac_address) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][12];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(ApplicationPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getGuid();
            params[index][3] = entity.getHardware();
            params[index][4] = entity.getHdType();
            params[index][5] = entity.getPeriod();
            params[index][6] = entity.getPartitionId();
            params[index][7] = entity.getMemorySize();
            params[index][8] = entity.getCpu();
            params[index][9] = entity.getCore();
            params[index][10] = entity.getIpAddress();
            params[index][11] = entity.getMacAddress();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 更新 Application 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateAppEntity(ApplicationPO po) throws SQLException {
        String sql = "UPDATE application SET name=?, hardware=?, hd_type=?, partition_id=?, cpu=?, core=?, ip_address=?, " +
                "mac_address=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getName(), po.getHardware(), po.getHdType(),
                po.getPartitionId(), po.getCpu(), po.getCore(), po.getIpAddress(), po.getMacAddress(), po.getId());
    }

    /**
     * 获取所有 Application 记录
     * @return
     * @throws SQLException
     */
    public List<ApplicationPO> findAllApplications() throws SQLException {
        String sql = "SELECT id, name, guid, hardware, hd_type as hdType, period, partition_id as partitionId, " +
                "memory_size as memorySize, cpu, core, ip_address as ipAddress, mac_address as macAddress " +
                "FROM application";
        ResultSetHandler<List<ApplicationPO>> rsh = new BeanListHandler<>(ApplicationPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh);
    }

    /**
     * 获取指定设备的所有 Application 记录
     * @return
     * @throws SQLException
     */
    public List<ApplicationPO> findAllAppsByHardware(String hardware) throws SQLException {
        String sql = "SELECT id, name, guid, hardware, hd_type as hdType, period, partition_id as partitionId, " +
                "memory_size as memorySize, cpu, core, ip_address as ipAddress, mac_address as macAddress " +
                "FROM application WHERE hardware = ?";
        ResultSetHandler<List<ApplicationPO>> rsh = new BeanListHandler<>(ApplicationPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardware);
    }

    /**
     * 获取指定名称的 Application 记录
     * @return
     * @throws SQLException
     */
    public List<ApplicationPO> findAppByName(String appName) throws SQLException {
        String sql = "SELECT id, name, guid, hardware, hd_type as hdType, period, partition_id as partitionId, " +
                "memory_size as memorySize, cpu, core, ip_address as ipAddress, mac_address as macAddress " +
                "FROM application WHERE name = ?";
        ResultSetHandler<List<ApplicationPO>> rsh = new BeanListHandler<>(ApplicationPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, appName);
    }

    /**
     * 删除指定 Application 记录
     * @param appId
     * @return
     * @throws SQLException
     */
    public int deleteApplicationById(Integer appId) throws SQLException {
        String sql = "DELETE FROM application WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, appId);
    }

    /**
     * 清空 Application 记录
     * @return
     * @throws SQLException
     */
    public int clearApplications() throws SQLException {
        String sql = "DELETE FROM application";
        return this.queryRunner.update(this.getConnection(), sql);
    }

    /**
     * @return maximum id of table application
     * @throws SQLException
     */
    public Integer getMaxAppEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM application";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }
}
