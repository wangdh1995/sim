package com.shforegoer.sim.model.PO;

public class TableMacPO extends BaseModel {
    /**
     * 设备名称
     */
    String hwName;
    /**
     * MAC地址
     */
    String phyAddr;
    /**
     * 端口号
     */
    Integer port;
    /**
     * 所属VLAN
     */
    Integer vlanId;
    /**
     * 仿真执行ID
     */
    Integer exeId;

    public TableMacPO() {
    }

    public TableMacPO(Integer id, String hwName, String phyAddr, Integer port, Integer vlanId, Integer exeId) {
        setId(id);
        this.hwName = hwName;
        this.phyAddr = phyAddr;
        this.port = port;
        this.vlanId = vlanId;
        this.exeId = exeId;
    }

    public String getHwName() {
        return hwName;
    }

    public void setHwName(String hwName) {
        this.hwName = hwName;
    }

    public String getPhyAddr() {
        return phyAddr;
    }

    public void setPhyAddr(String phyAddr) {
        this.phyAddr = phyAddr;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public Integer getVlanId() {
        return vlanId;
    }

    public void setVlanId(Integer vlanId) {
        this.vlanId = vlanId;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
