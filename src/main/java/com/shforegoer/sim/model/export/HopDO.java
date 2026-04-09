package com.shforegoer.sim.model.export;

public class HopDO extends BaseDO {
    private String egressPort;
    private String ingressPort;
    private String switchName;

    public HopDO() {
    }

    public HopDO(String egressPort, String ingressPort, String switchName) {
        this.egressPort = egressPort;
        this.ingressPort = ingressPort;
        this.switchName = switchName;
    }

    public String getEgressPort() {
        return egressPort;
    }

    public String getIngressPort() {
        return ingressPort;
    }

    public String getSwitchName() {
        return switchName;
    }
}
