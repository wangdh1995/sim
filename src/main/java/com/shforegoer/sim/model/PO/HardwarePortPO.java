package com.shforegoer.sim.model.PO;

public class HardwarePortPO extends BaseModel {
    /**
     * 端口序号（PortID）
     */
    Integer portIndex;
    /**
     * 支持速率，单位Mbps
     */
    String speed;
    /**
     * 介质：COPPER...
     */
    String medium;
    /**
     * 连接硬件设备名称
     */
    String linkedHwName;
    /**
     * 连接硬件设备端口名称
     */
    String linkedHwPort;
    /**
     * 连接类型：AswPhysPort、AesPhysPort
     */
    String linkType;
    /**
     * MAC 地址
     */
    String mac;
    /**
     * 端口状态：OFF-无效，ON-有效
     */
    String state;
    /**
     * ACL 规则控制列表
     */
    String aclGroupList;
    /**
     * VLAN ID
     */
    String pvid;
    /**
     * 端口Trunk模式，ON=开启,OFF=关闭
     */
    String trunkMode;
    /**
     * link flow control 基于端口的流控状态：0-关闭，1-开启
     */
    Integer lfc;
    /**
     * priority flow control 基于优先级的流控状态：
     * 0000~1111 表示4个优先级的流控开关状态，Int值从0至15
     */
    Integer pfc;
    /**
     * priority flow control 类型
     * VLAN-Based=基于VLAN的802.1p优先级映射
     * DSCP-Based=基于DSCP优先级映射
     */
    String pfcType;
    /**
     * LFC流控阈值上限
     */
    Float lfcThh;
    /**
     * LFC流控阈值下限
     */
    Float lfcThl;
    /**
     * PFC 优先级0流控阈值上限
     */
    Float pfcThh0;
    /**
     * PFC 优先级0流控阈值下限
     */
    Float pfcThl0;
    /**
     * PFC 优先级1流控阈值上限
     */
    Float pfcThh1;
    /**
     * PFC 优先级1流控阈值下限
     */
    Float pfcThl1;
    /**
     * PFC 优先级2流控阈值上限
     */
    Float pfcThh2;
    /**
     * PFC 优先级2流控阈值下限
     */
    Float pfcThl2;
    /**
     * PFC 优先级3流控阈值上限
     */
    Float pfcThh3;
    /**
     * PFC 优先级3流控阈值下限
     */
    Float pfcThl3;
    /**
     * ECN 状态：0-关闭，1-开启
     */
    Integer ecn;
    /**
     * ECN 流控阈值上限
     */
    Float ecnThh;
    /**
     * ECN 流控阈值下限
     */
    Float ecnThl;
    /**
     * PTP 模式：Master/Slave
     */
    String ptpMode;
    /**
     * PTP同步周期：单位ms
     */
    Integer period;
    /**
     * PTP同步精度：单位ms
     */
    Float accuracy;
    /**
     * 交换机五级调度队列深度
     */
    Integer prioQueue1Depth;
    Integer prioQueue2Depth;
    Integer prioQueue3Depth;
    Integer prioQueue4Depth;
    Integer prioQueue5Depth;
    /**
     * 所属硬件设备ID，外键
     */
    Integer hardwareId;
    /**
     * Constructor
     */
    public HardwarePortPO() {
    }

    public Integer getPortIndex() {
        return portIndex;
    }

    public void setPortIndex(Integer portIndex) {
        this.portIndex = portIndex;
    }

    public String getSpeed() {
        return speed;
    }

    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public String getMedium() {
        return medium;
    }

    public void setMedium(String medium) {
        this.medium = medium;
    }

    public String getLinkedHwName() {
        return linkedHwName;
    }

    public void setLinkedHwName(String linkedHwName) {
        this.linkedHwName = linkedHwName;
    }

    public String getLinkedHwPort() {
        return linkedHwPort;
    }

    public void setLinkedHwPort(String linkedHwPort) {
        this.linkedHwPort = linkedHwPort;
    }

    public String getLinkType() {
        return linkType;
    }

    public void setLinkType(String linkType) {
        this.linkType = linkType;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getAclGroupList() {
        return aclGroupList;
    }

    public void setAclGroupList(String aclGroupList) {
        this.aclGroupList = aclGroupList;
    }

    public String getPvid() {
        return pvid;
    }

    public void setPvid(String pvid) {
        this.pvid = pvid;
    }

    public String getTrunkMode() {
        return trunkMode;
    }

    public void setTrunkMode(String trunkMode) {
        this.trunkMode = trunkMode;
    }

    public Integer getLfc() {
        return lfc;
    }

    public void setLfc(Integer lfc) {
        this.lfc = lfc;
    }

    public Integer getPfc() {
        return pfc;
    }

    public void setPfc(Integer pfc) {
        this.pfc = pfc;
    }

    public String getPfcType() {
        return pfcType;
    }

    public void setPfcType(String pfcType) {
        this.pfcType = pfcType;
    }

    public Float getLfcThh() {
        return lfcThh;
    }

    public void setLfcThh(Float lfcThh) {
        this.lfcThh = lfcThh;
    }

    public Float getLfcThl() {
        return lfcThl;
    }

    public void setLfcThl(Float lfcThl) {
        this.lfcThl = lfcThl;
    }

    public Float getPfcThh0() {
        return pfcThh0;
    }

    public void setPfcThh0(Float pfcThh0) {
        this.pfcThh0 = pfcThh0;
    }

    public Float getPfcThl0() {
        return pfcThl0;
    }

    public void setPfcThl0(Float pfcThl0) {
        this.pfcThl0 = pfcThl0;
    }

    public Float getPfcThh1() {
        return pfcThh1;
    }

    public void setPfcThh1(Float pfcThh1) {
        this.pfcThh1 = pfcThh1;
    }

    public Float getPfcThl1() {
        return pfcThl1;
    }

    public void setPfcThl1(Float pfcThl1) {
        this.pfcThl1 = pfcThl1;
    }

    public Float getPfcThh2() {
        return pfcThh2;
    }

    public void setPfcThh2(Float pfcThh2) {
        this.pfcThh2 = pfcThh2;
    }

    public Float getPfcThl2() {
        return pfcThl2;
    }

    public void setPfcThl2(Float pfcThl2) {
        this.pfcThl2 = pfcThl2;
    }

    public Float getPfcThh3() {
        return pfcThh3;
    }

    public void setPfcThh3(Float pfcThh3) {
        this.pfcThh3 = pfcThh3;
    }

    public Float getPfcThl3() {
        return pfcThl3;
    }

    public void setPfcThl3(Float pfcThl3) {
        this.pfcThl3 = pfcThl3;
    }

    public Integer getEcn() {
        return ecn;
    }

    public void setEcn(Integer ecn) {
        this.ecn = ecn;
    }

    public Float getEcnThh() {
        return ecnThh;
    }

    public void setEcnThh(Float ecnThh) {
        this.ecnThh = ecnThh;
    }

    public Float getEcnThl() {
        return ecnThl;
    }

    public void setEcnThl(Float ecnThl) {
        this.ecnThl = ecnThl;
    }

    public String getPtpMode() {
        return ptpMode;
    }

    public void setPtpMode(String ptpMode) {
        this.ptpMode = ptpMode;
    }

    public Integer getPeriod() {
        return period;
    }

    public void setPeriod(Integer period) {
        this.period = period;
    }

    public Float getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(Float accuracy) {
        this.accuracy = accuracy;
    }

    public Integer getPrioQueue1Depth() {
        return prioQueue1Depth;
    }

    public void setPrioQueue1Depth(Integer prioQueue1Depth) {
        this.prioQueue1Depth = prioQueue1Depth;
    }

    public Integer getPrioQueue2Depth() {
        return prioQueue2Depth;
    }

    public void setPrioQueue2Depth(Integer prioQueue2Depth) {
        this.prioQueue2Depth = prioQueue2Depth;
    }

    public Integer getPrioQueue3Depth() {
        return prioQueue3Depth;
    }

    public void setPrioQueue3Depth(Integer prioQueue3Depth) {
        this.prioQueue3Depth = prioQueue3Depth;
    }

    public Integer getPrioQueue4Depth() {
        return prioQueue4Depth;
    }

    public void setPrioQueue4Depth(Integer prioQueue4Depth) {
        this.prioQueue4Depth = prioQueue4Depth;
    }

    public Integer getPrioQueue5Depth() {
        return prioQueue5Depth;
    }

    public void setPrioQueue5Depth(Integer prioQueue5Depth) {
        this.prioQueue5Depth = prioQueue5Depth;
    }

    public Integer getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(Integer hardwareId) {
        this.hardwareId = hardwareId;
    }
}
