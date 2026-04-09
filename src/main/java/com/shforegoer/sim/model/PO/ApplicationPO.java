package com.shforegoer.sim.model.PO;

public class ApplicationPO extends BaseModel {
    /**
     * 硬件名称
     */
    String hardware;
    /**
     * 硬件类型（终端、交换机...）
     */
    String hdType;
    /**
     * 周期，单位毫秒
     */
    Integer period;
    /**
     * 分区ID
     */
    Integer partitionId;
    /**
     * 使用内存大小
     */
    String memorySize;
    /**
     * 所属CPU序号（0、1、2、3）
     */
    Integer cpu;
    /**
     * 所属CPU核序号（0、1、2、3）
     */
    Integer core;
    /**
     * 应用的 IP 地址
     */
    String ipAddress;
    /**
     * 应用的 MAC 地址
     */
    String macAddress;
    /**
     * Constructor
     */
    public ApplicationPO() {
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public String getHdType() {
        return hdType;
    }

    public void setHdType(String hdType) {
        this.hdType = hdType;
    }

    public Integer getPeriod() {
        return period;
    }

    public void setPeriod(Integer period) {
        this.period = period;
    }

    public Integer getPartitionId() {
        return partitionId;
    }

    public void setPartitionId(Integer partitionId) {
        this.partitionId = partitionId;
    }

    public String getMemorySize() {
        return memorySize;
    }

    public void setMemorySize(String memorySize) {
        this.memorySize = memorySize;
    }

    public Integer getCpu() {
        return cpu;
    }

    public void setCpu(Integer cpu) {
        this.cpu = cpu;
    }

    public Integer getCore() {
        return core;
    }

    public void setCore(Integer core) {
        this.core = core;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }
}
