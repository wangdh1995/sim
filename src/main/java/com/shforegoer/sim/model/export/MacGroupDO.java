package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.VlanMacGroupConfigPO;

public class MacGroupDO extends BaseDO {
    Integer groupId;
    String mac;
    Integer prefixMask;

    public MacGroupDO() {
    }

    public MacGroupDO(VlanMacGroupConfigPO macGroupPO) {
        this.groupId = macGroupPO.getGroupId();
        this.mac = macGroupPO.getMac();
        this.prefixMask = macGroupPO.getPrefixMask();
    }

    public Integer getGroupId() {
        return groupId;
    }

    public String getMac() {
        return mac;
    }

    public Integer getPrefixMask() {
        return prefixMask;
    }
}
