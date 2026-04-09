package com.shforegoer.sim.model.PO;

public class VlanGroupMapConfigPO extends BaseModel {
    /**
     * MAC组编号
     */
    Integer groupId;
    /**
     * VLAN ID
     */
    Integer vlanId;
    /**
     * 所属硬件（交换机）ID
     */
    Integer hardwareId;

    /**
     * Constructor
     */
    public VlanGroupMapConfigPO() {
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getVlanId() {
        return vlanId;
    }

    public void setVlanId(Integer vlanId) {
        this.vlanId = vlanId;
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }
}
