package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.MessagePO;

public class DestPortDO extends BaseDO {
    String name;
    String destApp;
    String destEsName;
    Integer destCpu;
    Integer destCore;
    Integer destPartition;
    String destPortId;
    String destQpn;
    String destIp;
    String destMac;
    Integer refreshPeriod;

    public DestPortDO(MessagePO msgPO) {
        this.destApp = msgPO.getDestApp();
        this.destEsName = msgPO.getDestESName();
        this.destCpu = msgPO.getDestCpu();
        this.destCore = msgPO.getDestCore();
        this.destPartition = msgPO.getDestPartition();
        this.destPortId = msgPO.getDestPort();
        this.destQpn = msgPO.getDestQpn();
        this.destIp = msgPO.getDestIp();
        this.destMac = msgPO.getDestMac();
        this.refreshPeriod = msgPO.getPeriod();
    }

    public String getName() {
        return name;
    }

    public String getDestApp() {
        return destApp;
    }

    public String getDestEsName() {
        return destEsName;
    }

    public Integer getDestCpu() {
        return destCpu;
    }

    public Integer getDestCore() {
        return destCore;
    }

    public Integer getDestPartition() {
        return destPartition;
    }

    public String getDestPortId() {
        return destPortId;
    }

    public String getDestQpn() {
        return destQpn;
    }

    public String getDestIp() {
        return destIp;
    }

    public String getDestMac() {
        return destMac;
    }

    public Integer getRefreshPeriod() {
        return refreshPeriod;
    }
}
