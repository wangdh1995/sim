package com.shforegoer.sim.model.PO;

public class SimMessagePO extends BaseModel {
    /**
     * 设备名称
     */
    String hardware;
    /**
     * 所属CPU
     */
    Integer cpu;
    /**
     * 所属核
     */
    Integer core;
    /**
     * 所属分区
     */
    Integer partition;
    /**
     * IP地址
     */
    String ip;
    /**
     * 端口号
     */
    Integer port;
    /**
     * 应用名称
     */
    String application;
    /**
     * 消息名称
     */
    String message;
    /**
     * 消息长度
     */
    Integer msgsize;
    /**
     * 消息类型
     */
    String msgtype;
    /**
     * 消息周期
     */
    Integer period;
    /**
     * 消息优先级
     */
    Integer priority;
    /**
     * 方向
     */
    String direction;
    /**
     * 目标应用
     */
    String destapp;
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    public SimMessagePO() {
    }

    public SimMessagePO(Integer id, String hardware, Integer cpu, Integer core, Integer partition,
                        String ip, Integer port, String application, String message, Integer msgsize,
                        String msgtype, Integer period, Integer priority, String direction, String destapp, Integer exeId) {
        super.setId(id);
        this.hardware = hardware;
        this.cpu = cpu;
        this.core = core;
        this.partition = partition;
        this.ip = ip;
        this.port = port;
        this.application = application;
        this.message = message;
        this.msgsize = msgsize;
        this.msgtype = msgtype;
        this.period = period;
        this.priority = priority;
        this.direction = direction;
        this.destapp = destapp;
        this.exeId = exeId;
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public Integer getCpu() {
        return cpu;
    }

    public void setCpu(Integer cpu) {
        this.cpu = cpu;
    }

    public Integer getCore() {
        return core;
    }

    public void setCore(Integer core) {
        this.core = core;
    }

    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getMsgsize() {
        return msgsize;
    }

    public void setMsgsize(Integer msgsize) {
        this.msgsize = msgsize;
    }

    public String getMsgtype() {
        return msgtype;
    }

    public void setMsgtype(String msgtype) {
        this.msgtype = msgtype;
    }

    public Integer getPeriod() {
        return period;
    }

    public void setPeriod(Integer period) {
        this.period = period;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getDestapp() {
        return destapp;
    }

    public void setDestapp(String destapp) {
        this.destapp = destapp;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
