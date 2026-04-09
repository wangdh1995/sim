package com.shforegoer.sim.model.PO;

public class MessagePO extends BaseModel {
    /**
     * 消息长度，单位字节
     */
    Integer msgSize;
    /**
     * 消息类型（TCP、UDP、RDMA...）
     */
    String msgType;
    /**
     * QP类型：UD、RC（如果消息类型是RDMA）
     */
    String qpType;
    /**
     * QPN：QP编号
     */
    String qpn;
    /**
     * 消息优先级：0、1、2、3
     * RDMA为2
     */
    Integer priority;
    /**
     * 周期，单位毫秒
     */
    Integer period;
    /**
     * 传输最小间隔
     */
    Integer transIntervalMin;
    /**
     * 所属端口
     */
    String portName;
    /**
     * 端口号
     */
    Integer portId;
    /**
     * 消息发送类型，单播/广播
     */
    String sendType;
    /**
     * 所属应用ID
     */
    Integer appId;
    /**
     * 目标 IP 地址
     */
    String destIp;
    /**
     * 目标 MAC 地址
     */
    String destMac;
    /**
     * 消息接收模式：INTERUPT
     */
    String receiveMode;
    /**
     * 目标应用名称
     */
    String destApp;
    /**
     * 目标终端名称
     */
    String destESName;
    /**
     * 目标端口ID
     */
    String destPort;
    /**
     * 目标CPU序号
     */
    Integer destCpu;
    /**
     * 目标CPU的内核序号
     */
    Integer destCore;
    /**
     * 目标分区号
     */
    Integer destPartition;
    /**
     * 目标QPN：QP编号
     */
    String destQpn;
    /**
     * Constructor
     */
    public MessagePO() {
    }

    public Integer getMsgSize() {
        return msgSize;
    }

    public void setMsgSize(Integer msgSize) {
        this.msgSize = msgSize;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getQpType() {
        return qpType;
    }

    public void setQpType(String qpType) {
        this.qpType = qpType;
    }

    public String getQpn() {
        return qpn;
    }

    public void setQpn(String qpn) {
        this.qpn = qpn;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getPeriod() {
        return period;
    }

    public void setPeriod(Integer period) {
        this.period = period;
    }

    public Integer getTransIntervalMin() {
        return transIntervalMin;
    }

    public void setTransIntervalMin(Integer transIntervalMin) {
        this.transIntervalMin = transIntervalMin;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }

    public Integer getPortId() {
        return portId;
    }

    public void setPortId(Integer portId) {
        this.portId = portId;
    }

    public String getSendType() {
        return sendType;
    }

    public void setSendType(String sendType) {
        this.sendType = sendType;
    }

    public Integer getAppId() {
        return appId;
    }

    public void setAppId(Integer appId) {
        this.appId = appId;
    }

    public String getDestIp() {
        return destIp;
    }

    public void setDestIp(String destIp) {
        this.destIp = destIp;
    }

    public String getDestMac() {
        return destMac;
    }

    public void setDestMac(String destMac) {
        this.destMac = destMac;
    }

    public String getReceiveMode() {
        return receiveMode;
    }

    public void setReceiveMode(String receiveMode) {
        this.receiveMode = receiveMode;
    }

    public String getDestApp() {
        return destApp;
    }

    public void setDestApp(String destApp) {
        this.destApp = destApp;
    }

    public String getDestESName() {
        return destESName;
    }

    public void setDestESName(String destESName) {
        this.destESName = destESName;
    }

    public String getDestPort() {
        return destPort;
    }

    public void setDestPort(String destPort) {
        this.destPort = destPort;
    }

    public Integer getDestCpu() {
        return destCpu;
    }

    public void setDestCpu(Integer destCpu) {
        this.destCpu = destCpu;
    }

    public Integer getDestCore() {
        return destCore;
    }

    public void setDestCore(Integer destCore) {
        this.destCore = destCore;
    }

    public Integer getDestPartition() {
        return destPartition;
    }

    public void setDestPartition(Integer destPartition) {
        this.destPartition = destPartition;
    }

    public String getDestQpn() {
        return destQpn;
    }

    public void setDestQpn(String destQpn) {
        this.destQpn = destQpn;
    }
}
