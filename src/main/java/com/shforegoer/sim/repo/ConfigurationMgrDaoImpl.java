package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * 设备配置模型持久化
 */
@Component
public class ConfigurationMgrDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 ACL config 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertAclConfigEntities(List<AclConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO acl_config(id, acl_type, group_id, rule_id, hardware_id, action, protocol_type, src_any, dst_any, " +
                "src_ip_addr, dst_ip_addr, src_ip_wildcard, dst_ip_wildcard, src_port, dst_port, " +
                "src_mac_address, dst_mac_address, src_mac_mask, dst_mac_mask, vlan_id) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][20];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(AclConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getAclType();
            params[index][2] = entity.getGroupId();
            params[index][3] = entity.getRuleId();
            params[index][4] = entity.getHardwareId();
            params[index][5] = entity.getAction();
            params[index][6] = entity.getProtocolType();
            params[index][7] = entity.getSrcAny();
            params[index][8] = entity.getDstAny();
            params[index][9] = entity.getSrcIpAddr();
            params[index][10] = entity.getDstIpAddr();
            params[index][11] = entity.getSrcIpWildcard();
            params[index][12] = entity.getDstIpWildcard();
            params[index][13] = entity.getSrcPort();
            params[index][14] = entity.getDstPort();
            params[index][15] = entity.getSrcMacAddress();
            params[index][16] = entity.getDstMacAddress();
            params[index][17] = entity.getSrcMacMask();
            params[index][18] = entity.getDstMacMask();
            params[index][19] = entity.getVlanId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 更新 ACL config 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateAclConfigEntity(AclConfigPO po) throws SQLException {
        String sql = "UPDATE acl_config SET group_id=?, action=?, protocol_type=?, src_any=?, dst_any=?," +
                "src_ip_addr=?, dst_ip_addr=?, src_ip_wildcard=?, dst_ip_wildcard=?, src_port=?, dst_port=?, " +
                "src_mac_address=?, dst_mac_address=?, src_mac_mask=?, dst_mac_mask=?, vlan_id=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getGroupId(), po.getAction(), po.getProtocolType(),
                po.getSrcAny(), po.getDstAny(), po.getSrcIpAddr(), po.getDstIpAddr(), po.getSrcIpWildcard(),
                po.getDstIpWildcard(), po.getSrcPort(), po.getDstPort(), po.getSrcMacAddress(), po.getDstMacAddress(),
                po.getSrcMacMask(), po.getDstMacMask(), po.getVlanId(), po.getId());
    }

    /**
     * 删除指定 ACL config 记录
     * @param configId
     * @return
     * @throws SQLException
     */
    public int deleteAclConfigById(Integer configId) throws SQLException {
        String sql = "DELETE FROM acl_config WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, configId);
    }

    /**
     * 获取指定设备的所有 ACL 配置记录
     * @return
     * @throws SQLException
     */
    public List<AclConfigPO> selectAclConfigByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, acl_type as aclType, group_id as groupId, rule_id as ruleId, hardware_id as hardwareId, action, " +
                "protocol_type as protocolType, src_any as srcAny, dst_any as dstAny, src_ip_addr as srcIpAddr, " +
                "dst_ip_addr as dstIpAddr, src_ip_wildcard as srcIpWildcard, dst_ip_wildcard as dstIpWildcard, " +
                "src_port as srcPort, dst_port as dstPort, src_mac_address as srcMacAddress, " +
                "dst_mac_address as dstMacAddress, src_mac_mask as srcMacMask, dst_mac_mask as dstMacMask, vlan_id as vlanId " +
                "FROM acl_config WHERE hardware_id = ? ";
        ResultSetHandler<List<AclConfigPO>> rsh = new BeanListHandler<>(AclConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * @return maximum id of table acl_config
     * @throws SQLException
     */
    public Integer getMaxAclConfigEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM acl_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * 新增 Mirror config 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertMirrorConfigEntities(List<MirrorConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO mirror_config(id, hardware_id, group_id, group_type, monitor_id, monitor_port, " +
                "source_id, source_port_id, source_port_direction, source_port_vlanid) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][10];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(MirrorConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getHardwareId();
            params[index][2] = entity.getGroupId();
            params[index][3] = entity.getGroupType();
            params[index][4] = entity.getMonitorId();
            params[index][5] = entity.getMonitorPort();
            params[index][6] = entity.getSourceId();
            params[index][7] = entity.getSourcePortId();
            params[index][8] = entity.getSourcePortDirection();
            params[index][9] = entity.getSourcePortVlanId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定设备的所有 Mirror 配置记录
     * @return
     * @throws SQLException
     */
    public List<MirrorConfigPO> selectMirrorConfigByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, hardware_id as hardwareId, group_id as groupId, group_type as groupType, " +
                "monitor_id as monitorId, monitor_port as monitorPort, source_id as sourceId, source_port_id as sourcePortId, " +
                "source_port_direction as sourcePortDirection, source_port_vlanid as sourcePortVlanId " +
                "FROM mirror_config WHERE hardware_id = ? ";
        ResultSetHandler<List<MirrorConfigPO>> rsh = new BeanListHandler<>(MirrorConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * @return maximum id of table mirror_config
     * @throws SQLException
     */
    public Integer getMaxMirrorConfigEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM mirror_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * 新增 VLAN config 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertVlanConfigEntities(List<VlanConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO vlan_config(id, vlan_id, vlan_name, state, mtu, hardware_id) " +
                "VALUES(?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][6];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(VlanConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getVlanId();
            params[index][2] = entity.getVlanName();
            params[index][3] = entity.getState();
            params[index][4] = entity.getMtu();
            params[index][5] = entity.getHardwareId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定设备的所有 VLAN 配置记录
     * @return
     * @throws SQLException
     */
    public List<VlanConfigPO> selectVlanConfigByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, vlan_id as vlanId, vlan_name as vlanName, state, mtu, hardware_id as hardwareId " +
                "FROM vlan_config WHERE hardware_id = ? ";
        ResultSetHandler<List<VlanConfigPO>> rsh = new BeanListHandler<>(VlanConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * 更新 VLAN 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateVlanConfigEntity(VlanConfigPO po) throws SQLException {
        String sql = "UPDATE vlan_config SET vlan_id=?, vlan_name=?, state=?, mtu=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getVlanId(), po.getVlanName(), po.getState(),
                po.getMtu(), po.getId());
    }

    /**
     * 删除指定 VLAN 记录
     * @param configId
     * @return
     * @throws SQLException
     */
    public int deleteVlanConfigById(Integer configId) throws SQLException {
        String sql = "DELETE FROM vlan_config WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, configId);
    }

    /**
     * @return maximum id of table vlan_config
     * @throws SQLException
     */
    public Integer getMaxVlanConfigEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM vlan_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * 新增 VLAN MAC GROUP config 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertVlanMacGroupEntities(List<VlanMacGroupConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO vlan_mac_group(id, group_id, mac, prefix_mask, hardware_id) " +
                "VALUES(?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][5];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(VlanMacGroupConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getGroupId();
            params[index][2] = entity.getMac();
            params[index][3] = entity.getPrefixMask();
            params[index][4] = entity.getHardwareId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 更新 VLAN MAC GROUP config 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateVlanMacGroupEntity(VlanMacGroupConfigPO po) throws SQLException {
        String sql = "UPDATE vlan_mac_group SET group_id=?, mac=?, prefix_mask=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getGroupId(), po.getMac(), po.getPrefixMask(),
                po.getId());
    }

    /**
     * 删除指定 VLAN MAC GROUP config 记录
     * @param configId
     * @return
     * @throws SQLException
     */
    public int deleteVlanMacGroupById(Integer configId) throws SQLException {
        String sql = "DELETE FROM vlan_mac_group WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, configId);
    }

    /**
     * 获取指定设备的所有 VLAN MAC GROUP 配置记录
     * @return
     * @throws SQLException
     */
    public List<VlanMacGroupConfigPO> selectVlanMacGroupByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, group_id as groupId, mac, prefix_mask as prefixMask, hardware_id as hardwareId " +
                "FROM vlan_mac_group WHERE hardware_id = ? ";
        ResultSetHandler<List<VlanMacGroupConfigPO>> rsh = new BeanListHandler<>(VlanMacGroupConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * @return maximum id of table vlan_mac_group
     * @throws SQLException
     */
    public Integer getMaxVlanMacGroupEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM vlan_mac_group";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * 获取指定设备的所有 MAC Group VLAN 映射记录
     * @return
     * @throws SQLException
     */
    public List<VlanGroupMapConfigPO> selectMacGroupVlanMapByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, group_id as groupId, vlan_id as vlanId, hardware_id as hardwareId " +
                "FROM vlan_group_map WHERE hardware_id = ? ";
        ResultSetHandler<List<VlanGroupMapConfigPO>> rsh = new BeanListHandler<>(VlanGroupMapConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * 新增 MAC Group VLAN 映射记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertMacGroupVlanMapEntities(List<VlanGroupMapConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO vlan_group_map(id, group_id, vlan_id, hardware_id) " +
                "VALUES(?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][4];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(VlanGroupMapConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getGroupId();
            params[index][2] = entity.getVlanId();
            params[index][3] = entity.getHardwareId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 更新 MAC Group VLAN 映射记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateMacGroupVlanMapEntity(VlanGroupMapConfigPO po) throws SQLException {
        String sql = "UPDATE vlan_group_map SET group_id=?, vlan_id=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getGroupId(), po.getVlanId(), po.getId());
    }

    /**
     * 删除指定 MAC Group VLAN 映射记录
     * @param configId
     * @return
     * @throws SQLException
     */
    public int deleteMacGroupVlanMapById(Integer configId) throws SQLException {
        String sql = "DELETE FROM vlan_group_map WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, configId);
    }

    /**
     * @return maximum id of table vlan_group_map
     * @throws SQLException
     */
    public Integer getMaxVlanGroupMapEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM vlan_group_map";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }


}
