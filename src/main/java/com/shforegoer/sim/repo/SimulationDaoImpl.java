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
 * Simulation 仿真运行相关数据持久化
 */
@Component
public class SimulationDaoImpl extends BdkeBasicDaoImpl {
    /**
     * insert new execution record
     * @param entity
     * @return
     * @throws SQLException
     */
    public Integer insertExecution(ExecutionPO entity) throws SQLException {
        if (null == entity) {
            return null;
        }
        String sql = "INSERT INTO sim_execution(name, start_time, duration, end_time, notes)"
                + " VALUES(?, ?, ?, ?, ?)";
        return this.queryRunner.insert(this.getConnection(), sql, new ScalarHandler<>(), entity.getName(),
                entity.getStartTime(), entity.getDuration(), entity.getEndTime(), entity.getNotes());
    }

    /**
     * 查询所有执行记录
     * @return
     * @throws SQLException
     */
    public List<ExecutionPO> selectAllExecutions() throws SQLException {
        String sql = "SELECT id, name, start_time as startTime, duration, end_time as endTime, notes FROM sim_execution";
        ResultSetHandler<List<ExecutionPO>> rsh = new BeanListHandler<>(ExecutionPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh);
    }

    /**
     * 查询指定执行记录
     * @return
     * @throws SQLException
     */
    public List<ExecutionPO> selectExecutionById(Integer id) throws SQLException {
        String sql = "SELECT id, name, start_time as startTime, duration, end_time as endTime, notes " +
                "FROM sim_execution WHERE id = ?";
        ResultSetHandler<List<ExecutionPO>> rsh = new BeanListHandler<>(ExecutionPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, id);
    }

    /**
     * 更新执行记录
     * @param entity
     * @return
     * @throws SQLException
     */
    public Integer updateExecution(ExecutionPO entity) throws SQLException {
        if (null == entity) {
            return -1;
        }
        String sql = "UPDATE sim_execution SET end_time = ?, notes = ? WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, entity.getEndTime(), entity.getNotes(), entity.getId());
    }

    /**
     * 删除指定执行记录
     * @param exeId
     * @return
     * @throws SQLException
     */
    public int deleteExecutionById(Integer exeId) throws SQLException {
        String sql = "DELETE FROM sim_execution WHERE id = ?";
        return this.queryRunner.update(this.getConnection(), sql, exeId);
    }

    /**
     * @return maximum id of table sim_execution
     * @throws SQLException
     */
    public Integer getMaxExecutionEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_execution";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * insert new node record
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertNodeEntities(List<SimNodePO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_node(id, name, type, exe_id) " +
                "VALUES(?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][4];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(SimNodePO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getName();
            params[index][2] = entity.getType();
            params[index][3] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert new link record
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertLinkEntities(List<SimLinkPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_link(id, from_node, from_port, to_node, to_port, speed, exe_id) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][7];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(SimLinkPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getFromNode();
            params[index][2] = entity.getFromPort();
            params[index][3] = entity.getToNode();
            params[index][4] = entity.getToPort();
            params[index][5] = entity.getSpeed();
            params[index][6] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert simulation new message record
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertMessageEntities(List<SimMessagePO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_message(id, exe_id, hardware, cpu, core, partition, ip, port, " +
                "application, message, msgsize, msgtype, period, priority, direction, destapp) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][16];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(SimMessagePO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getExeId();
            params[index][2] = entity.getHardware();
            params[index][3] = entity.getCpu();
            params[index][4] = entity.getCore();
            params[index][5] = entity.getPartition();
            params[index][6] = entity.getIp();
            params[index][7] = entity.getPort();
            params[index][8] = entity.getApplication();
            params[index][9] = entity.getMessage();
            params[index][10] = entity.getMsgsize();
            params[index][11] = entity.getMsgtype();
            params[index][12] = entity.getPeriod();
            params[index][13] = entity.getPriority();
            params[index][14] = entity.getDirection();
            params[index][15] = entity.getDestapp();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert new simulation config record
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertConfigEntities(List<SimConfigPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_config(id, exe_id, type, hardware, port, lfc, pfc, pfctype, lfcthh, " +
                "lfcthl, pfcthh0, pfcthl0, pfcthh1, pfcthl1, pfcthh2, pfcthl2, pfcthh3, pfcthl3, port_bond, priority) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][20];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(SimConfigPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getExeId();
            params[index][2] = entity.getType();
            params[index][3] = entity.getHardware();
            params[index][4] = entity.getPort();
            params[index][5] = entity.getLfc();
            params[index][6] = entity.getPfc();
            params[index][7] = entity.getPfctype();
            params[index][8] = entity.getLfcthh();
            params[index][9] = entity.getLfcthl();
            params[index][10] = entity.getPfcthh0();
            params[index][11] = entity.getPfcthl0();
            params[index][12] = entity.getPfcthh1();
            params[index][13] = entity.getPfcthl1();
            params[index][14] = entity.getPfcthh2();
            params[index][15] = entity.getPfcthl2();
            params[index][16] = entity.getPfcthh3();
            params[index][17] = entity.getPfcthl3();
            params[index][18] = entity.getPortbond();
            params[index][19] = entity.getPriority();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert new simulation result log record
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertResultLogEntities(List<SimResultPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_result_log(id, time, log_type, type, name, node, port, direction, protocol, " +
                "message, msg_size, sequence, is_segment, seg_seq, msg_type, priority, src_ip, src_port, dst_ip, dst_port, " +
                "real_src_ip, real_src_port, real_dst_ip, real_dst_port, exe_id) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][25];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(SimResultPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getTime();
            params[index][2] = entity.getLogType();
            params[index][3] = entity.getType();
            params[index][4] = entity.getName();
            params[index][5] = entity.getNode();
            params[index][6] = entity.getPort();
            params[index][7] = entity.getDirection();
            params[index][8] = entity.getProtocol();
            params[index][9] = entity.getMessage();
            params[index][10] = entity.getMsgSize();
            params[index][11] = entity.getSequence();
            params[index][12] = entity.getIsSegment();
            params[index][13] = entity.getSegSeq();
            params[index][14] = entity.getMsgType();
            params[index][15] = entity.getPriority();
            params[index][16] = entity.getSrcIp();
            params[index][17] = entity.getSrcPort();
            params[index][18] = entity.getDstIp();
            params[index][19] = entity.getDstPort();
            params[index][20] = entity.getRealSrcIp();
            params[index][21] = entity.getRealSrcPort();
            params[index][22] = entity.getRealDstIp();
            params[index][23] = entity.getRealDstPort();
            params[index][24] = entity.getExeId();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * insert new statistic port records
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertStatisticPorts(List<StatisticPortPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_stat_ports(exe_id, time_stamp, hardware_name, port_name, port_index, " +
                "send_pkt_num, recv_pkt_num, send_bandwidth, recv_bandwidth, pause_num, backlog, drop_num) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][12];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(StatisticPortPO entity : entities) {
            params[index][0] = entity.getExeId();
            params[index][1] = entity.getTimeStamp();
            params[index][2] = entity.getHardwareName();
            params[index][3] = entity.getPortName();
            params[index][4] = entity.getPortIndex();
            params[index][5] = entity.getSendPktNum();
            params[index][6] = entity.getRecvPktNum();
            params[index][7] = entity.getSendBandwidth();
            params[index][8] = entity.getRecvBandwidth();
            params[index][9] = entity.getPauseNum();
            params[index][10] = entity.getBacklog();
            params[index][11] = entity.getDropNum();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 根据仿真ID查询仿真节点记录
     * @return
     * @throws SQLException
     */
    public List<SimNodePO> selectSimNodesByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, name, type, exe_id as exeId " +
                "FROM sim_node WHERE exe_id = ?";
        ResultSetHandler<List<SimNodePO>> rsh = new BeanListHandler<>(SimNodePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 根据仿真ID查询仿真节点连接记录
     * @return
     * @throws SQLException
     */
    public List<SimLinkPO> selectSimLinksByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, from_node as fromNode, from_port as fromPort, " +
                "to_node as toNode, to_port as toPort, speed, exe_id as exeId " +
                "FROM sim_link WHERE exe_id = ?";
        ResultSetHandler<List<SimLinkPO>> rsh = new BeanListHandler<>(SimLinkPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 根据仿真ID查询仿真消息记录
     * @return
     * @throws SQLException
     */
    public List<SimMessagePO> selectSimMsgsByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, hardware, cpu, core, partition, ip, port, " +
                "application, message, msgsize, msgtype, period, priority, direction, destapp " +
                "FROM sim_message WHERE exe_id = ?";
        ResultSetHandler<List<SimMessagePO>> rsh = new BeanListHandler<>(SimMessagePO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 根据仿真ID查询仿真配置记录
     * @return
     * @throws SQLException
     */
    public List<SimConfigPO> selectSimConfigsByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, type, hardware, port, lfc, pfc, pfctype, lfcthh, " +
                "lfcthl, pfcthh0, pfcthl0, pfcthh1, pfcthl1, pfcthh2, pfcthl2, pfcthh3, pfcthl3, " +
                "port_bond as portbond, priority " +
                "FROM sim_config WHERE exe_id = ?";
        ResultSetHandler<List<SimConfigPO>> rsh = new BeanListHandler<>(SimConfigPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 根据仿真ID、设备名称、端口号查询仿真结果日志记录
     * @return
     * @throws SQLException
     */
    public List<SimResultPO> selectSimResultByExeId(Integer exeId, String hw, Integer port) throws SQLException {
        String sql = "SELECT id, time, log_type as logType, type, name, node, port, direction, protocol, " +
                "message, msg_size as msgSize, sequence, is_segment as isSegment, seg_seq as segSeq, " +
                "msg_type as msgType, priority, src_ip as srcIp, src_port as srcPort, " +
                "dst_ip as dstIp, dst_port as dstPort, real_src_ip as realSrcIp, real_src_port as realSrcPort, " +
                "real_dst_ip as realDstIp, real_dst_port as realDstPort, exe_id as exeId " +
                "FROM sim_result_log WHERE exe_id = ? AND name = ? AND port = ?";
        ResultSetHandler<List<SimResultPO>> rsh = new BeanListHandler<>(SimResultPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, hw, port);
    }

    /**
     * 根据仿真ID、消息名称、消息序号查询仿真结果日志记录
     * @return
     * @throws SQLException
     */
    public List<SimResultPO> selectSimResultByExeIdMsgSeq(Integer exeId, String msg, String sequence) throws SQLException {
        String sql = "SELECT a.id, a.time, a.log_type as logType, a.type, a.name, a.node, a.port, a.direction, a.protocol, " +
                "b.name as message, a.msg_size as msgSize, a.sequence, a.is_segment as isSegment, a.seg_seq as segSeq, " +
                "a.msg_type as msgType, a.priority, a.src_ip as srcIp, a.src_port as srcPort, " +
                "a.dst_ip as dstIp, a.dst_port as dstPort, a.real_src_ip as realSrcIp, a.real_src_port as realSrcPort, " +
                "a.real_dst_ip as realDstIp, a.real_dst_port as realDstPort, a.exe_id as exeId " +
                "FROM sim_result_log a LEFT JOIN message b ON a.message = b.guid " +
                "WHERE a.exe_id = ? AND a.message = ? AND a.sequence = ? ORDER BY time";
        ResultSetHandler<List<SimResultPO>> rsh = new BeanListHandler<>(SimResultPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, msg, sequence);
    }

    /**
     * 查询所有端口数据记录
     * @return
     * @throws SQLException
     */
    public List<StatisticPortPO> selectStatisticPortByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, time_stamp as timeStamp, hardware_name as hardwareName, " +
                "port_name as portName, port_index as portIndex, send_pkt_num as sendPktNum, recv_pkt_num as recvPktNum, " +
                "send_bandwidth as sendBandwidth, recv_bandwidth as recvBandwidth, pause_num as pauseNum, " +
                "backlog, drop_num as dropNum " +
                "FROM sim_stat_ports WHERE exe_id = ?";
        ResultSetHandler<List<StatisticPortPO>> rsh = new BeanListHandler<>(StatisticPortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 查询端口带宽时序数据记录
     * @return
     * @throws SQLException
     */
    public List<StatisticPortPO> selectPortBandwidthByExeIdAndHwNameAndPortName(Integer exeId, String hwName, String portName) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, time_stamp as timeStamp, hardware_name as hardwareName, " +
                "port_name as portName, port_index as portIndex, send_pkt_num as sendPktNum, recv_pkt_num as recvPktNum, " +
                "send_bandwidth as sendBandwidth, recv_bandwidth as recvBandwidth, pause_num as pauseNum, " +
                "backlog, drop_num as dropNum " +
                "FROM sim_stat_ports WHERE exe_id = ? AND hardware_name = ? AND port_name = ? ";
        ResultSetHandler<List<StatisticPortPO>> rsh = new BeanListHandler<>(StatisticPortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, hwName, portName);
    }

    /**
     * 查询端口带宽时序数据的结束时间
     * @return
     * @throws SQLException
     */
    public List<StatisticPortPO> selectLastPortBandwidthByExeIdAndHwNameAndPortName(Integer exeId, String hwName, String portName) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, time_stamp as timeStamp " +
                "FROM sim_stat_ports WHERE exe_id = ? AND hardware_name = ? AND port_name = ? ORDER BY id DESC LIMIT 1";
        ResultSetHandler<List<StatisticPortPO>> rsh = new BeanListHandler<>(StatisticPortPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, hwName, portName);
    }

    /**
     * insert new statistic message records
     * @param entities
     * @return
     * @throws SQLException
     */
    public int[] insertStatisticMessage(List<StatisticMsgPO> entities) throws SQLException {
        if (CollectionUtils.isEmpty(entities)) {
            return null;
        }
        String sql = "INSERT INTO sim_stat_message(id, exe_id, timestamp, sequence, message, send_es, switch_list, recv_es, " +
                "end2end_delay, send_sch_delay, send_buf_delay, send_port_delay, switch_delay, recv_port_delay, recv_app_delay) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[][] params = new Object[entities.size()][15];
        int index = 0;
        this.connProvider.disableAutoCommit();
        for(StatisticMsgPO entity : entities) {
            params[index][0] = entity.getId();
            params[index][1] = entity.getExeId();
            params[index][2] = entity.getTimestamp();
            params[index][3] = entity.getSequence();
            params[index][4] = entity.getMessage();
            params[index][5] = entity.getSendEs();
            params[index][6] = entity.getSwitchList();
            params[index][7] = entity.getRecvEs();
            params[index][8] = entity.getEnd2endDelay();
            params[index][9] = entity.getSendSchDelay();
            params[index][10] = entity.getSendBufDelay();
            params[index][11] = entity.getSendPortDelay();
            params[index][12] = entity.getSwitchDelay();
            params[index][13] = entity.getRecvPortDelay();
            params[index][14] = entity.getRecvAppDelay();
            index++;
        }
        int[] result = this.queryRunner.batch(this.getConnection(), sql, params);
        this.connProvider.commit();
        return result;
    }

    /**
     * 查询所有消息统计数据记录
     * @return
     * @throws SQLException
     */
    public List<StatisticMsgPO> selectStatisticMsgByExeId(Integer exeId) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, timestamp, sequence, message, send_es as sendEs, switch_list as switchList, " +
                "recv_es as recvEs, end2end_delay as end2endDelay, send_sch_delay as sendSchDelay, " +
                "send_buf_delay as sendBufDelay, send_port_delay as sendPortDelay, switch_delay as switchDelay, " +
                "recv_port_delay as recvPortDelay, recv_app_delay as recvAppDelay " +
                "FROM sim_stat_message WHERE exe_id = ?";
        ResultSetHandler<List<StatisticMsgPO>> rsh = new BeanListHandler<>(StatisticMsgPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId);
    }

    /**
     * 查询消息端到端延迟时序数据记录
     * @return
     * @throws SQLException
     */
    public List<StatisticMsgPO> selectMsgDelaySequenceByExeIdAndMsg(Integer exeId, String messageName, String recvEs) throws SQLException {
        String sql = "SELECT id, exe_id as exeId, timestamp, sequence, message, send_es as sendEs, switch_list as switchList, " +
                "recv_es as recvEs, end2end_delay as end2endDelay, send_sch_delay as sendSchDelay, " +
                "send_buf_delay as sendBufDelay, send_port_delay as sendPortDelay, switch_delay as switchDelay, " +
                "recv_port_delay as recvPortDelay, recv_app_delay as recvAppDelay " +
                "FROM sim_stat_message WHERE exe_id = ? AND message = ? AND recv_es = ?";
        ResultSetHandler<List<StatisticMsgPO>> rsh = new BeanListHandler<>(StatisticMsgPO.class);
        return this.queryRunner.query(this.getConnection(), sql, rsh, exeId, messageName, recvEs);
    }

    /**
     * 查询消息端到端延迟时序数据记录数量
     * @return
     * @throws SQLException
     */
    public Integer selectMsgRowsByExeIdAndMsg(Integer exeId, String messageName) throws SQLException {
        String sql = "SELECT count(1) FROM sim_stat_message WHERE exe_id = ? AND message = ? ";
        return this.queryRunner.query(this.getConnection(), sql, new ScalarHandler<>(), exeId, messageName);
    }

    /**
     * @return maximum id of table sim_node
     * @throws SQLException
     */
    public Integer getMaxNodeEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_node";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_link
     * @throws SQLException
     */
    public Integer getMaxLinkEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_link";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_message
     * @throws SQLException
     */
    public Integer getMaxMessageEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_message";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_config
     * @throws SQLException
     */
    public Integer getMaxConfigEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_config";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }

    /**
     * @return maximum id of table sim_result_log
     * @throws SQLException
     */
    public Integer getMaxResultEntityId() throws SQLException {
        String sql = "SELECT max(id) FROM sim_result_log";
        Integer id = queryRunner.query(this.getConnection(), sql, new ScalarHandler<Integer>());
        if (null == id) return 0;
        return id;
    }
}
