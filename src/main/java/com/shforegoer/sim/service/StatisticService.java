package com.shforegoer.sim.service;

import com.google.gson.Gson;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.model.StatisticMsgEntity;
import com.shforegoer.sim.model.StatisticPortEntity;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仿真统计结果管理服务
 */
public class StatisticService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(StatisticService.class);

    private SimulationDaoImpl simMgrDao;

    private HardwareService hdService = new HardwareService();

    private Gson gson = new Gson();

    public StatisticService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.simMgrDao = this.context.getBean(SimulationDaoImpl.class);
    }

    /**
     * 根据执行ID查询端口统计信息
     * @param execId
     * @return
     */
    public List<StatisticPortEntity> findStatisticPortByExec(Integer execId, String hwType) {
        List<StatisticPortEntity> resList = new ArrayList<>();
        try {
            List<StatisticPortPO> list = simMgrDao.selectStatisticPortByExeId(execId);
            if (CollectionUtils.isEmpty(list)) {
                return resList;
            }
            Map<String, String> hwNameTypeMap = new HashMap<>();
            if (StringUtils.isNotEmpty(hwType)) {
                List<SimConfigPO> configList = simMgrDao.selectSimConfigsByExeId(execId);
                if (CollectionUtils.isNotEmpty(configList)) {
                    for (SimConfigPO tmp : configList) {
                        hwNameTypeMap.put(tmp.getHardware(), tmp.getType());
                    }
                } else {
                    List<HardwarePO> hwList = this.hdService.findAllActiveHardwares();
                    for (HardwarePO tmp : hwList) {
                        hwNameTypeMap.put(tmp.getName(), tmp.getType());
                    }
                }
            }

            Map<String, List<StatisticPortPO>> portGroup = new LinkedHashMap<>();
            for (StatisticPortPO tmp : list) {
                if (StringUtils.isNotEmpty(hwType) && !hwType.equalsIgnoreCase(hwNameTypeMap.get(tmp.getHardwareName()))) {
                    continue;
                }
                String key = tmp.getHardwareName()+"#"+tmp.getPortName();
                List<StatisticPortPO> tmpList = portGroup.get(key);
                if (null == tmpList) {
                    tmpList = new ArrayList<>();
                    portGroup.put(key, tmpList);
                }
                tmpList.add(tmp);
            }

            List<StatisticPortEntity> tmpList = new ArrayList<>();
            for (Map.Entry<String, List<StatisticPortPO>> entry : portGroup.entrySet()) {
                Integer sendPkt = 0;
                Integer recvPkt = 0;
                Integer pauseNum = 0;
                Integer dropNum = 0;
                Double maxSend = 0.0;
                Double maxRecv = 0.0;
                Integer maxBacklog = 0;
                String portIndex = "";
                for (StatisticPortPO tmp : entry.getValue()) {
                    portIndex = tmp.getPortIndex();
                    sendPkt = sendPkt + tmp.getSendPktNum();
                    recvPkt = recvPkt + tmp.getRecvPktNum();
                    if (tmp.getSendBandwidth() - maxSend > 0.000000001) {
                        maxSend = tmp.getSendBandwidth();
                    }
                    if (tmp.getRecvBandwidth() - maxRecv > 0.000000001) {
                        maxRecv = tmp.getRecvBandwidth();
                    }
                    if (tmp.getPauseNum() > pauseNum) {
                        pauseNum = tmp.getPauseNum();
                    }
                    if (tmp.getDropNum() > dropNum) {
                        dropNum = tmp.getDropNum();
                    }
                    if (tmp.getBacklog() > maxBacklog) {
                        maxBacklog = tmp.getBacklog();
                    }
                }
                if (0 == sendPkt && 0 == recvPkt) {
                    continue;
                }
                Double sendBandwidth = maxSend / 1000000000.0; //显示单位Gbps
                Double recvBandwidth = maxRecv / 1000000000.0; //显示单位Gbps
                String[] portInfo = entry.getKey().split("#");
                StatisticPortEntity statPort = new StatisticPortEntity("", portInfo[0],
                        portInfo[1], sendPkt.toString(), recvPkt.toString(),
                        CommonToolUtil.formatBound(sendBandwidth),
                        CommonToolUtil.formatBound(recvBandwidth));
                statPort.setPausenum(pauseNum.toString());
                statPort.setBacklog(maxBacklog.toString());
                statPort.setDropnum(dropNum.toString());
                statPort.setPortindex(portIndex);
                //补充计算终端的（未分包）消息发送/接收条数
                if (Constants.ENDSYSTEM.equalsIgnoreCase(hwType)) {
                    this.fillSendRecvPktNum(execId, statPort);
                }
                tmpList.add(statPort);
            }
            resList = tmpList.stream().sorted(Comparator.comparing(StatisticPortEntity::getHardware)
                    .thenComparing(StatisticPortEntity::getPort))
                    .collect(Collectors.toList());
            int seq = 1;
            for (StatisticPortEntity tmp : resList) {
                tmp.setGid("" + seq++);
            }
        } catch (SQLException se) {
            Log.error("StatisticService findStatisticPortByExec SQL error.", se);
        }
        return resList;
    }

    /**
     * 查询统计终端设备端口的发送/接收（未分包）消息数
     * @param exeId
     * @param statPort
     */
    protected void fillSendRecvPktNum(Integer exeId, StatisticPortEntity statPort) {
        try {
            List<SimMessagePO> list = this.simMgrDao.selectSimMsgsByExeId(exeId);
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            List<SimMessagePO> sendMsgs = new ArrayList<>();
            List<SimMessagePO> recvMsgs = new ArrayList<>();
            for (int i = 0; i < list.size(); ) {
                SimMessagePO msgtx = list.get(i);
                SimMessagePO msgrx = list.get(i+1);
                if (msgtx.getHardware().equalsIgnoreCase(statPort.getHardware())) {
                    sendMsgs.add(msgtx);
                }
                if (msgrx.getHardware().equalsIgnoreCase(statPort.getHardware())) {
                    recvMsgs.add(msgrx);
                }
                i = i + 2;
            }
            int sendSum = 0;
            for (SimMessagePO s : sendMsgs) {
                List<StatisticPortPO> slist = this.simMgrDao.selectLastPortBandwidthByExeIdAndHwNameAndPortName(exeId, s.getHardware(), "A");
                if (CollectionUtils.isEmpty(slist)) {
                    continue;
                }
                String endTimeStr = slist.get(0).getTimeStamp();
                Double simDuration = (Double.valueOf(endTimeStr) - 10.0) * 1000000;
                sendSum = sendSum + (int)(simDuration / s.getPeriod());
            }
            statPort.setSendpktnum("" + sendSum);
            int recvSum = 0;
            for (SimMessagePO r : recvMsgs) {
                Integer rows = simMgrDao.selectMsgRowsByExeIdAndMsg(exeId, r.getMessage());
                if (null != rows) {
                    recvSum = recvSum + rows;
                }
            }
            statPort.setRecvpktnum("" + recvSum);
        } catch (Exception e) {
            Log.error("StatisticService fillSendRecvPktNum error.", e);
        }
    }

    /**
     * 根据执行ID查询消息统计信息
     * @param execId
     * @return
     */
    public List<StatisticMsgEntity> findStatisticMsgByExec(Integer execId) {
        List<StatisticMsgEntity> resList = new ArrayList<>();
        try {
            List<StatisticMsgPO> list = simMgrDao.selectStatisticMsgByExeId(execId);
            if (CollectionUtils.isEmpty(list)) {
                return resList;
            }
            Map<List<String>, List<StatisticMsgPO>> msgGroup = list.stream().collect(Collectors.groupingBy(msg->Arrays.asList(msg.getMessage(), msg.getRecvEs()), Collectors.toList()));

            for (Map.Entry<List<String>, List<StatisticMsgPO>> entry : msgGroup.entrySet()) {
                Double end2endDelay = 0d;
                Double end2endDelay_min = 1000000000.0d;
                Double sendschdelay = 0d;
                Double sendbufdelay = 0d;
                Double sendportdelay = 0d;
                String switchdelay = "[]";
                Double recvportdelay = 0d;
                Double recvappdelay = 0d;
                String sendEs = "";
                String switchList = "";
                String recvEs = "";
                for (StatisticMsgPO tmp : entry.getValue()) {
                    if (null != tmp.getEnd2endDelay() && (tmp.getEnd2endDelay() - end2endDelay > 0.000000001)) {
                        end2endDelay = tmp.getEnd2endDelay();
                    }
                    if (null != tmp.getEnd2endDelay() && (tmp.getEnd2endDelay() - end2endDelay_min < 0.000000001)) {
                        end2endDelay_min = tmp.getEnd2endDelay();
                    }
                    if (null != tmp.getSendSchDelay() && (tmp.getSendSchDelay() - sendschdelay > 0.000000001)) {
                        sendschdelay = tmp.getSendSchDelay();
                    }
                    if (null != tmp.getSendBufDelay() && (tmp.getSendBufDelay() - sendbufdelay > 0.000000001)) {
                        sendbufdelay = tmp.getSendBufDelay();
                    }
                    if (null != tmp.getSendPortDelay() && (tmp.getSendPortDelay() - sendportdelay > 0.000000001)) {
                        sendportdelay = tmp.getSendPortDelay();
                    }
                    if (!tmp.getSwitchDelay().contains("null") && this.compareSwitchDelayArr(tmp.getSwitchDelay(), switchdelay) > 0) {
                        switchdelay = tmp.getSwitchDelay();
                    }
                    if (null != tmp.getRecvPortDelay() && (tmp.getRecvPortDelay() - recvportdelay > 0.000000001)) {
                        recvportdelay = tmp.getRecvPortDelay();
                    }
                    if (null != tmp.getRecvAppDelay() && (tmp.getRecvAppDelay() - recvappdelay > 0.000000001)) {
                        recvappdelay = tmp.getRecvAppDelay();
                    }
                    if (sendEs.equals("") && StringUtils.isNotEmpty(tmp.getSendEs())) {
                        sendEs = tmp.getSendEs();
                    }
                    if (switchList.equals("") && StringUtils.isNotEmpty(tmp.getSwitchList())) {
                        switchList = tmp.getSwitchList();
                    }
                    if (recvEs.equals("") && StringUtils.isNotEmpty(tmp.getRecvEs())) {
                        recvEs = tmp.getRecvEs();
                    }
                }
                Double tmpDelay = end2endDelay - end2endDelay_min;
                Double end2endJitter = tmpDelay < 0.000000001 ? 0.0d : tmpDelay;
                StatisticMsgEntity statMsg = new StatisticMsgEntity("", "", entry.getKey().get(0),
                        sendEs, switchList, recvEs,
                        CommonToolUtil.formatBound(end2endDelay, 3), CommonToolUtil.formatBound(end2endJitter, 3),
                        CommonToolUtil.formatBound(sendschdelay, 3), CommonToolUtil.formatBound(sendbufdelay, 3),
                        CommonToolUtil.formatBound(sendportdelay, 3), switchdelay,
                        CommonToolUtil.formatBound(recvportdelay, 3), CommonToolUtil.formatBound(recvappdelay, 3));
                resList.add(statMsg);
            }
            int seq = 1;
            resList = resList.stream()
                    .sorted(Comparator.comparing(StatisticMsgEntity::getMessage).thenComparing(StatisticMsgEntity::getRecves))
                    .collect(Collectors.toList());
            for (StatisticMsgEntity tmp : resList) {
                tmp.setGid("" + seq++);
            }
        } catch (SQLException se) {
            Log.error("StatisticService findStatisticMsgByExec SQL error.", se);
        }
        return resList;
    }

    /**
     * 根据执行ID和设备名称、端口名称查询接口带宽时间序列记录
     * @param execId
     * @param hwName
     * @param portName
     * @return
     */
    public List<StatisticPortEntity> findPortBandwidthSequence(Integer execId, String hwName, String portName) {
        List<StatisticPortEntity> resList = new ArrayList<>();
        try {
            List<StatisticPortPO> list = simMgrDao.selectPortBandwidthByExeIdAndHwNameAndPortName(execId, hwName, portName);
            if (CollectionUtils.isEmpty(list)) {
                return resList;
            }
            for (StatisticPortPO tmp : list) {
                Double sendBandwidth = tmp.getSendBandwidth() / 1000000000.0; //显示单位Gbps
                Double recvBandwidth = tmp.getRecvBandwidth() / 1000000000.0; //显示单位Gbps
                StatisticPortEntity statPort = new StatisticPortEntity(tmp.getTimeStamp(), tmp.getHardwareName(),
                        tmp.getPortName(), CommonToolUtil.formatBound(sendBandwidth), CommonToolUtil.formatBound(recvBandwidth));
                statPort.setPausenum(tmp.getPauseNum().toString());
                resList.add(statPort);
            }
        } catch (SQLException se) {
            Log.error("StatisticService findPortBandwidthSequence SQL error.", se);
        }
        return resList;
    }

    /**
     * 根据执行ID和消息名称查询消息时间序列记录
     * @param execId
     * @param messageName
     * @return
     */
    public List<StatisticMsgEntity> findMsgDelaySequenceByMsg(Integer execId, String messageName, String recvEs) {
        List<StatisticMsgEntity> resList = new ArrayList<>();
        try {
            List<StatisticMsgPO> list = simMgrDao.selectMsgDelaySequenceByExeIdAndMsg(execId, messageName, recvEs);
            if (CollectionUtils.isEmpty(list)) {
                return resList;
            }
            for (StatisticMsgPO tmp : list) {
                StatisticMsgEntity statPort = new StatisticMsgEntity(tmp.getTimestamp().toString(), tmp.getSequence(),
                        tmp.getMessage(), CommonToolUtil.formatBound(tmp.getEnd2endDelay(), 3));
                resList.add(statPort);
            }
        } catch (SQLException se) {
            Log.error("StatisticService findMsgDelaySequenceByMsg SQL error.", se);
        }
        return resList;
    }

    /**
     * 比较两个交换机延迟序列大小，前者较大返回1，相等返回0，小于返回-1
     * @param delayArr  格式：[123.1,456.2,789.3]
     * @param othDelayArr
     * @return
     */
    private int compareSwitchDelayArr(String delayArr, String othDelayArr) {
        List<Double> aList = this.gson.fromJson(delayArr, List.class);
        Double aVal = 0.0d;
        for (Double tmp : aList) {
            aVal += tmp;
        }
        List<Double> bList = this.gson.fromJson(othDelayArr, List.class);
        Double bVal = 0.0d;
        for (Double tmp : bList) {
            bVal += tmp;
        }
        return aVal.compareTo(bVal);
    }

}
