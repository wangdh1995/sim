package com.shforegoer.sim.model.PO;

import java.io.Serializable;
import java.util.List;

public class StatisticMsgPO extends BaseModel implements Serializable {
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;
    /**
     * 消息生成时刻
     */
    Double timestamp;
    /**
     * 消息序列
     */
    String sequence;
    /**
     * 消息名称
     */
    String message;
    /**
     * 消息分片前原始长度
     */
    Integer msgSize;
    /**
     * 发送终端
     */
    String sendEs;
    /**
     * 经过的交换机名称列表：SWITCH1, SWITCH2, ...
     */
    String switchList;
    /**
     * 接收终端
     */
    String recvEs;
    /**
     * 端到端总延迟，单位微秒us，下同
     */
    Double end2endDelay;
    /**
     * 消息生成入通信缓冲区延时
     */
    Double sendSchDelay;
    /**
     * 缓存区到网卡输出端口延时
     */
    Double sendBufDelay;
    /**
     * 网卡端口发送延时
     */
    Double sendPortDelay;
    /**
     * 交换机延时：2.000,2.000,...
     */
    String switchDelay;
    /**
     * 接收到缓存区延时
     */
    Double recvPortDelay;
    /**
     * 缓冲区到应用分区延时
     */
    Double recvAppDelay;
    /**
     * 临时存储变量，到接收端mac节点时刻
     */
    Double recvMacTime;

    List<Double> switchMaxDelay;

    public StatisticMsgPO() {
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }

    public Double getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Double timestamp) {
        this.timestamp = timestamp;
    }

    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {
        this.sequence = sequence;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getMsgSize() {
        return msgSize;
    }

    public void setMsgSize(Integer msgSize) {
        this.msgSize = msgSize;
    }

    public String getSendEs() {
        return sendEs;
    }

    public void setSendEs(String sendEs) {
        this.sendEs = sendEs;
    }

    public String getSwitchList() {
        return switchList;
    }

    public void setSwitchList(String switchList) {
        this.switchList = switchList;
    }

    public String getRecvEs() {
        return recvEs;
    }

    public void setRecvEs(String recvEs) {
        this.recvEs = recvEs;
    }

    public Double getEnd2endDelay() {
        return end2endDelay;
    }

    public void setEnd2endDelay(Double end2endDelay) {
        this.end2endDelay = end2endDelay;
    }

    public Double getSendSchDelay() {
        return sendSchDelay;
    }

    public void setSendSchDelay(Double sendSchDelay) {
        this.sendSchDelay = sendSchDelay;
    }

    public Double getSendBufDelay() {
        return sendBufDelay;
    }

    public void setSendBufDelay(Double sendBufDelay) {
        this.sendBufDelay = sendBufDelay;
    }

    public Double getSendPortDelay() {
        return sendPortDelay;
    }

    public void setSendPortDelay(Double sendPortDelay) {
        this.sendPortDelay = sendPortDelay;
    }

    public String getSwitchDelay() {
        return switchDelay;
    }

    public void setSwitchDelay(String switchDelay) {
        this.switchDelay = switchDelay;
    }

    public Double getRecvPortDelay() {
        return recvPortDelay;
    }

    public void setRecvPortDelay(Double recvPortDelay) {
        this.recvPortDelay = recvPortDelay;
    }

    public Double getRecvAppDelay() {
        return recvAppDelay;
    }

    public void setRecvAppDelay(Double recvAppDelay) {
        this.recvAppDelay = recvAppDelay;
    }

    public Double getRecvMacTime() {
        return recvMacTime;
    }

    public void setRecvMacTime(Double recvMacTime) {
        this.recvMacTime = recvMacTime;
    }

    public List<Double> getSwitchMaxDelay() {
        return switchMaxDelay;
    }

    public void setSwitchMaxDelay(List<Double> switchMaxDelay) {
        this.switchMaxDelay = switchMaxDelay;
    }
}
