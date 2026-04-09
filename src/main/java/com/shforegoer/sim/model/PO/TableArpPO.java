package com.shforegoer.sim.model.PO;

public class TableArpPO extends BaseModel {
    /**
     * 设备名称
     */
    String hwName;
    /**
     * IP 地址
     */
    String ip;
    /**
     * MAC地址
     */
    String phyAddr;
    /**
     * 有效时长
     */
    Integer age;
    /**
     * 仿真执行ID
     */
    Integer exeId;

    public TableArpPO() {
    }

    public TableArpPO(Integer id, String hwName, String ip, String phyAddr, Integer age, Integer exeId) {
        setId(id);
        this.hwName = hwName;
        this.ip = ip;
        this.phyAddr = phyAddr;
        this.age = age;
        this.exeId = exeId;
    }

    public String getHwName() {
        return hwName;
    }

    public void setHwName(String hwName) {
        this.hwName = hwName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getPhyAddr() {
        return phyAddr;
    }

    public void setPhyAddr(String phyAddr) {
        this.phyAddr = phyAddr;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
