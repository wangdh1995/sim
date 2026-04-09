package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.MirrorConfigPO;

public class MirroringDO extends BaseDO {
    Integer groupId;
    /**
     * 镜像组类型
     * 枚举：
     * 1—Local
     * 2—Remote-source
     * 3—Remote-destination
     */
    Integer groupType;
    Integer monitorId;
    Integer monitorPort;
    Integer sourceId;
    Integer sourcePortId;
    /**
     * 源端口的方向
     * 枚举：
     * 1—Inbound.
     * 2—Outbound.
     * 3—Both.
     */
    Integer sourcePortDirection;
    Integer sourcePortVlanId;

    public MirroringDO() {
    }

    public MirroringDO(MirrorConfigPO mirrorConfigPO) {
        this.groupId = mirrorConfigPO.getGroupId();
        this.groupType = mirrorConfigPO.getGroupType();
        this.monitorId = mirrorConfigPO.getMonitorId();
        this.monitorPort = mirrorConfigPO.getMonitorPort();
        this.sourceId = mirrorConfigPO.getSourceId();
        this.sourcePortId = mirrorConfigPO.getSourcePortId();
        this.sourcePortDirection = mirrorConfigPO.getSourcePortDirection();
        this.sourcePortVlanId = mirrorConfigPO.getSourcePortVlanId();
    }

    public Integer getGroupId() {
        return groupId;
    }

    public Integer getGroupType() {
        return groupType;
    }

    public Integer getMonitorId() {
        return monitorId;
    }

    public Integer getMonitorPort() {
        return monitorPort;
    }

    public Integer getSourceId() {
        return sourceId;
    }

    public Integer getSourcePortId() {
        return sourcePortId;
    }

    public Integer getSourcePortDirection() {
        return sourcePortDirection;
    }

    public Integer getSourcePortVlanId() {
        return sourcePortVlanId;
    }
}
