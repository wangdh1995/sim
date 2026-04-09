package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.HardwarePO;

import java.util.List;
import java.util.Map;

public class SwitchDO extends BaseDO {
    String ata;
    String ipAddress;
    String name;
    String hwType;
    String aclEnable;
    Integer aclStartTime;
    Integer aclEndTime;
    String learnEnable;
    String vlanMode;
    List<PhysPortDO> portList;
    Map<Integer, List<AclRuleDO>> aclMap;
    List<MirroringDO> mirrorList;
    QosConfigDO qosConfig;
    List<VlanConfigDO> vlanConfig;
    Map<Integer, List<MacGroupDO>> macGroupMap;

    public SwitchDO() {
    }

    public SwitchDO(HardwarePO hdPO) {
        this.ata = hdPO.getAta();
        this.ipAddress = hdPO.getIpAddress();
        this.name = hdPO.getName();
        this.hwType = hdPO.getHwType();
        this.aclEnable = hdPO.getAclEnable();
        this.aclStartTime = hdPO.getAclStartTime();
        this.aclEndTime = hdPO.getAclEndTime();
        this.learnEnable = hdPO.getLearnEnable();
        this.vlanMode = hdPO.getVlanMode();
    }

    public String getAta() {
        return ata;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getName() {
        return name;
    }

    public String getHwType() {
        return hwType;
    }

    public String getAclEnable() {
        return aclEnable;
    }

    public Integer getAclStartTime() {
        return aclStartTime;
    }

    public Integer getAclEndTime() {
        return aclEndTime;
    }

    public String getLearnEnable() {
        return learnEnable;
    }

    public String getVlanMode() {
        return vlanMode;
    }

    public List<PhysPortDO> getPortList() {
        return portList;
    }

    public void setPortList(List<PhysPortDO> portList) {
        this.portList = portList;
    }

    public Map<Integer, List<AclRuleDO>> getAclMap() {
        return aclMap;
    }

    public void setAclMap(Map<Integer, List<AclRuleDO>> aclMap) {
        this.aclMap = aclMap;
    }

    public List<MirroringDO> getMirrorList() {
        return mirrorList;
    }

    public void setMirrorList(List<MirroringDO> mirrorList) {
        this.mirrorList = mirrorList;
    }

    public QosConfigDO getQosConfig() {
        return qosConfig;
    }

    public void setQosConfig(QosConfigDO qosConfig) {
        this.qosConfig = qosConfig;
    }

    public List<VlanConfigDO> getVlanConfig() {
        return vlanConfig;
    }

    public void setVlanConfig(List<VlanConfigDO> vlanConfig) {
        this.vlanConfig = vlanConfig;
    }

    public Map<Integer, List<MacGroupDO>> getMacGroupMap() {
        return macGroupMap;
    }

    public void setMacGroupMap(Map<Integer, List<MacGroupDO>> macGroupMap) {
        this.macGroupMap = macGroupMap;
    }
}
