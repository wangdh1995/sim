package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.ApplicationPO;

import java.util.List;

public class ApplicationDO extends BaseDO {
    String name;
    String hardware;
    String memorySize;
    Integer cpu;
    Integer core;
    Integer partitionId;
    String ipAddress;
    String macAddress;
    List<TxPortDO> txPortList;

    public ApplicationDO() {
    }

    public ApplicationDO(ApplicationPO appPO) {
        setGuid(appPO.getGuid());
        this.name = appPO.getName();
        this.hardware = appPO.getHardware();
        this.memorySize = appPO.getMemorySize();
        this.cpu = appPO.getCpu();
        this.core = appPO.getCore();
        this.partitionId = appPO.getPartitionId();
        this.ipAddress = appPO.getIpAddress();
        this.macAddress = appPO.getMacAddress();
    }

    public String getName() {
        return name;
    }

    public String getHardware() {
        return hardware;
    }

    public String getMemorySize() {
        return memorySize;
    }

    public Integer getCpu() {
        return cpu;
    }

    public Integer getCore() {
        return core;
    }

    public Integer getPartitionId() {
        return partitionId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public List<TxPortDO> getTxPortList() {
        return txPortList;
    }

    public void setTxPortList(List<TxPortDO> txPortList) {
        this.txPortList = txPortList;
    }
}
