package com.shforegoer.sim.model.export;

public class MacItemDO extends BaseDO {
    private String phyAddr;

    private String egressPort;

    private Integer vlanId;

    public MacItemDO() {
    }

    public MacItemDO(String phyAddr, String egressPort, Integer vlanId) {
        this.phyAddr = phyAddr;
        this.egressPort = egressPort;
        this.vlanId = vlanId;
    }

    public String getPhyAddr() {
        return phyAddr;
    }

    public String getEgressPort() {
        return egressPort;
    }

    public Integer getVlanId() {
        return vlanId;
    }
}
