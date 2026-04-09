package com.shforegoer.sim.model.PO;

public class VlanConfigPO extends BaseModel {
    /**
     * VLAN ID
     */
    Integer vlanId;
    /**
     * VLAN 名称
     */
    String vlanName;
    /**
     * VLAN 状态：OFF-无效，ON-有效
     */
    String state;
    /**
     * MTU，最大传输单元
     */
    Integer mtu;
    /**
     * 所属硬件（交换机）ID
     */
    Integer hardwareId;

    /**
     * Constructor
     */
    public VlanConfigPO() {
    }

    public VlanConfigPO(Integer id, Integer vlanId, String vlanName, String state, Integer mtu, Integer hardwareId) {
        this.setId(id);
        this.vlanId = vlanId;
        this.vlanName = vlanName;
        this.state = state;
        this.mtu = mtu;
        this.hardwareId = hardwareId;
    }

    public Integer getVlanId() {
        return vlanId;
    }

    public void setVlanId(Integer vlanId) {
        this.vlanId = vlanId;
    }

    public String getVlanName() {
        return vlanName;
    }

    public void setVlanName(String vlanName) {
        this.vlanName = vlanName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Integer getMtu() {
        return mtu;
    }

    public void setMtu(Integer mtu) {
        this.mtu = mtu;
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }
}
