package com.shforegoer.sim.model.PO;

import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class SimMsgResultPO extends BaseModel {
    /**
     * 日志类型，INFO、DISCARD
     */
    String logType;
    /**
     * 消息名称
     */
    String message;
    /**
     * 消息长度，配置文件定义的消息体长度，单位字节
     */
    Integer msgSize;
    /**
     * 消息序号，用于区分周期性发送消息
     */
    String sequence;
    /**
     * 消息分类：
     * APP=普通业务消息
     * PAUSE=流控消息帧
     * CNP=ECN拥塞通知
     */
    String msgType;
    /**
     * 消息优先级
     */
    Integer priority;
    /**
     * 发送终端名称
     */
    String sendEs;
    /**
     * 仿真时刻，精确到小数点后9位（下同）
     */
    Double appSendTime;
    Double macSendTime;
    Double switchSendTime;
    Double portSendTime;
    /**
     * 交换机转发序列
     */
    List<SimSwitchTransPO> switchList = new ArrayList<>();
    /**
     * 接收终端名称
     */
    String recvEs;
    Double portRecvTime;
    Double macRecvTime;
    Double appRecvTime;
    /**
     * 消息是否分片
     */
    Integer isSegment;
    /**
     * 消息分片序号
     */
    Integer segSeq;
    /**
     * 分片长度，包括协议包头，单位字节
     */
    Integer segSize;

    public SimMsgResultPO() {
    }

    public SimMsgResultPO(String logType, String message, Integer msgSize, String sequence, String msgType,
                          Integer priority) {
        this.logType = logType;
        this.message = message;
        this.msgSize = msgSize;
        this.sequence = sequence;
        this.msgType = msgType;
        this.priority = priority;
    }

    public void setRecvInfo(String recvEs, Double portRecvTime, Double macRecvTime) {
        this.recvEs = recvEs;
        this.portRecvTime = portRecvTime;
        this.macRecvTime = macRecvTime;
    }

    public void setRecvAppInfo(String recvEs, Double appRecvTime) {
        this.recvEs = recvEs;
        this.appRecvTime = appRecvTime;
    }

    public void setSegInfo(Integer isSegment, Integer segSeq, Integer segSize) {
        this.isSegment = isSegment;
        this.segSeq = segSeq;
        this.segSize = segSize;
    }

    public void addSwitchSeq(String name, Integer port,
                             String direction, Double simTime) {
        switchList.add(new SimSwitchTransPO(name, port, direction, simTime));
    }

    public String getSwitchListStr() {
        if (CollectionUtils.isEmpty(switchList)) {
            return "";
        }
        StringBuilder sb = new StringBuilder("[");
        for (SimSwitchTransPO item : switchList) {
            if (item.getDirection().equals("recv")) {
                sb.append(item.getName()).append(",");
            }
        }
        sb.deleteCharAt(sb.length()-1);
        sb.append("]");
        return sb.toString();
    }

    public String getSwitchDelayStr() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0, size = switchList.size(); i < size; ) {
            SimSwitchTransPO curr = switchList.get(i);
            SimSwitchTransPO next = switchList.get(i + 1);
            if (curr.getName().equals(next.getName())
                    && curr.direction.equals("recv")
                    && next.direction.equals("send")) {
                sb.append(CommonToolUtil.calculateDelay(curr.getSimTime(), next.getSimTime())).append(",");
            }
            i = i + 2;
        }
        sb.deleteCharAt(sb.length()-1);
        sb.append("]");
        return sb.toString();
    }

    public List<Double> getSwitchDelayList() {
        List<Double> delayList = new ArrayList<>();
        for (int i = 0, size = switchList.size(); i < size; ) {
            SimSwitchTransPO curr = switchList.get(i);
            SimSwitchTransPO next = switchList.get(i + 1);
            if (curr.getName().equals(next.getName())
                    && curr.direction.equals("recv")
                    && next.direction.equals("send")) {
                delayList.add(CommonToolUtil.calculateDelay(curr.getSimTime(), next.getSimTime()));
            }
            i = i + 2;
        }
        return delayList;
    }

    public Double getFirstSwitchRecvTime() {
        return null == switchList.get(0) ? null : switchList.get(0).getSimTime();
    }

    public void setSendEs(String sendEs) {
        this.sendEs = sendEs;
    }

    public void setAppSendTime(Double appSendTime) {
        this.appSendTime = appSendTime;
    }

    public void setMacSendTime(Double macSendTime) {
        this.macSendTime = macSendTime;
    }

    public void setSwitchSendTime(Double switchSendTime) {
        this.switchSendTime = switchSendTime;
    }

    public void setPortSendTime(Double portSendTime) {
        this.portSendTime = portSendTime;
    }

    public void setRecvEs(String recvEs) {
        this.recvEs = recvEs;
    }

    public void setPortRecvTime(Double portRecvTime) {
        this.portRecvTime = portRecvTime;
    }

    public void setMacRecvTime(Double macRecvTime) {
        this.macRecvTime = macRecvTime;
    }

    public void setAppRecvTime(Double appRecvTime) {
        this.appRecvTime = appRecvTime;
    }

    public String getLogType() {
        return logType;
    }

    public String getMessage() {
        return message;
    }

    public Integer getMsgSize() {
        return msgSize;
    }

    public String getSequence() {
        return sequence;
    }

    public String getMsgType() {
        return msgType;
    }

    public Integer getPriority() {
        return priority;
    }

    public String getSendEs() {
        return sendEs;
    }

    public Double getAppSendTime() {
        return appSendTime;
    }

    public Double getMacSendTime() {
        return macSendTime;
    }

    public Double getSwitchSendTime() {
        return switchSendTime;
    }

    public Double getPortSendTime() {
        return portSendTime;
    }

    public List<SimSwitchTransPO> getSwitchList() {
        return switchList;
    }

    public String getRecvEs() {
        return recvEs;
    }

    public Double getPortRecvTime() {
        return portRecvTime;
    }

    public Double getMacRecvTime() {
        return macRecvTime;
    }

    public Double getAppRecvTime() {
        return appRecvTime;
    }

    public Integer getIsSegment() {
        return isSegment;
    }

    public Integer getSegSeq() {
        return segSeq;
    }

    public Integer getSegSize() {
        return segSize;
    }
}
