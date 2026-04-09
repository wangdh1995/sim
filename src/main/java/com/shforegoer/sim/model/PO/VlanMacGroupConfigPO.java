package com.shforegoer.sim.model.PO;

public class VlanMacGroupConfigPO extends BaseModel {
    /**
     * MAC组编号
     */
    Integer groupId;
    /**
     * MAC地址
     */
    String mac;
    /**
     * MAC掩码，匹配前缀的位数
     */
    Integer prefixMask;
    /**
     * 所属硬件（交换机）ID
     */
    Integer hardwareId;

    /**
     * Constructor
     */
    public VlanMacGroupConfigPO() {
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getPrefixMask() {
        return prefixMask;
    }

    public void setPrefixMask(Integer prefixMask) {
        this.prefixMask = prefixMask;
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }
}
