package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.FaultPO;
import com.shforegoer.sim.model.PO.MessagePO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * Injection Fault 持久化
 */
@Component
public class FaultDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 Fault 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertFaultEntities(List<FaultPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO message(id, name, type, hardware, start_time, status) " +
                "VALUES(?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][6];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(FaultPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getType();
            params[index][3] = entity.getHardware();
            params[index][4] = entity.getStartTime();
            params[index][5] = entity.getStatus();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert new Fault record
     * @param entity
     * @return
     * @throws SQLException
     */
    public Integer insertFault(FaultPO entity) throws SQLException {
        if (null == entity) {
            return null;
        }
        String sql = "INSERT INTO fault_config(name, type, hardware, start_time, status)"
                + " VALUES(?, ?, ?, ?, ?)";
        return this.queryRunner.insert(this.getConnection(), sql, new ScalarHandler<>(), entity.getName(),
                entity.getType(), entity.getHardware(), entity.getStartTime(), entity.getStatus());
    }

    /**
     * 更新 Fault 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateFaultEntity(FaultPO po) throws SQLException {
        String sql = "UPDATE fault_config SET name=?, type=?, hardware=?, start_time=?, status=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getName(), po.getType(), po.getHardware(),
                po.getStartTime(), po.getStatus(), po.getId());
    }

    /**
     * 获取所有 Fault 记录
     * @return
     * @throws SQLException
     */
    public List<FaultPO> findAllFaults() throws SQLException {
        String sql = "SELECT id, name, type, hardware, start_time as startTime, status " +
                "FROM fault_config";
        ResultSetHandler<List<FaultPO>> rsh = new BeanListHandler<>(FaultPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh);
    }

    /**
     * 获取指定设备的 Fault 记录
     * @param hardware
     * @return
     * @throws SQLException
     */
    public List<FaultPO> findFaultsByHardware(String hardware) throws SQLException {
        String sql = "SELECT id, name, type, hardware, start_time as startTime " +
                "FROM fault_config WHERE status='ON' AND hardware=?";
        ResultSetHandler<List<FaultPO>> rsh = new BeanListHandler<>(FaultPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardware);
    }

    /**
     * 删除指定 Fault 记录
     * @param faultId
     * @return
     * @throws SQLException
     */
    public int deleteFaultById(Integer faultId) throws SQLException {
        String sql = "DELETE FROM fault_config WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, faultId);
    }

    /**
     * @return maximum id of table Fault
     * @throws SQLException
     */
    public Integer getMaxFaultEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM fault_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }
}
