package com.shforegoer.sim.model.PO;

public class HardwarePO extends BaseModel {
    /**
     * hwType: 硬件类型（GPM、Switch...）
     */
    String hwType;
    /**
     * ATA 章节
     */
    String ata;
    /**
     * CPU 数量
     */
    Integer cpuNum;
    /**
     * Core 数量
     */
    Integer cores;
    /**
     * 设备位置
     */
    String position;
    /**
     * IP 地址
     */
    String ipAddress;
    /**
     * ACL使能状态：OFF-无效，ON-有效
     */
    String aclEnable;
    /**
     * ACL生效起始时间
     */
    Integer aclStartTime;
    /**
     * ACL生效结束时间
     */
    Integer aclEndTime;
    /**
     * MAC映射表学习使能状态：OFF-关闭，ON-开启
     */
    String learnEnable;
    /**
     * VLAN模式：Port-Based-基于端口，Mac-Based-基于MAC
     */
    String vlanMode;
    /**
     * 设备状态：0-无效，1-有效
     */
    Integer status;
    /**
     * Constructor
     */
    public HardwarePO() {
    }

    public String getHwType() {
        return hwType;
    }

    public void setHwType(String hwType) {
        this.hwType = hwType;
    }

    public String getAta() {
        return ata;
    }

    public void setAta(String ata) {
        this.ata = ata;
    }

    public Integer getCpuNum() {
        return cpuNum;
    }

    public void setCpuNum(Integer cpuNum) {
        this.cpuNum = cpuNum;
    }

    public Integer getCores() {
        return cores;
    }

    public void setCores(Integer cores) {
        this.cores = cores;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getAclEnable() {
        return aclEnable;
    }

    public void setAclEnable(String aclEnable) {
        this.aclEnable = aclEnable;
    }

    public Integer getAclStartTime() {
        return aclStartTime;
    }

    public void setAclStartTime(Integer aclStartTime) {
        this.aclStartTime = aclStartTime;
    }

    public Integer getAclEndTime() {
        return aclEndTime;
    }

    public void setAclEndTime(Integer aclEndTime) {
        this.aclEndTime = aclEndTime;
    }

    public String getLearnEnable() {
        return learnEnable;
    }

    public void setLearnEnable(String learnEnable) {
        this.learnEnable = learnEnable;
    }

    public String getVlanMode() {
        return vlanMode;
    }

    public void setVlanMode(String vlanMode) {
        this.vlanMode = vlanMode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
