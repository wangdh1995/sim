package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.AclConfigPO;

public class AclRuleDO extends BaseDO {
    Integer groupId;
    Integer ruleId;
    String aclType;
    String action;
    String protocolType;
    Integer srcAny;
    Integer dstAny;
    String srcIpAddr;
    String dstIpAddr;
    String srcIpWildcard;
    String dstIpWildcard;
    Integer srcPort;
    Integer dstPort;
    String srcMacAddress;
    String dstMacAddress;
    String srcMacMask;
    String dstMacMask;
    String vlanId;

    public AclRuleDO() {
    }

    public AclRuleDO(AclConfigPO aclConfigPO) {
        this.groupId = aclConfigPO.getGroupId();
        this.ruleId = aclConfigPO.getRuleId();
        this.aclType = aclConfigPO.getAclType();
        this.action = aclConfigPO.getAction();
        this.protocolType = aclConfigPO.getProtocolType();
        this.srcAny = aclConfigPO.getSrcAny();
        this.dstAny = aclConfigPO.getDstAny();
        this.srcIpAddr = aclConfigPO.getSrcIpAddr();
        this.dstIpAddr = aclConfigPO.getDstIpAddr();
        this.srcIpWildcard = aclConfigPO.getSrcIpWildcard();
        this.dstIpWildcard = aclConfigPO.getDstIpWildcard();
        this.srcPort = aclConfigPO.getSrcPort();
        this.dstPort = aclConfigPO.getDstPort();
        this.srcMacAddress = aclConfigPO.getSrcMacAddress();
        this.dstMacAddress = aclConfigPO.getDstMacAddress();
        this.srcMacMask = aclConfigPO.getSrcMacMask();
        this.dstMacMask = aclConfigPO.getDstMacMask();
        this.vlanId = aclConfigPO.getVlanId();
    }

    public Integer getGroupId() {
        return groupId;
    }

    public Integer getRuleId() {
        return ruleId;
    }

    public String getAclType() {
        return aclType;
    }

    public String getAction() {
        return action;
    }

    public String getProtocolType() {
        return protocolType;
    }

    public Integer getSrcAny() {
        return srcAny;
    }

    public Integer getDstAny() {
        return dstAny;
    }

    public String getSrcIpAddr() {
        return srcIpAddr;
    }

    public String getDstIpAddr() {
        return dstIpAddr;
    }

    public String getSrcIpWildcard() {
        return srcIpWildcard;
    }

    public String getDstIpWildcard() {
        return dstIpWildcard;
    }

    public Integer getSrcPort() {
        return srcPort;
    }

    public Integer getDstPort() {
        return dstPort;
    }

    public String getSrcMacAddress() {
        return srcMacAddress;
    }

    public String getDstMacAddress() {
        return dstMacAddress;
    }

    public String getSrcMacMask() {
        return srcMacMask;
    }

    public String getDstMacMask() {
        return dstMacMask;
    }

    public String getVlanId() {
        return vlanId;
    }
}
