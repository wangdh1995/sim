package com.shforegoer.sim.model.export;

import java.util.List;

public class RTPathDO extends BaseDO {
    private String name;
    private String pathName;
    private Float maxJitter;
    private Float maxLatency;
    private Float jitter;
    private Float latency;
    private List<HopDO> hopList;

    public RTPathDO() {
    }

    public RTPathDO(String name, String pathName, Float maxJitter, Float maxLatency, Float jitter, Float latency) {
        this.name = name;
        this.pathName = pathName;
        this.maxJitter = maxJitter;
        this.maxLatency = maxLatency;
        this.jitter = jitter;
        this.latency = latency;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPathName() {
        return pathName;
    }

    public void setPathName(String pathName) {
        this.pathName = pathName;
    }

    public Float getMaxJitter() {
        return maxJitter;
    }

    public void setMaxJitter(Float maxJitter) {
        this.maxJitter = maxJitter;
    }

    public Float getMaxLatency() {
        return maxLatency;
    }

    public void setMaxLatency(Float maxLatency) {
        this.maxLatency = maxLatency;
    }

    public Float getJitter() {
        return jitter;
    }

    public void setJitter(Float jitter) {
        this.jitter = jitter;
    }

    public Float getLatency() {
        return latency;
    }

    public void setLatency(Float latency) {
        this.latency = latency;
    }

    public List<HopDO> getHopList() {
        return hopList;
    }

    public void setHopList(List<HopDO> hopList) {
        this.hopList = hopList;
    }
}
