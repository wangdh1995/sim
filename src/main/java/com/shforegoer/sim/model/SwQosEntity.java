package com.shforegoer.sim.model;

public class SwQosEntity extends BaseEntity{
    private String swname;

    private String hqosmode;

    private String l4groupnodescheme;

    private String l4queuegroupscheme;

    private String l3nodescheme;
    private String l2nodescheme;
    private String l1nodescheme;
    private String l0nodescheme;

    private String maxqueuelen;

    public SwQosEntity(String swname, String hqosmode, String l4groupnodescheme, String l4queuegroupscheme, String l3nodescheme, String l2nodescheme, String l1nodescheme, String l0nodescheme, String maxqueuelen) {
        this.swname = swname;
        this.hqosmode = hqosmode;
        this.l4groupnodescheme = l4groupnodescheme;
        this.l4queuegroupscheme = l4queuegroupscheme;
        this.l3nodescheme = l3nodescheme;
        this.l2nodescheme = l2nodescheme;
        this.l1nodescheme = l1nodescheme;
        this.l0nodescheme = l0nodescheme;
        this.maxqueuelen = maxqueuelen;
    }

    public String getSwname() {
        return swname;
    }

    public String getHqosmode() {
        return hqosmode;
    }

    public String getL4groupnodescheme() {
        return l4groupnodescheme;
    }

    public String getL4queuegroupscheme() {
        return l4queuegroupscheme;
    }

    public String getL3nodescheme() {
        return l3nodescheme;
    }

    public String getL2nodescheme() {
        return l2nodescheme;
    }

    public String getL1nodescheme() {
        return l1nodescheme;
    }

    public String getL0nodescheme() {
        return l0nodescheme;
    }

    public String getMaxqueuelen() {
        return maxqueuelen;
    }
}
