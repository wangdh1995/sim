package com.shforegoer.sim.model.export;

public class CpuInfoDO extends BaseDO {
    private String name;

    private Integer core;

    private String mac;

    public CpuInfoDO() {
    }

    public CpuInfoDO(String name, Integer core, String mac) {
        this.name = name;
        this.core = core;
        this.mac = mac;
    }

    public String getName() {
        return name;
    }

    public Integer getCore() {
        return core;
    }

    public String getMac() {
        return mac;
    }
}
