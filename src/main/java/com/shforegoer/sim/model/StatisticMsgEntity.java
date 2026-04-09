package com.shforegoer.sim.model;

public class StatisticMsgEntity extends BaseEntity{
    private String timestamp;

    private String sequence;

    private String message;

    private String sendes;

    private String cpu;

    private String core;

    private String partition;

    private String switchname;

    private String recves;

    private String endtoenddelay;   //端到端总体延时
    private String endtoendjitter;  //端到端总体抖动

    private String sendschdelay;    //数据生成入通信缓冲区延时
    private String sendbufdelay;    //缓存区到网卡输出端口延时
    private String sendportdelay;   //网卡端口发送延时
    private String switchdelay;     //交换机延时：SWITCH1=0.000002, SWITCH2=0.000002, ...
    private String recvportdelay;   //接收到缓存区延时
    private String recvappdelay;    //缓冲区到应用分区延时

    public StatisticMsgEntity(String timestamp, String sequence, String message, String endtoenddelay) {
        this.timestamp = timestamp;
        this.sequence = sequence;
        this.message = message;
        this.endtoenddelay = endtoenddelay;
    }

    public StatisticMsgEntity(String gid, String sequence, String message, String sendes, String switchname,
                              String recves, String endtoenddelay, String endtoendjitter, String sendschdelay,
                              String sendbufdelay, String sendportdelay, String switchdelay, String recvportdelay,
                              String recvappdelay) {
        setGid(gid);
        this.sequence = sequence;
        this.message = message;
        this.sendes = sendes;
        this.switchname = switchname;
        this.recves = recves;
        this.endtoenddelay = endtoenddelay;
        this.endtoendjitter = endtoendjitter;
        this.sendschdelay = sendschdelay;
        this.sendbufdelay = sendbufdelay;
        this.sendportdelay = sendportdelay;
        this.switchdelay = switchdelay;
        this.recvportdelay = recvportdelay;
        this.recvappdelay = recvappdelay;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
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

    public String getSendes() {
        return sendes;
    }

    public void setSendes(String sendes) {
        this.sendes = sendes;
    }

    public String getCpu() {
        return cpu;
    }

    public void setCpu(String cpu) {
        this.cpu = cpu;
    }

    public String getCore() {
        return core;
    }

    public void setCore(String core) {
        this.core = core;
    }

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    public String getSwitchname() {
        return switchname;
    }

    public void setSwitchname(String switchname) {
        this.switchname = switchname;
    }

    public String getRecves() {
        return recves;
    }

    public void setRecves(String recves) {
        this.recves = recves;
    }

    public String getEndtoenddelay() {
        return endtoenddelay;
    }

    public void setEndtoenddelay(String endtoenddelay) {
        this.endtoenddelay = endtoenddelay;
    }

    public String getEndtoendjitter() {
        return endtoendjitter;
    }

    public void setEndtoendjitter(String endtoendjitter) {
        this.endtoendjitter = endtoendjitter;
    }

    public String getSendschdelay() {
        return sendschdelay;
    }

    public void setSendschdelay(String sendschdelay) {
        this.sendschdelay = sendschdelay;
    }

    public String getSendbufdelay() {
        return sendbufdelay;
    }

    public void setSendbufdelay(String sendbufdelay) {
        this.sendbufdelay = sendbufdelay;
    }

    public String getSendportdelay() {
        return sendportdelay;
    }

    public void setSendportdelay(String sendportdelay) {
        this.sendportdelay = sendportdelay;
    }

    public String getSwitchdelay() {
        return switchdelay;
    }

    public void setSwitchdelay(String switchdelay) {
        this.switchdelay = switchdelay;
    }

    public String getRecvportdelay() {
        return recvportdelay;
    }

    public void setRecvportdelay(String recvportdelay) {
        this.recvportdelay = recvportdelay;
    }

    public String getRecvappdelay() {
        return recvappdelay;
    }

    public void setRecvappdelay(String recvappdelay) {
        this.recvappdelay = recvappdelay;
    }

}
