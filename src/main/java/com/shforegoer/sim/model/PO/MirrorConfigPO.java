package com.shforegoer.sim.model.PO;

public class MirrorConfigPO extends BaseModel {
    /**
     * 所属硬件（交换机）ID
     */
    Integer hardwareId;
    /**
     * 镜像组ID
     */
    Integer groupId;
    /**
     * 镜像组类型
     * 枚举：
     * 1—Local
     * 2—Remote-source
     * 3—Remote-destination
     */
    Integer groupType;
    /**
     * 监视ID号
     */
    Integer monitorId;
    /**
     * 监视端口编号
     */
    Integer monitorPort;
    /**
     * 镜像源ID
     */
    Integer sourceId;
    /**
     * 源端口号
     */
    Integer sourcePortId;
    /**
     * 源端口的方向
     * 枚举：
     * 1—Inbound.
     * 2—Outbound.
     * 3—Both.
     */
    Integer sourcePortDirection;
    /**
     * 源IP地址
     */
    Integer sourcePortVlanId;

    /**
     * Constructor
     */
    public MirrorConfigPO() {
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getGroupType() {
        return groupType;
    }

    public void setGroupType(Integer groupType) {
        this.groupType = groupType;
    }

    public Integer getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(Integer monitorId) {
        this.monitorId = monitorId;
    }

    public Integer getMonitorPort() {
        return monitorPort;
    }

    public void setMonitorPort(Integer monitorPort) {
        this.monitorPort = monitorPort;
    }

    public Integer getSourceId() {
        return sourceId;
    }

    public void setSourceId(Integer sourceId) {
        this.sourceId = sourceId;
    }

    public Integer getSourcePortId() {
        return sourcePortId;
    }

    public void setSourcePortId(Integer sourcePortId) {
        this.sourcePortId = sourcePortId;
    }

    public Integer getSourcePortDirection() {
        return sourcePortDirection;
    }

    public void setSourcePortDirection(Integer sourcePortDirection) {
        this.sourcePortDirection = sourcePortDirection;
    }

    public Integer getSourcePortVlanId() {
        return sourcePortVlanId;
    }

    public void setSourcePortVlanId(Integer sourcePortVlanId) {
        this.sourcePortVlanId = sourcePortVlanId;
    }
}
