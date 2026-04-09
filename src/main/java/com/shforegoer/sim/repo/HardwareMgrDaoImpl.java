package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.HardwareConfigPO;
import com.shforegoer.sim.model.PO.HardwarePO;
import com.shforegoer.sim.model.PO.HardwarePortPO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Hardware 模型持久化
 */
@Component
public class HardwareMgrDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 Hardware 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertHardwareEntities(List<HardwarePO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO hardware_info(id, name, type, hw_type, ata, cpu_num, position, ip_address, acl_enable," +
                "acl_start_time, acl_end_time, learn_enable, vlan_mode, status) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][14];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(HardwarePO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getType();
            params[index][3] = entity.getHwType();
            params[index][4] = entity.getAta();
            params[index][5] = entity.getCpuNum();
            params[index][6] = entity.getPosition();
            params[index][7] = entity.getIpAddress();
            params[index][8] = entity.getAclEnable();
            params[index][9] = entity.getAclStartTime();
            params[index][10] = entity.getAclEndTime();
            params[index][11] = entity.getLearnEnable();
            params[index][12] = entity.getVlanMode();
            params[index][13] = entity.getStatus();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 新增 Hardware Port 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertHardwarePortEntities(List<HardwarePortPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO hardware_port(id, name, port_index, speed, medium, linked_hw_name, " +
                "linked_hw_port, link_type, mac, state, acl_group_list, pvid, trunk_mode, lfc, pfc, pfc_type, " +
                "lfc_thh, lfc_thl, pfc_thh0, pfc_thl0, pfc_thh1, pfc_thl1, pfc_thh2, pfc_thl2, pfc_thh3, pfc_thl3, " +
                "ecn, ecn_thh, ecn_thl, ptp_mode, ptp_period, ptp_accuracy, hardware_id) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][33];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(HardwarePortPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getPortIndex();
            params[index][3] = entity.getSpeed();
            params[index][4] = entity.getMedium();
            params[index][5] = entity.getLinkedHwName();
            params[index][6] = entity.getLinkedHwPort();
            params[index][7] = entity.getLinkType();
            params[index][8] = entity.getMac();
            params[index][9] = entity.getState();
            params[index][10] = entity.getAclGroupList();
            params[index][11] = entity.getPvid();
            params[index][12] = entity.getTrunkMode();
            params[index][13] = entity.getLfc();
            params[index][14] = entity.getPfc();
            params[index][15] = entity.getPfcType();
            params[index][16] = entity.getLfcThh();
            params[index][17] = entity.getLfcThl();
            params[index][18] = entity.getPfcThh0();
            params[index][19] = entity.getPfcThl0();
            params[index][20] = entity.getPfcThh1();
            params[index][21] = entity.getPfcThl1();
            params[index][22] = entity.getPfcThh2();
            params[index][23] = entity.getPfcThl2();
            params[index][24] = entity.getPfcThh3();
            params[index][25] = entity.getPfcThl3();
            params[index][26] = entity.getEcn();
            params[index][27] = entity.getEcnThh();
            params[index][28] = entity.getEcnThl();
            params[index][29] = entity.getPtpMode();
            params[index][30] = entity.getPeriod();
            params[index][31] = entity.getAccuracy();
            params[index][32] = entity.getHardwareId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取所有 Hardware 记录
     * @return
     * @throws SQLException
     */
    public List<HardwarePO> findAllHardwares(Integer status) throws SQLException {
        String sql = "SELECT id, name, type, hw_type as hwType, ata, cpu_num as cpuNum, position, " +
                "ip_address as ipAddress, acl_enable as aclEnable, acl_start_time as aclStartTime, " +
                "acl_end_time as aclEndTime, learn_enable as learnEnable, vlan_mode as vlanMode, status FROM hardware_info";
        ResultSetHandler<List<HardwarePO>> rsh = new BeanListHandler<>(HardwarePO.class);
        if (null != status) {
            sql = sql + " WHERE status = ?";
            return this.queryRunner.query(this.getConnection(), sql, rsh, status);
        }
        return this.queryRunner.query(this.getConnection(), sql, rsh);
    }

    /**
     * 根据 id 查询 Hardware 记录
     * 若hdType为空，则根据名称查询 Hardware 记录
     * @return
     * @throws SQLException
     */
    public HardwarePO selectHardwareById(Integer hdId) throws SQLException {
        String sql = "SELECT id, name, type, hw_type as hwType, ata, cpu_num as cpuNum, position, " +
                "ip_address as ipAddress, acl_enable as aclEnable, acl_start_time as aclStartTime, " +
                "acl_end_time as aclEndTime, learn_enable as learnEnable, vlan_mode as vlanMode, status " +
                "FROM hardware_info WHERE id = ? ";
        BeanHandler<HardwarePO> bh = new BeanHandler<>(HardwarePO.class);
        return this.queryRunner.query(this.getConnection(), sql, bh, hdId);
    }

    public int updateHardwareById(HardwarePO po) throws SQLException {
        String sql = "UPDATE hardware_info SET name=?, type=?, hw_type=?, ata=?, cpu_num=?, position=?, ip_address=?, " +
                "acl_enable=?, acl_start_time=?, acl_end_time=?, learn_enable=?, vlan_mode=?, status=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getName(), po.getType(), po.getHwType(),
                po.getAta(), po.getCpuNum(), po.getPosition(), po.getIpAddress(), po.getAclEnable(), po.getAclStartTime(),
                po.getAclEndTime(), po.getLearnEnable(), po.getVlanMode(), po.getStatus(), po.getId());
    }

    /**
     * 根据名称和类型查询 Hardware 记录
     * 若hdType为空，则根据名称查询 Hardware 记录
     * @return
     * @throws SQLException
     */
    public List<HardwarePO> findHardwareByNameAndType(String hdName, String hdType) throws SQLException {
        String sql = "SELECT id, name, type, hw_type as hwType, ata, cpu_num as cpuNum, position, " +
                "ip_address as ipAddress, acl_enable as aclEnable, acl_start_time as aclStartTime, " +
                "acl_end_time as aclEndTime, learn_enable as learnEnable, vlan_mode as vlanMode, status " +
                "FROM hardware_info WHERE name = ? ";
        ResultSetHandler<List<HardwarePO>> rsh = new BeanListHandler<>(HardwarePO.class);
        if (StringUtils.isNotEmpty(hdType)) {
            sql = sql + " AND type = ?";
            return this.queryRunner.query(this.getConnection(), sql, rsh, hdName, hdType);
        }
        return this.queryRunner.query(this.getConnection(), sql, rsh, hdName);
    }

    /**
     * 获取指定设备的所有 Port 记录
     * @return
     * @throws SQLException
     */
    public List<HardwarePortPO> findAllPortsByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, name, port_index as portIndex, speed, medium, linked_hw_name as linkedHwName, " +
                "linked_hw_port as linkedHwPort, link_type as linkType, mac, state, acl_group_list as aclGroupList, " +
                "pvid, trunk_mode as trunkMode, lfc, pfc, pfc_type as pfcType, lfc_thh as lfcThh, lfc_thl as lfcThl, " +
                "pfc_thh0 as pfcThh0, pfc_thl0 as pfcThl0, pfc_thh1 as pfcThh1, pfc_thl1 as pfcThl1, " +
                "pfc_thh2 as pfcThh2, pfc_thl2 as pfcThl2, pfc_thh3 as pfcThh3, pfc_thl3 as pfcThl3, " +
                "ecn, ecn_thh as ecnThh, ecn_thl as ecnThl, ptp_mode as ptpMode, ptp_period as period, " +
                "ptp_accuracy as accuracy, hardware_id as hardwareId " +
                "FROM hardware_port WHERE hardware_id = ? ORDER BY port_index";
        ResultSetHandler<List<HardwarePortPO>> rsh = new BeanListHandler<>(HardwarePortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    public List<HardwarePortPO> findPortsByHwIdAndPort(Integer hardwareId, String portName) throws SQLException {
        String sql = "SELECT id, name, port_index as portIndex, speed, medium, linked_hw_name as linkedHwName, " +
                "linked_hw_port as linkedHwPort, link_type as linkType, mac, state, acl_group_list as aclGroupList, " +
                "pvid, trunk_mode as trunkMode, lfc, pfc, pfc_type as pfcType, lfc_thh as lfcThh, lfc_thl as lfcThl, " +
                "pfc_thh0 as pfcThh0, pfc_thl0 as pfcThl0, pfc_thh1 as pfcThh1, pfc_thl1 as pfcThl1, " +
                "pfc_thh2 as pfcThh2, pfc_thl2 as pfcThl2, pfc_thh3 as pfcThh3, pfc_thl3 as pfcThl3, " +
                "ecn, ecn_thh as ecnThh, ecn_thl as ecnThl, ptp_mode as ptpMode, ptp_period as period, " +
                "ptp_accuracy as accuracy, hardware_id as hardwareId " +
                "FROM hardware_port WHERE hardware_id = ? AND name = ?";
        ResultSetHandler<List<HardwarePortPO>> rsh = new BeanListHandler<>(HardwarePortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId, portName);
    }

    public List<HardwarePortPO> findPortsByHwName(String hardwareName) throws SQLException {
        String sql = "SELECT A.id, A.name, port_index as portIndex, speed, medium, linked_hw_name as linkedHwName, " +
                "linked_hw_port as linkedHwPort, link_type as linkType, mac, state, acl_group_list as aclGroupList, " +
                "pvid, trunk_mode as trunkMode, lfc, pfc, pfc_type as pfcType, lfc_thh as lfcThh, lfc_thl as lfcThl, " +
                "pfc_thh0 as pfcThh0, pfc_thl0 as pfcThl0, pfc_thh1 as pfcThh1, pfc_thl1 as pfcThl1, " +
                "pfc_thh2 as pfcThh2, pfc_thl2 as pfcThl2, pfc_thh3 as pfcThh3, pfc_thl3 as pfcThl3, " +
                "ecn, ecn_thh as ecnThh, ecn_thl as ecnThl, ptp_mode as ptpMode, ptp_period as period, " +
                "ptp_accuracy as accuracy, hardware_id as hardwareId " +
                "FROM hardware_port as A join hardware_info as B ON A.hardware_id=B.id WHERE B.name = ?";
        ResultSetHandler<List<HardwarePortPO>> rsh = new BeanListHandler<>(HardwarePortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareName);
    }

    public List<HardwarePortPO> findPortById(Integer portId) throws SQLException {
        String sql = "SELECT id, name, port_index as portIndex, speed, medium, linked_hw_name as linkedHwName, " +
                "linked_hw_port as linkedHwPort, link_type as linkType, mac, state, acl_group_list as aclGroupList, " +
                "pvid, trunk_mode as trunkMode, lfc, pfc, pfc_type as pfcType, lfc_thh as lfcThh, lfc_thl as lfcThl, " +
                "pfc_thh0 as pfcThh0, pfc_thl0 as pfcThl0, pfc_thh1 as pfcThh1, pfc_thl1 as pfcThl1, " +
                "pfc_thh2 as pfcThh2, pfc_thl2 as pfcThl2, pfc_thh3 as pfcThh3, pfc_thl3 as pfcThl3, " +
                "ecn, ecn_thh as ecnThh, ecn_thl as ecnThl, ptp_mode as ptpMode, ptp_period as period, " +
                "ptp_accuracy as accuracy, hardware_id as hardwareId " +
                "FROM hardware_port WHERE id = ?";
        ResultSetHandler<List<HardwarePortPO>> rsh = new BeanListHandler<>(HardwarePortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, portId);
    }

    public int updateHwPort(HardwarePortPO po) throws SQLException {
        String sql = "UPDATE hardware_port SET name=?, speed=?, medium=?, linked_hw_name=?, linked_hw_port=?, link_type=?, " +
                "mac=?, state=?, acl_group_list=?, pvid=?, trunk_mode=?, lfc=?, pfc=?, pfc_type=?, lfc_thh=?, lfc_thl=?, " +
                "pfc_thh0=?, pfc_thl0=?, pfc_thh1=?, pfc_thl1=?, pfc_thh2=?, pfc_thl2=?, pfc_thh3=?, pfc_thl3=?, " +
                "ecn=?, ecn_thh=?, ecn_thl=?, ptp_mode=?, ptp_period=?, ptp_accuracy=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getName(), po.getSpeed(), po.getMedium(),
                po.getLinkedHwName(), po.getLinkedHwPort(), po.getLinkType(), po.getMac(), po.getState(), po.getAclGroupList(),
                po.getPvid(), po.getTrunkMode(), po.getLfc(), po.getPfc(), po.getPfcType(), po.getLfcThh(), po.getLfcThl(), po.getPfcThh0(),
                po.getPfcThl0(), po.getPfcThh1(), po.getPfcThl1(), po.getPfcThh2(), po.getPfcThl2(), po.getPfcThh3(), po.getPfcThl3(),
                po.getEcn(), po.getEcnThh(), po.getEcnThl(), po.getPtpMode(), po.getPeriod(), po.getAccuracy(), po.getId());
    }

    public int updateHwPortVlanByHwAndPort(Integer hwId, Integer portIndex, String vlanId) throws SQLException {
        String sql = "UPDATE hardware_port SET pvid=? WHERE hardware_id=? AND port_index=?";
        return this.queryRunner.update(this.getConnection(), sql, vlanId, hwId, portIndex);
    }

    /**
     * 删除指定 Port 记录
     * @param portId
     * @return
     * @throws SQLException
     */
    public int deleteHwPortById(Integer portId) throws SQLException {
        String sql = "DELETE FROM hardware_port WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, portId);
    }

    /**
     * 清空 hardware_info 记录
     * @return
     * @throws SQLException
     */
    public int clearHardwareInfo() throws SQLException {
        String sql = "DELETE FROM hardware_info";
        return this.queryRunner.update(this.getConnection(), sql);
    }

    /**
     * @return maximum id of table hardware_info
     * @throws SQLException
     */
    public Integer getMaxHardwareEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM hardware_info";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table hardware_port
     * @throws SQLException
     */
    public Integer getMaxHwPortEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM hardware_port";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * 新增硬件配置参数
     * @param hdId
     * @param hdName
     * @param paramMap
     * @return
     * @throws SQLException
     */
    public int[] insertHardwareParams(Integer id, Integer hdId, String hdName, Map<String, String> paramMap) throws SQLException {
        if (MapUtils.isEmpty(paramMap)) {
            return null;
        }

        String sql = "INSERT INTO hardware_config(id, hardware_id, hardware_name, param, value, status, remark) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[paramMap.size()][7];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(Map.Entry<String, String> entity : paramMap.entrySet()) {
            params[index][0] = id++;
            params[index][1] = hdId;
            params[index][2] = hdName;
            params[index][3] = entity.getKey();
            params[index][4] = entity.getValue();
            params[index][5] = 1;
            params[index][6] = "";
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 获取指定设备的所有 Config 记录
     * @return
     * @throws SQLException
     */
    public List<HardwareConfigPO> selectConfigsByHardware(Integer hardwareId) throws SQLException {
        String sql = "SELECT id, hardware_id as hardwareId, hardware_name as hardwareName, param, value, status, remark " +
                "FROM hardware_config WHERE hardware_id = ? ";
        ResultSetHandler<List<HardwareConfigPO>> rsh = new BeanListHandler<>(HardwareConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, hardwareId);
    }

    /**
     * 删除指定设备 Config 记录
     * @param hardwareId
     * @return
     * @throws SQLException
     */
    public int deleteConfigByHardware(Integer hardwareId) throws SQLException {
        String sql = "DELETE FROM hardware_config WHERE hardware_id = ?";
        return this.queryRunner.update(this.getConnection(), sql, hardwareId);
    }

    /**
     * @return maximum id of table hardware_config
     * @throws SQLException
     */
    public Integer getMaxHwConfigEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM hardware_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

}
