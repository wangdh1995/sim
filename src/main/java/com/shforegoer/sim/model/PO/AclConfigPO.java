package com.shforegoer.sim.model.PO;

public class AclConfigPO extends BaseModel {
    /**
     * ACL类型：Basic、Advance、Link
     */
    String aclType;
    /**
     * ACL 控制组ID
     */
    Integer groupId;
    /**
     * 规则 ID
     */
    Integer ruleId;
    /**
     * 所属硬件（交换机）ID
     */
    Integer hardwareId;
    /**
     * 动作：Permit、Deny、Mirror、Redirect...
     */
    String action;
    /**
     * 协议类型：all, icmp, tcp, udp, rdma, gre, igmp, ospf
     */
    String protocolType;
    /**
     * 任意源IP：0-否，1-是
     */
    Integer srcAny;
    /**
     * 任意目的IP：0-否，1-是
     */
    Integer dstAny;
    /**
     * 源IP地址
     */
    String srcIpAddr;
    /**
     * 目的IP地址
     */
    String dstIpAddr;
    /**
     * 源IP地址掩码
     */
    String srcIpWildcard;
    /**
     * 目的IP地址掩码
     */
    String dstIpWildcard;
    /**
     * 源端口号
     */
    Integer srcPort;
    /**
     * 目的端口号
     */
    Integer dstPort;
    /**
     * 源MAC地址
     */
    String srcMacAddress;
    /**
     * 目的MAC地址
     */
    String dstMacAddress;
    /**
     * 源MAC地址掩码
     */
    String srcMacMask;
    /**
     * 目的MAC地址掩码
     */
    String dstMacMask;
    /**
     * VLAN ID
     */
    String vlanId;
    /**
     * Constructor
     */
    public AclConfigPO() {
    }

    public String getAclType() {
        return aclType;
    }

    public void setAclType(String aclType) {
        this.aclType = aclType;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getRuleId() {
        return ruleId;
    }

    public void setRuleId(Integer ruleId) {
        this.ruleId = ruleId;
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getProtocolType() {
        return protocolType;
    }

    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    public Integer getSrcAny() {
        return srcAny;
    }

    public void setSrcAny(Integer srcAny) {
        this.srcAny = srcAny;
    }

    public Integer getDstAny() {
        return dstAny;
    }

    public void setDstAny(Integer dstAny) {
        this.dstAny = dstAny;
    }

    public String getSrcIpAddr() {
        return srcIpAddr;
    }

    public void setSrcIpAddr(String srcIpAddr) {
        this.srcIpAddr = srcIpAddr;
    }

    public String getDstIpAddr() {
        return dstIpAddr;
    }

    public void setDstIpAddr(String dstIpAddr) {
        this.dstIpAddr = dstIpAddr;
    }

    public String getSrcIpWildcard() {
        return srcIpWildcard;
    }

    public void setSrcIpWildcard(String srcIpWildcard) {
        this.srcIpWildcard = srcIpWildcard;
    }

    public String getDstIpWildcard() {
        return dstIpWildcard;
    }

    public void setDstIpWildcard(String dstIpWildcard) {
        this.dstIpWildcard = dstIpWildcard;
    }

    public Integer getSrcPort() {
        return srcPort;
    }

    public void setSrcPort(Integer srcPort) {
        this.srcPort = srcPort;
    }

    public Integer getDstPort() {
        return dstPort;
    }

    public void setDstPort(Integer dstPort) {
        this.dstPort = dstPort;
    }

    public String getSrcMacAddress() {
        return srcMacAddress;
    }

    public void setSrcMacAddress(String srcMacAddress) {
        this.srcMacAddress = srcMacAddress;
    }

    public String getDstMacAddress() {
        return dstMacAddress;
    }

    public void setDstMacAddress(String dstMacAddress) {
        this.dstMacAddress = dstMacAddress;
    }

    public String getSrcMacMask() {
        return srcMacMask;
    }

    public void setSrcMacMask(String srcMacMask) {
        this.srcMacMask = srcMacMask;
    }

    public String getDstMacMask() {
        return dstMacMask;
    }

    public void setDstMacMask(String dstMacMask) {
        this.dstMacMask = dstMacMask;
    }

    public String getVlanId() {
        return vlanId;
    }

    public void setVlanId(String vlanId) {
        this.vlanId = vlanId;
    }
}
