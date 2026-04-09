package com.shforegoer.sim.model.export;

public class ArpItemDO extends BaseDO {
    private String ip;

    private String phyAddr;

    private Integer age;

    public ArpItemDO() {
    }

    public ArpItemDO(String ip, String phyAddr, Integer age) {
        this.ip = ip;
        this.phyAddr = phyAddr;
        this.age = age;
    }

    public String getIp() {
        return ip;
    }

    public String getPhyAddr() {
        return phyAddr;
    }

    public Integer getAge() {
        return age;
    }
}
