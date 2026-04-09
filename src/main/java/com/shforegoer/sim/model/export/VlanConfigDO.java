package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.VlanConfigPO;
import java.util.List;

public class VlanConfigDO extends BaseDO {
    Integer vlanId;
    String vlanName;
    String state;
    Integer mtu;
    String macGroupList;
    List<Integer> portList;

    public VlanConfigDO() {
    }

    public VlanConfigDO(VlanConfigPO vlanConfigPO) {
        this.vlanId = vlanConfigPO.getVlanId();
        this.vlanName = vlanConfigPO.getVlanName();
        this.state = vlanConfigPO.getState();
        this.mtu = vlanConfigPO.getMtu();
    }

    public Integer getVlanId() {
        return vlanId;
    }

    public String getVlanName() {
        return vlanName;
    }

    public String getState() {
        return state;
    }

    public Integer getMtu() {
        return mtu;
    }

    public String getMacGroupList() {
        return macGroupList;
    }

    public void setMacGroupList(String macGroupList) {
        this.macGroupList = macGroupList;
    }

    public List<Integer> getPortList() {
        return portList;
    }

    public void setPortList(List<Integer> portList) {
        this.portList = portList;
    }
}
