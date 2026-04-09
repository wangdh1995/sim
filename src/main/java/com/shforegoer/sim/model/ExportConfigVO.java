package com.shforegoer.sim.model;

public class ExportConfigVO {
    /**
     * 流控阈值
     * lfc
     * thh=0.7
     * thl=0.5
     * 或者
     * pfc=0000
     * thh0=0.7, thl0=0.5
     * thh1=0.7, thl1=0.5
     * thh2=0.7, thl2=0.5
     * thh3=0.7, thl3=0.5
     */
    String sim;
    String hw;
    String port;
    String flowcontrol;
    String bandwidth;
    String lossrate;
    String priority;
    String senddelay;
    String portbond;
    String message;
    String sendes;
    String switchlist;
    String recves;
    String delay;

    public ExportConfigVO(Integer sim, String hw, String port) {
        this.sim = String.valueOf(sim);
        this.hw = hw;
        this.port = port;
    }

    public ExportConfigVO(Integer sim, String message) {
        this.sim = String.valueOf(sim);
        this.message = message;
    }

    public String getSim() {
        return sim;
    }

    public ExportConfigVO setSim(String sim) {
        this.sim = sim;
        return this;
    }

    public String getHw() {
        return hw;
    }

    public ExportConfigVO setHw(String hw) {
        this.hw = hw;
        return this;
    }

    public String getPort() {
        return port;
    }

    public ExportConfigVO setPort(String port) {
        this.port = port;
        return this;
    }

    public String getFlowcontrol() {
        return flowcontrol;
    }

    public ExportConfigVO setFlowcontrol(String flowcontrol) {
        this.flowcontrol = flowcontrol;
        return this;
    }

    public String getBandwidth() {
        return bandwidth;
    }

    public ExportConfigVO setBandwidth(String bandwidth) {
        this.bandwidth = bandwidth;
        return this;
    }

    public String getLossrate() {
        return lossrate;
    }

    public ExportConfigVO setLossrate(String lossrate) {
        this.lossrate = lossrate;
        return this;
    }

    public String getPriority() {
        return priority;
    }

    public ExportConfigVO setPriority(String priority) {
        this.priority = priority;
        return this;
    }

    public String getSenddelay() {
        return senddelay;
    }

    public ExportConfigVO setSenddelay(String senddelay) {
        this.senddelay = senddelay;
        return this;
    }

    public String getPortbond() {
        return portbond;
    }

    public ExportConfigVO setPortbond(String portbond) {
        this.portbond = portbond;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public ExportConfigVO setMessage(String message) {
        this.message = message;
        return this;
    }

    public String getSendes() {
        return sendes;
    }

    public ExportConfigVO setSendes(String sendes) {
        this.sendes = sendes;
        return this;
    }

    public String getSwitchlist() {
        return switchlist;
    }

    public ExportConfigVO setSwitchlist(String switchlist) {
        this.switchlist = switchlist;
        return this;
    }

    public String getRecves() {
        return recves;
    }

    public ExportConfigVO setRecves(String recves) {
        this.recves = recves;
        return this;
    }

    public String getDelay() {
        return delay;
    }

    public ExportConfigVO setDelay(String delay) {
        this.delay = delay;
        return this;
    }
}
