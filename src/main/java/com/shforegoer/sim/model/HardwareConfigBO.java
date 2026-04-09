package com.shforegoer.sim.model;

public class HardwareConfigBO extends BaseEntity{

    private String maxsqwqe;
    private String maxrqwqe;
    private String maxcqwqe;

    private String depth0;
    private String maxbandwidth0;
    private String depth1;
    private String maxbandwidth1;
    private String depth3;
    private String maxbandwidth3;

    private String priority;

    private String congestdrop;
    private String arbiterprio;

    private String mode;

    private String lfc;
    private String lfcthh;
    private String lfcthl;
    private String pfc;
    private String pfctype;
    private String pfcthh0;
    private String pfcthl0;
    private String pfcthh1;
    private String pfcthl1;
    private String pfcthh2;
    private String pfcthl2;
    private String pfcthh3;
    private String pfcthl3;

    private String ptpmode;
//    private String ptpip;
//    private String ptpport;
    private String ptpperiod;
    private String ptpaccuracy;
    private String pcieperiod;
    private String pciedepth;

    public HardwareConfigBO() {
    }

    public String getMaxSQwqe() {
        return maxsqwqe;
    }

    public HardwareConfigBO setMaxSQwqe(String maxSQwqe) {
        this.maxsqwqe = maxSQwqe;
        return this;
    }

    public String getMaxRQwqe() {
        return maxrqwqe;
    }

    public HardwareConfigBO setMaxRQwqe(String maxRQwqe) {
        this.maxrqwqe = maxRQwqe;
        return this;
    }

    public String getMaxCQwqe() {
        return maxcqwqe;
    }

    public HardwareConfigBO setMaxCQwqe(String maxCQwqe) {
        this.maxcqwqe = maxCQwqe;
        return this;
    }

    public String getNicDepth0() {
        return depth0;
    }

    public HardwareConfigBO setNicDepth0(String nicDepth0) {
        this.depth0 = nicDepth0;
        return this;
    }

    public String getNicMaxbandwidth0() {
        return maxbandwidth0;
    }

    public HardwareConfigBO setNicMaxbandwidth0(String nicMaxbandwidth0) {
        this.maxbandwidth0 = nicMaxbandwidth0;
        return this;
    }

    public String getNicDepth1() {
        return depth1;
    }

    public HardwareConfigBO setNicDepth1(String nicDepth1) {
        this.depth1 = nicDepth1;
        return this;
    }

    public String getNicMaxbandwidth1() {
        return maxbandwidth1;
    }

    public HardwareConfigBO setNicMaxbandwidth1(String nicMaxbandwidth1) {
        this.maxbandwidth1 = nicMaxbandwidth1;
        return this;
    }

    public String getNicDepth3() {
        return depth3;
    }

    public HardwareConfigBO setNicDepth3(String nicDepth3) {
        this.depth3 = nicDepth3;
        return this;
    }

    public String getNicMaxbandwidth3() {
        return maxbandwidth3;
    }

    public HardwareConfigBO setNicMaxbandwidth3(String nicMaxbandwidth3) {
        this.maxbandwidth3 = nicMaxbandwidth3;
        return this;
    }

    public String getPriority() {
        return priority;
    }

    public HardwareConfigBO setPriority(String priority) {
        this.priority = priority;
        return this;
    }

    public String getSwCongestDrop() {
        return congestdrop;
    }

    public HardwareConfigBO setSwCongestDrop(String swCongestDrop) {
        this.congestdrop = swCongestDrop;
        return this;
    }

    public String getSwArbiterPrio() {
        return arbiterprio;
    }

    public HardwareConfigBO setSwArbiterPrio(String swArbiterPrio) {
        this.arbiterprio = swArbiterPrio;
        return this;
    }

    public String getBondStrategy() {
        return mode;
    }

    public HardwareConfigBO setBondStrategy(String bondStrategy) {
        this.mode = bondStrategy;
        return this;
    }

    public String getLfc() {
        return lfc;
    }

    public HardwareConfigBO setLfc(String lfc) {
        this.lfc = lfc;
        return this;
    }

    public String getLfcThh() {
        return lfcthh;
    }

    public HardwareConfigBO setLfcThh(String lfcThh) {
        this.lfcthh = lfcThh;
        return this;
    }

    public String getLfcThl() {
        return lfcthl;
    }

    public HardwareConfigBO setLfcThl(String lfcThl) {
        this.lfcthl = lfcThl;
        return this;
    }

    public String getPfc() {
        return pfc;
    }

    public HardwareConfigBO setPfc(String pfc) {
        this.pfc = pfc;
        return this;
    }

    public String getPfctype() {
        return pfctype;
    }

    public HardwareConfigBO setPfctype(String pfctype) {
        this.pfctype = pfctype;
        return this;
    }

    public String getPfcThh0() {
        return pfcthh0;
    }

    public HardwareConfigBO setPfcThh0(String pfcThh0) {
        this.pfcthh0 = pfcThh0;
        return this;
    }

    public String getPfcThl0() {
        return pfcthl0;
    }

    public HardwareConfigBO setPfcThl0(String pfcThl0) {
        this.pfcthl0 = pfcThl0;
        return this;
    }

    public String getPfcThh1() {
        return pfcthh1;
    }

    public HardwareConfigBO setPfcThh1(String pfcThh1) {
        this.pfcthh1 = pfcThh1;
        return this;
    }

    public String getPfcThl1() {
        return pfcthl1;
    }

    public HardwareConfigBO setPfcThl1(String pfcThl1) {
        this.pfcthl1 = pfcThl1;
        return this;
    }

    public String getPfcThh2() {
        return pfcthh2;
    }

    public HardwareConfigBO setPfcThh2(String pfcThh2) {
        this.pfcthh2 = pfcThh2;
        return this;
    }

    public String getPfcThl2() {
        return pfcthl2;
    }

    public HardwareConfigBO setPfcThl2(String pfcThl2) {
        this.pfcthl2 = pfcThl2;
        return this;
    }

    public String getPfcThh3() {
        return pfcthh3;
    }

    public HardwareConfigBO setPfcThh3(String pfcThh3) {
        this.pfcthh3 = pfcThh3;
        return this;
    }

    public String getPfcThl3() {
        return pfcthl3;
    }

    public HardwareConfigBO setPfcThl3(String pfcThl3) {
        this.pfcthl3 = pfcThl3;
        return this;
    }

    public String getPtpMode() {
        return ptpmode;
    }

    public HardwareConfigBO setPtpMode(String ptpMode) {
        this.ptpmode = ptpMode;
        return this;
    }

    /*public String getPtpIP() {
        return ptpip;
    }

    public HardwareConfigBO setPtpIP(String ptpIP) {
        this.ptpip = ptpIP;
        return this;
    }

    public String getPtpPort() {
        return ptpport;
    }

    public HardwareConfigBO setPtpPort(String ptpPort) {
        this.ptpport = ptpPort;
        return this;
    }*/

    public String getPtpPeriod() {
        return ptpperiod;
    }

    public HardwareConfigBO setPtpPeriod(String ptpPeriod) {
        this.ptpperiod = ptpPeriod;
        return this;
    }

    public String getPtpAccuracy() {
        return ptpaccuracy;
    }

    public HardwareConfigBO setPtpAccuracy(String ptpAccuracy) {
        this.ptpaccuracy = ptpAccuracy;
        return this;
    }

    public String getPcieperiod() {
        return pcieperiod;
    }

    public HardwareConfigBO setPcieperiod(String pcieperiod) {
        this.pcieperiod = pcieperiod;
        return this;
    }

    public String getPciedepth() {
        return pciedepth;
    }

    public HardwareConfigBO setPciedepth(String pciedepth) {
        this.pciedepth = pciedepth;
        return this;
    }
}
