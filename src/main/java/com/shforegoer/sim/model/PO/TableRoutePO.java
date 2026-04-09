package com.shforegoer.sim.model.PO;

public class TableRoutePO extends BaseModel {
    /**
     * 设备名称
     */
    String hwName;
    /**
     * 目标 IP 地址
     */
    String destIP;
    /**
     * IP 掩码
     */
    String mask;
    /**
     * 下一跳 IP 地址
     */
    String nextHop;
    /**
     * 度量
     */
    Integer metric;
    /**
     * 协议类型
     */
    String protocol;
    /**
     * 仿真执行ID
     */
    Integer exeId;

    public TableRoutePO() {
    }

    public TableRoutePO(Integer id, String hwName, String destIP, String mask, String nextHop, Integer metric, String protocol, Integer exeId) {
        setId(id);
        this.hwName = hwName;
        this.destIP = destIP;
        this.mask = mask;
        this.nextHop = nextHop;
        this.metric = metric;
        this.protocol = protocol;
        this.exeId = exeId;
    }

    public String getHwName() {
        return hwName;
    }

    public void setHwName(String hwName) {
        this.hwName = hwName;
    }

    public String getDestIP() {
        return destIP;
    }

    public void setDestIP(String destIP) {
        this.destIP = destIP;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public String getNextHop() {
        return nextHop;
    }

    public void setNextHop(String nextHop) {
        this.nextHop = nextHop;
    }

    public Integer getMetric() {
        return metric;
    }

    public void setMetric(Integer metric) {
        this.metric = metric;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
