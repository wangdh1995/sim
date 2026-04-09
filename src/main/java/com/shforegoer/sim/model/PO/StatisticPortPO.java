package com.shforegoer.sim.model.PO;

public class StatisticPortPO extends BaseModel {
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;
    /**
     * 时间戳
     */
    String timeStamp;
    /**
     * 硬件设备名称
     */
    String hardwareName;
    /**
     * 端口名称
     */
    String portName;
    /**
     * 端口号
     */
    String portIndex;
    /**
     * 发送包数量
     */
    Integer sendPktNum;
    /**
     * 接收包数量
     */
    Integer recvPktNum;
    /**
     * 最大发送带宽 bps
     */
    Double sendBandwidth;
    /**
     * 最大接收带宽 bps
     */
    Double recvBandwidth;
    /**
     * 接收PAUSE帧数量
     */
    Integer pauseNum;
    /**
     * 发送队列积压
     */
    Integer backlog;
    /**
     * 丢帧数量
     */
    Integer dropNum;

    public StatisticPortPO() {
    }

    public StatisticPortPO(Integer exeId, String timeStamp, String hardwareName, String portName, String portIndex,
                           Integer sendPktNum, Integer recvPktNum, Double sendBandwidth, Double recvBandwidth, Integer pauseNum) {
        this.exeId = exeId;
        this.timeStamp = timeStamp;
        this.hardwareName = hardwareName;
        this.portName = portName;
        this.portIndex = portIndex;
        this.sendPktNum = sendPktNum;
        this.recvPktNum = recvPktNum;
        this.sendBandwidth = sendBandwidth;
        this.recvBandwidth = recvBandwidth;
        this.pauseNum = pauseNum;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getHardwareName() {
        return hardwareName;
    }

    public void setHardwareName(String hardwareName) {
        this.hardwareName = hardwareName;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }

    public String getPortIndex() {
        return portIndex;
    }

    public void setPortIndex(String portIndex) {
        this.portIndex = portIndex;
    }

    public Integer getSendPktNum() {
        return sendPktNum;
    }

    public void setSendPktNum(Integer sendPktNum) {
        this.sendPktNum = sendPktNum;
    }

    public Integer getRecvPktNum() {
        return recvPktNum;
    }

    public void setRecvPktNum(Integer recvPktNum) {
        this.recvPktNum = recvPktNum;
    }

    public Double getSendBandwidth() {
        return sendBandwidth;
    }

    public void setSendBandwidth(Double sendBandwidth) {
        this.sendBandwidth = sendBandwidth;
    }

    public Double getRecvBandwidth() {
        return recvBandwidth;
    }

    public void setRecvBandwidth(Double recvBandwidth) {
        this.recvBandwidth = recvBandwidth;
    }

    public Integer getPauseNum() {
        return pauseNum;
    }

    public void setPauseNum(Integer pauseNum) {
        this.pauseNum = pauseNum;
    }

    public Integer getBacklog() {
        return backlog;
    }

    public void setBacklog(Integer backlog) {
        this.backlog = backlog;
    }

    public Integer getDropNum() {
        return dropNum;
    }

    public void setDropNum(Integer dropNum) {
        this.dropNum = dropNum;
    }
}
