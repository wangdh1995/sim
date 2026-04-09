package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.HardwarePortPO;

public class PhysPortDO extends BaseDO {
    Integer portIndex;
    String name;
    String network;
    String speed;
    String medium;
    String linkedHwName;
    String linkedHwPort;
    String mac;
    String state;
    String aclGroupList;
    String pvid;
    String trunkMode;
    Integer lfc;
    String pfc;
    String pfcType;
    Float lfcThh;
    Float lfcThl;
    Float pfcThh0;
    Float pfcThl0;
    Float pfcThh1;
    Float pfcThl1;
    Float pfcThh2;
    Float pfcThl2;
    Float pfcThh3;
    Float pfcThl3;
    Integer ecn;
    Float ecnThh;
    Float ecnThl;
    String ptpMode;
    Integer ptpPeriod;
    Float ptpAccuracy;

    public PhysPortDO() {
    }

    public PhysPortDO(HardwarePortPO hdPortPO) {
        this.portIndex = hdPortPO.getPortIndex();
        this.name = hdPortPO.getName();
        this.speed = hdPortPO.getSpeed();
        this.medium = hdPortPO.getMedium();
        this.linkedHwName = hdPortPO.getLinkedHwName();
        this.linkedHwPort = hdPortPO.getLinkedHwPort();
        this.mac = hdPortPO.getMac();
        this.state = hdPortPO.getState();
        this.aclGroupList = hdPortPO.getAclGroupList();
        this.pvid = hdPortPO.getPvid();
        this.trunkMode = hdPortPO.getTrunkMode();
        this.lfc = hdPortPO.getLfc();
        this.pfc = int2BinStr(hdPortPO.getPfc());
        this.pfcType = hdPortPO.getPfcType();
        this.lfcThh = hdPortPO.getLfcThh();
        this.lfcThl = hdPortPO.getLfcThl();
        this.pfcThh0 = hdPortPO.getPfcThh0();
        this.pfcThl0 = hdPortPO.getPfcThl0();
        this.pfcThh1 = hdPortPO.getPfcThh1();
        this.pfcThl1 = hdPortPO.getPfcThl1();
        this.pfcThh2 = hdPortPO.getPfcThh2();
        this.pfcThl2 = hdPortPO.getPfcThl2();
        this.pfcThh3 = hdPortPO.getPfcThh3();
        this.pfcThl3 = hdPortPO.getPfcThl3();
        this.ecn = hdPortPO.getEcn();
        this.ecnThh = hdPortPO.getEcnThh();
        this.ecnThl = hdPortPO.getEcnThl();
        this.ptpMode = hdPortPO.getPtpMode();
        this.ptpPeriod = hdPortPO.getPeriod();
        this.ptpAccuracy = hdPortPO.getAccuracy();
    }

    String int2BinStr(Integer pfc) {
        String str = Integer.toBinaryString(pfc);
        if (str.length() < 4) {
            for (int i=0, size=4-str.length(); i<size; i++) {
                str = "0" + str;
            }
        }
        return str;
    }

    public Integer getPortIndex() {
        return portIndex;
    }

    public void setPortIndex(Integer portIndex) {
        this.portIndex = portIndex;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNetwork() {
        return network;
    }

    public void setNetwork(String network) {
        this.network = network;
    }

    public String getSpeed() {
        return speed;
    }

    public String getMedium() {
        return medium;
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

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getState() {
        return state;
    }

    public String getAclGroupList() {
        return aclGroupList;
    }

    public String getPvid() {
        return pvid;
    }

    public String getTrunkMode() {
        return trunkMode;
    }

    public Integer getLfc() {
        return lfc;
    }

    public String getPfc() {
        return pfc;
    }

    public String getPfcType() {
        return pfcType;
    }

    public Float getLfcThh() {
        return lfcThh;
    }

    public Float getLfcThl() {
        return lfcThl;
    }

    public Float getPfcThh0() {
        return pfcThh0;
    }

    public Float getPfcThl0() {
        return pfcThl0;
    }

    public Float getPfcThh1() {
        return pfcThh1;
    }

    public Float getPfcThl1() {
        return pfcThl1;
    }

    public Float getPfcThh2() {
        return pfcThh2;
    }

    public Float getPfcThl2() {
        return pfcThl2;
    }

    public Float getPfcThh3() {
        return pfcThh3;
    }

    public Float getPfcThl3() {
        return pfcThl3;
    }

    public Integer getEcn() {
        return ecn;
    }

    public Float getEcnThh() {
        return ecnThh;
    }

    public Float getEcnThl() {
        return ecnThl;
    }

    public String getPtpMode() {
        return ptpMode;
    }

    public Integer getPtpPeriod() {
        return ptpPeriod;
    }

    public Float getPtpAccuracy() {
        return ptpAccuracy;
    }
}
