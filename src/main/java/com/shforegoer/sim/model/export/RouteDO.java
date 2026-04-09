package com.shforegoer.sim.model.export;

public class RouteDO extends BaseDO {
    private String destIp;

    private String mask;

    private String nextHop;

    private Integer metric;

    public RouteDO() {
    }

    public RouteDO(String ip, String mask, String hop, Integer metric) {
        this.destIp = ip;
        this.mask = mask;
        this.nextHop = hop;
        this.metric = metric;
    }

    public String getDestIp() {
        return destIp;
    }

    public String getMask() {
        return mask;
    }

    public String getNextHop() {
        return nextHop;
    }

    public Integer getMetric() {
        return metric;
    }
}
