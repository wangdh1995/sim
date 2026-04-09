package com.shforegoer.sim.model;

public class ExportMessageVO {
    /**
     * 设备名称
     * CPUx
     * COREy
     * PARTz
     */
    String hw;
    String ip;
    Integer port;
    String app;
    String msg;
    Integer length;
    String type;
    Integer period;
    String direct;
    String target;

    public String getHw() {
        return hw;
    }

    public ExportMessageVO setHw(String hw) {
        this.hw = hw;
        return this;
    }

    public String getIp() {
        return ip;
    }

    public ExportMessageVO setIp(String ip) {
        this.ip = ip;
        return this;
    }

    public Integer getPort() {
        return port;
    }

    public ExportMessageVO setPort(Integer port) {
        this.port = port;
        return this;
    }

    public String getApp() {
        return app;
    }

    public ExportMessageVO setApp(String app) {
        this.app = app;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public ExportMessageVO setMsg(String msg) {
        this.msg = msg;
        return this;
    }

    public Integer getLength() {
        return length;
    }

    public ExportMessageVO setLength(Integer length) {
        this.length = length;
        return this;
    }

    public String getType() {
        return type;
    }

    public ExportMessageVO setType(String type) {
        this.type = type;
        return this;
    }

    public Integer getPeriod() {
        return period;
    }

    public ExportMessageVO setPeriod(Integer period) {
        this.period = period;
        return this;
    }

    public String getDirect() {
        return direct;
    }

    public ExportMessageVO setDirect(String direct) {
        this.direct = direct;
        return this;
    }

    public String getTarget() {
        return target;
    }

    public ExportMessageVO setTarget(String target) {
        this.target = target;
        return this;
    }
}
