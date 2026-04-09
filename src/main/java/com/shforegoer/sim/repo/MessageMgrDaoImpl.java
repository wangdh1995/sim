package com.shforegoer.sim.repo;

import com.shforegoer.sim.model.PO.MessagePO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * Message 模型持久化
 */
@Component
public class MessageMgrDaoImpl extends BdkeBasicDaoImpl {

    /**
     * 新增 Message 对象记录
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertMsgEntities(List<MessagePO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO message(id, name, guid, msg_size, msg_type, qp_type, qpn, priority, period, " +
                "trans_interval_min, port_name, port_id, send_type, app_id, dest_ip, dest_mac, receive_mode, dest_app, " +
                "dest_esname, dest_port, dest_cpu, dest_core, dest_partition, dest_qpn) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][24];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(MessagePO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getGuid();
            params[index][3] = entity.getMsgSize();
            params[index][4] = entity.getMsgType();
            params[index][5] = entity.getQpType();
            params[index][6] = entity.getQpn();
            params[index][7] = entity.getPriority();
            params[index][8] = entity.getPeriod();
            params[index][9] = entity.getTransIntervalMin();
            params[index][10] = entity.getPortName();
            params[index][11] = entity.getPortId();
            params[index][12] = entity.getSendType();
            params[index][13] = entity.getAppId();
            params[index][14] = entity.getDestIp();
            params[index][15] = entity.getDestMac();
            params[index][16] = entity.getReceiveMode();
            params[index][17] = entity.getDestApp();
            params[index][18] = entity.getDestESName();
            params[index][19] = entity.getDestPort();
            params[index][20] = entity.getDestCpu();
            params[index][21] = entity.getDestCore();
            params[index][22] = entity.getDestPartition();
            params[index][23] = entity.getDestQpn();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 更新 Message 记录
     * @param po
     * @return
     * @throws SQLException
     */
    public int updateMsgEntity(MessagePO po) throws SQLException {
        String sql = "UPDATE message SET name=?, msg_size=?, msg_type=?, qp_type=?, qpn=?, priority=?, period=?, " +
                "trans_interval_min=?, port_name=?, port_id=?, send_type=?, dest_ip=?, dest_mac=?, receive_mode=?, dest_app=?, " +
                "dest_esname=?, dest_port=?, dest_cpu=?, dest_core=?, dest_partition=?, dest_qpn=? WHERE id=?";
        return this.queryRunner.update(this.getConnection(), sql, po.getName(), po.getMsgSize(), po.getMsgType(),
                po.getQpType(), po.getQpn(), po.getPriority(), po.getPeriod(), po.getTransIntervalMin(), po.getPortName(),
                po.getPortId(), po.getSendType(), po.getDestIp(), po.getDestMac(), po.getReceiveMode(), po.getDestApp(), po.getDestESName(),
                po.getDestPort(), po.getDestCpu(), po.getDestCore(), po.getDestPartition(), po.getDestQpn(), po.getId());
    }

    /**
     * 获取指定应用的所有 Message 记录
     * @return
     * @throws SQLException
     */
    public List<MessagePO> findMessagesByAppId(Integer appId) throws SQLException {
        String sql = "SELECT id, name, guid, msg_size as msgSize, msg_type as msgType, qp_type as qpType, qpn, priority, " +
                "period, trans_interval_min as transIntervalMin, port_name as portName, port_id as portId, " +
                "send_type as sendType, app_id as appId, dest_ip as destIp, dest_mac as destMac, receive_mode as receiveMode, " +
                "dest_app as destApp, dest_esname as destESName, dest_port as destPort, dest_cpu as destCpu, " +
                "dest_core as destCore, dest_partition as destPartition, dest_qpn as destQpn " +
                "FROM message WHERE app_id = ?";
        ResultSetHandler<List<MessagePO>> rsh = new BeanListHandler<>(MessagePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, appId);
    }

    /**
     * 获取指定名称的 Message 记录
     * @return
     * @throws SQLException
     */
    public List<MessagePO> findMessagesByName(String msgName) throws SQLException {
        String sql = "SELECT id, name, guid, msg_size as msgSize, msg_type as msgType, qp_type as qpType, qpn, priority, " +
                "period, trans_interval_min as transIntervalMin, port_name as portName, port_id as portId, " +
                "send_type as sendType, app_id as appId, dest_ip as destIp, dest_mac as destMac, receive_mode as receiveMode, " +
                "dest_app as destApp, dest_esname as destESName, dest_port as destPort, dest_cpu as destCpu, " +
                "dest_core as destCore, dest_partition as destPartition, dest_qpn as destQpn " +
                "FROM message WHERE name = ?";
        ResultSetHandler<List<MessagePO>> rsh = new BeanListHandler<>(MessagePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, msgName);
    }

    /**
     * 获取发送至指定目标应用的 Message 记录
     * @return
     * @throws SQLException
     */
    public List<MessagePO> findMessagesByDestApp(String dstApp) throws SQLException {
        String sql = "SELECT id, name, guid, msg_size as msgSize, msg_type as msgType, qp_type as qpType, qpn, priority, " +
                "period, trans_interval_min as transIntervalMin, port_name as portName, port_id as portId, " +
                "send_type as sendType, app_id as appId, dest_ip as destIp, dest_mac as destMac, receive_mode as receiveMode, " +
                "dest_app as destApp, dest_esname as destESName, dest_port as destPort, dest_cpu as destCpu, " +
                "dest_core as destCore, dest_partition as destPartition, dest_qpn as destQpn " +
                "FROM message WHERE dest_app = ?";
        ResultSetHandler<List<MessagePO>> rsh = new BeanListHandler<>(MessagePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, dstApp);
    }

    /**
     * 获取广播 Message 记录
     * @return
     * @throws SQLException
     */
    public List<MessagePO> findBroadcastMessages() throws SQLException {
        String sql = "SELECT id, name FROM message WHERE send_type = 'Broadcast'";
        ResultSetHandler<List<MessagePO>> rsh = new BeanListHandler<>(MessagePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh);
    }

    /**
     * 删除指定 Message 记录
     * @param msgId
     * @return
     * @throws SQLException
     */
    public int deleteMessageById(Integer msgId) throws SQLException {
        String sql = "DELETE FROM message WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, msgId);
    }

    /**
     * 删除指定应用的所有 Message 记录
     * @param appId
     * @return
     * @throws SQLException
     */
    public int deleteMessagesByAppId(Integer appId) throws SQLException {
        String sql = "DELETE FROM message WHERE app_id = ?";
        return this.queryRunner.update(this.getConnection(), sql, appId);
    }

    /**
     * @return maximum id of table message
     * @throws SQLException
     */
    public Integer getMaxMsgEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM message";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }
}
