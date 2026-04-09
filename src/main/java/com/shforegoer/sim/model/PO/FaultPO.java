package com.shforegoer.sim.model.PO;

public class FaultPO extends BaseModel {
    /**
     * 设备名称
     */
    String hardware;
    /**
     * 注入开始时间
     */
    String startTime;
    /**
     * 状态：ON，OFF
     */
    String status;

    public FaultPO() {
    }

    public FaultPO(String name, String type, String hardware, String startTime, String status) {
        super.setName(name);
        super.setType(type);
        this.startTime = startTime;
        this.hardware = hardware;
        this.status = status;
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
