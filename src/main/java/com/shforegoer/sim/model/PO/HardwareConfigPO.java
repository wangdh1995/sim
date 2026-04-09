package com.shforegoer.sim.model.PO;

public class HardwareConfigPO extends BaseModel {
    /**
     * 设备ID
     */
    Integer hardwareId;
    /**
     * 设备名称
     */
    String hardwareName;
    /**
     * 配置参数名称
     */
    String param;
    /**
     * 配置参数值
     */
    String value;
    /**
     * 状态
     */
    Integer status;
    /**
     * 备注
     */
    String remark;

    public HardwareConfigPO() {
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }

    public String getHardwareName() {
        return hardwareName;
    }

    public void setHardwareName(String hardwareName) {
        this.hardwareName = hardwareName;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
