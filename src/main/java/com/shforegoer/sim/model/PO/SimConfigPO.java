package com.shforegoer.sim.model.PO;

public class SimConfigPO extends BaseModel {
    /**
     * 设备名称
     */
    String hardware;
    /**
     * 端口号
     */
    String port;
    /**
     * LFC enable
     */
    Integer lfc;
    /**
     * PFC enable: 0000
     */
    String pfc;
    /**
     * PFC type
     */
    String pfctype;
    /**
     * LFC threshold high
     */
    Float lfcthh;
    /**
     * LFC threshold low
     */
    Float lfcthl;
    /**
     * PFC threshold high 0
     */
    Float pfcthh0;
    /**
     * PFC threshold low 0
     */
    Float pfcthl0;
    /**
     * PFC threshold high 1
     */
    Float pfcthh1;
    /**
     * PFC threshold low 1
     */
    Float pfcthl1;
    /**
     * PFC threshold high 2
     */
    Float pfcthh2;
    /**
     * PFC threshold low 2
     */
    Float pfcthl2;
    /**
     * PFC threshold high 3
     */
    Float pfcthh3;
    /**
     * PFC threshold low 3
     */
    Float pfcthl3;

    Integer portbond;

    String priority;
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    public SimConfigPO() {
    }

    public SimConfigPO(Integer id, String type, String hardware, String port, Integer lfc, String pfc, String pfctype,
                       Float lfcthh, Float lfcthl, Float pfcthh0, Float pfcthl0, Float pfcthh1, Float pfcthl1,
                       Float pfcthh2, Float pfcthl2, Float pfcthh3, Float pfcthl3,
                       Integer portbond, String priority, Integer exeId) {
        super.setId(id);
        super.setType(type);
        this.hardware = hardware;
        this.port = port;
        this.lfc = lfc;
        this.pfc = pfc;
        this.pfctype = pfctype;
        this.lfcthh = lfcthh;
        this.lfcthl = lfcthl;
        this.pfcthh0 = pfcthh0;
        this.pfcthl0 = pfcthl0;
        this.pfcthh1 = pfcthh1;
        this.pfcthl1 = pfcthl1;
        this.pfcthh2 = pfcthh2;
        this.pfcthl2 = pfcthl2;
        this.pfcthh3 = pfcthh3;
        this.pfcthl3 = pfcthl3;
        this.portbond = portbond;
        this.priority = priority;
        this.exeId = exeId;
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public Integer getLfc() {
        return lfc;
    }

    public void setLfc(Integer lfc) {
        this.lfc = lfc;
    }

    public String getPfc() {
        return pfc;
    }

    public void setPfc(String pfc) {
        this.pfc = pfc;
    }

    public String getPfctype() {
        return pfctype;
    }

    public void setPfctype(String pfctype) {
        this.pfctype = pfctype;
    }

    public Float getLfcthh() {
        return lfcthh;
    }

    public void setLfcthh(Float lfcthh) {
        this.lfcthh = lfcthh;
    }

    public Float getLfcthl() {
        return lfcthl;
    }

    public void setLfcthl(Float lfcthl) {
        this.lfcthl = lfcthl;
    }

    public Float getPfcthh0() {
        return pfcthh0;
    }

    public void setPfcthh0(Float pfcthh0) {
        this.pfcthh0 = pfcthh0;
    }

    public Float getPfcthl0() {
        return pfcthl0;
    }

    public void setPfcthl0(Float pfcthl0) {
        this.pfcthl0 = pfcthl0;
    }

    public Float getPfcthh1() {
        return pfcthh1;
    }

    public void setPfcthh1(Float pfcthh1) {
        this.pfcthh1 = pfcthh1;
    }

    public Float getPfcthl1() {
        return pfcthl1;
    }

    public void setPfcthl1(Float pfcthl1) {
        this.pfcthl1 = pfcthl1;
    }

    public Float getPfcthh2() {
        return pfcthh2;
    }

    public void setPfcthh2(Float pfcthh2) {
        this.pfcthh2 = pfcthh2;
    }

    public Float getPfcthl2() {
        return pfcthl2;
    }

    public void setPfcthl2(Float pfcthl2) {
        this.pfcthl2 = pfcthl2;
    }

    public Float getPfcthh3() {
        return pfcthh3;
    }

    public void setPfcthh3(Float pfcthh3) {
        this.pfcthh3 = pfcthh3;
    }

    public Float getPfcthl3() {
        return pfcthl3;
    }

    public void setPfcthl3(Float pfcthl3) {
        this.pfcthl3 = pfcthl3;
    }

    public Integer getPortbond() {
        return portbond;
    }

    public void setPortbond(Integer portbond) {
        this.portbond = portbond;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
