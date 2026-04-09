package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.TableArpPO;
import com.shforegoer.sim.model.PO.TableMacPO;
import com.shforegoer.sim.model.PO.TableRoutePO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * Hardware Table 设备的（ARP、MAC、ROUTE）转发表持久化
 */
@Component
public class HwTableDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 MAC 表记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertMacTableEntities(List<TableMacPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_mac_table(id, hw_name, phy_addr, port, vlan_id, exe_id) " +
                "VALUES(?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][6];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(TableMacPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getHwName();
            params[index][2] = entity.getPhyAddr();
            params[index][3] = entity.getPort();
            params[index][4] = entity.getVlanId();
            params[index][5] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定仿真的所有 MacTable 记录
     * @return
     * @throws SQLException
     */
    public List<TableMacPO> findAllMacTableByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, hw_name as hwName, phy_addr as phyAddr, port, vlan_id as vlanId, exe_id as exeId " +
                "FROM sim_mac_table WHERE exe_id = ?";
        ResultSetHandler<List<TableMacPO>> rsh = new BeanListHandler<>(TableMacPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 获取指定仿真和设备的 MacTable 记录
     * @param hardware
     * @return
     * @throws SQLException
     */
    public List<TableMacPO> findMacTableByExeIdHardware(Integer exeId, String hardware) throws SQLException {
        String sql = "SELECT id, hw_name as hwName, phy_addr as phyAddr, port, vlan_id as vlanId, exe_id as exeId " +
                "FROM sim_mac_table WHERE exe_id = ? AND hw_name = ?";
        ResultSetHandler<List<TableMacPO>> rsh = new BeanListHandler<>(TableMacPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, hardware);
    }

    /**
     * 新增 Route 表记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertRouteTableEntities(List<TableRoutePO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_route_table(id, hw_name, dest_ip, mask, next_hop, metric, protocol, exe_id) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][8];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(TableRoutePO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getHwName();
            params[index][2] = entity.getDestIP();
            params[index][3] = entity.getMask();
            params[index][4] = entity.getNextHop();
            params[index][5] = entity.getMetric();
            params[index][6] = entity.getProtocol();
            params[index][7] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定仿真的所有 RouteTable 记录
     * @return
     * @throws SQLException
     */
    public List<TableRoutePO> findAllRouteTableByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, hw_name as hwName, dest_ip as destIP, mask, next_hop as nextHop, metric, protocol, exe_id as exeId " +
                "FROM sim_route_table WHERE exe_id = ?";
        ResultSetHandler<List<TableRoutePO>> rsh = new BeanListHandler<>(TableRoutePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 新增 ARP 表记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertArpTableEntities(List<TableArpPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_arp_table(id, hw_name, ip, phy_addr, age, exe_id) " +
                "VALUES(?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][6];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(TableArpPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getHwName();
            params[index][2] = entity.getIp();
            params[index][3] = entity.getPhyAddr();
            params[index][4] = entity.getAge();
            params[index][5] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定仿真的所有 ARP 记录
     * @return
     * @throws SQLException
     */
    public List<TableArpPO> findAllArpTableByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, hw_name as hwName, ip, phy_addr as phyAddr, age, exe_id as exeId " +
                "FROM sim_arp_table WHERE exe_id = ?";
        ResultSetHandler<List<TableArpPO>> rsh = new BeanListHandler<>(TableArpPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * @return maximum id of table sim_mac_table
     * @throws SQLException
     */
    public Integer getMaxMacTableEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_mac_table";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_route_table
     * @throws SQLException
     */
    public Integer getMaxRouteTableEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_route_table";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_arp_table
     * @throws SQLException
     */
    public Integer getMaxArpTableEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_arp_table";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }
}
