package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.HardwarePO;

import java.util.List;

public class EndSystemDO extends BaseDO {
    String ata;
    String name;
    String hwType;
    List<CpuInfoDO> cpuList;
    Integer pciePeriod;
    Integer pcieDepth;

    Integer maxSQwqe;
    Integer maxRQwqe;
    Integer maxCQwqe;

    Integer depth0;
    String maxbandwidth0;
    Integer depth1;
    String maxbandwidth1;
    Integer depth3;
    String maxbandwidth3;

    Integer congestDrop;
    Integer arbiterPrio;

    Integer mode;

    Integer lfc;
    String lfcthh;
    String lfcthl;
    String pfc;
    String pfcType;
    String pfcthh0;
    String pfcthl0;
    String pfcthh1;
    String pfcthl1;
    String pfcthh2;
    String pfcthl2;
    String pfcthh3;
    String pfcthl3;

    String ptpmode;     // Master/Slave
//    String ptpip;
//    Integer ptpport;
    Integer ptpperiod;      //单位ms
    Float ptpaccuracy;    //单位ms

    List<PhysPortDO> portList;

    public EndSystemDO() {
    }

    public EndSystemDO(HardwarePO hdPO) {
        this.ata = hdPO.getAta();
        this.name = hdPO.getName();
        this.hwType = hdPO.getHwType();
    }

    public String getAta() {
        return ata;
    }

    public String getName() {
        return name;
    }

    public String getHwType() {
        return hwType;
    }

    public List<CpuInfoDO> getCpuList() {
        return cpuList;
    }

    public Integer getPciePeriod() {
        return pciePeriod;
    }

    public void setPciePeriod(Integer pciePeriod) {
        this.pciePeriod = pciePeriod;
    }

    public Integer getPcieDepth() {
        return pcieDepth;
    }

    public void setPcieDepth(Integer pcieDepth) {
        this.pcieDepth = pcieDepth;
    }

    public Integer getMaxSQwqe() {
        return maxSQwqe;
    }

    public void setMaxSQwqe(Integer maxSQwqe) {
        this.maxSQwqe = maxSQwqe;
    }

    public Integer getMaxRQwqe() {
        return maxRQwqe;
    }

    public void setMaxRQwqe(Integer maxRQwqe) {
        this.maxRQwqe = maxRQwqe;
    }

    public Integer getMaxCQwqe() {
        return maxCQwqe;
    }

    public void setMaxCQwqe(Integer maxCQwqe) {
        this.maxCQwqe = maxCQwqe;
    }

    public Integer getDepth0() {
        return depth0;
    }

    public void setDepth0(Integer depth0) {
        this.depth0 = depth0;
    }

    public String getMaxbandwidth0() {
        return maxbandwidth0;
    }

    public void setMaxbandwidth0(String maxbandwidth0) {
        this.maxbandwidth0 = maxbandwidth0;
    }

    public Integer getDepth1() {
        return depth1;
    }

    public void setDepth1(Integer depth1) {
        this.depth1 = depth1;
    }

    public String getMaxbandwidth1() {
        return maxbandwidth1;
    }

    public void setMaxbandwidth1(String maxbandwidth1) {
        this.maxbandwidth1 = maxbandwidth1;
    }

    public Integer getDepth3() {
        return depth3;
    }

    public void setDepth3(Integer depth3) {
        this.depth3 = depth3;
    }

    public String getMaxbandwidth3() {
        return maxbandwidth3;
    }

    public void setMaxbandwidth3(String maxbandwidth3) {
        this.maxbandwidth3 = maxbandwidth3;
    }

    public Integer getCongestDrop() {
        return congestDrop;
    }

    public void setCongestDrop(Integer congestDrop) {
        this.congestDrop = congestDrop;
    }

    public Integer getArbiterPrio() {
        return arbiterPrio;
    }

    public void setArbiterPrio(Integer arbiterPrio) {
        this.arbiterPrio = arbiterPrio;
    }

    public Integer getMode() {
        return mode;
    }

    public void setMode(Integer mode) {
        this.mode = mode;
    }

    public Integer getLfc() {
        return lfc;
    }

    public void setLfc(Integer lfc) {
        this.lfc = lfc;
    }

    public String getLfcthh() {
        return lfcthh;
    }

    public void setLfcthh(String lfcthh) {
        this.lfcthh = lfcthh;
    }

    public String getLfcthl() {
        return lfcthl;
    }

    public void setLfcthl(String lfcthl) {
        this.lfcthl = lfcthl;
    }

    public String getPfc() {
        return pfc;
    }

    public void setPfc(String pfc) {
        this.pfc = pfc;
    }

    public String getPfcType() {
        return pfcType;
    }

    public void setPfcType(String pfcType) {
        this.pfcType = pfcType;
    }

    public String getPfcthh0() {
        return pfcthh0;
    }

    public void setPfcthh0(String pfcthh0) {
        this.pfcthh0 = pfcthh0;
    }

    public String getPfcthl0() {
        return pfcthl0;
    }

    public void setPfcthl0(String pfcthl0) {
        this.pfcthl0 = pfcthl0;
    }

    public String getPfcthh1() {
        return pfcthh1;
    }

    public void setPfcthh1(String pfcthh1) {
        this.pfcthh1 = pfcthh1;
    }

    public String getPfcthl1() {
        return pfcthl1;
    }

    public void setPfcthl1(String pfcthl1) {
        this.pfcthl1 = pfcthl1;
    }

    public String getPfcthh2() {
        return pfcthh2;
    }

    public void setPfcthh2(String pfcthh2) {
        this.pfcthh2 = pfcthh2;
    }

    public String getPfcthl2() {
        return pfcthl2;
    }

    public void setPfcthl2(String pfcthl2) {
        this.pfcthl2 = pfcthl2;
    }

    public String getPfcthh3() {
        return pfcthh3;
    }

    public void setPfcthh3(String pfcthh3) {
        this.pfcthh3 = pfcthh3;
    }

    public String getPfcthl3() {
        return pfcthl3;
    }

    public void setPfcthl3(String pfcthl3) {
        this.pfcthl3 = pfcthl3;
    }

    public String getPtpmode() {
        return ptpmode;
    }

    public void setPtpmode(String ptpmode) {
        this.ptpmode = ptpmode;
    }

    /*public String getPtpip() {
        return ptpip;
    }

    public void setPtpip(String ptpip) {
        this.ptpip = ptpip;
    }

    public Integer getPtpport() {
        return ptpport;
    }

    public void setPtpport(Integer ptpport) {
        this.ptpport = ptpport;
    }*/

    public Integer getPtpperiod() {
        return ptpperiod;
    }

    public void setPtpperiod(Integer ptpperiod) {
        this.ptpperiod = ptpperiod;
    }

    public Float getPtpaccuracy() {
        return ptpaccuracy;
    }

    public void setPtpaccuracy(Float ptpaccuracy) {
        this.ptpaccuracy = ptpaccuracy;
    }

    public void setCpuList(List<CpuInfoDO> cpuList) {
        this.cpuList = cpuList;
    }

    public List<PhysPortDO> getPortList() {
        return portList;
    }

    public void setPortList(List<PhysPortDO> portList) {
        this.portList = portList;
    }
}
