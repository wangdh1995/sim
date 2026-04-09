package com.shforegoer.sim.model.PO;

public class SimBacklogPO extends BaseModel {
    /**
     * 仿真时刻，精确到小数点后9位
     */
    double time;
    /**
     * 日志类型，INFO、DISCARD
     */
    String logType;
    /**
     * BaseModel.type: 设备类型
     * BaseModel.name：设备名称
     */
    /**
     * 设备端口号
     */
    Integer port;
    /**
     * 收发类型：send、recv
     */
    String direction;
    /**
     * 队列积压长度
     */
    Integer length;
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    public SimBacklogPO() {
    }

    public SimBacklogPO(double time, String logType, String type, String name, Integer port,
                        String direction, Integer length) {
        super(name, type);
        this.time = time;
        this.logType = logType;
        this.port = port;
        this.direction = direction;
        this.length = length;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
