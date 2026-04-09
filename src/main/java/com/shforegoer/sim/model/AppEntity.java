package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AppEntity extends BaseEntity{

    private StringProperty name = new SimpleStringProperty("");

    private StringProperty appid = new SimpleStringProperty("");

    private StringProperty hardware = new SimpleStringProperty("");

    private StringProperty partitionid = new SimpleStringProperty("");

    private StringProperty cpu = new SimpleStringProperty("");

    private StringProperty core = new SimpleStringProperty("");

    private StringProperty ipaddress = new SimpleStringProperty("");

    private StringProperty macaddress = new SimpleStringProperty("");

    private StringProperty period = new SimpleStringProperty("");

    public AppEntity() {
    }

    public AppEntity(String gid, String name, String appid, String hardware, String partitionid,
                     String cpu, String core, String ipaddress, String macaddress, String period) {
        setGid(gid);
        this.name.set(name);
        this.appid.set(appid);
        this.hardware.set(hardware);
        this.partitionid.set(partitionid);
        this.cpu.set(cpu);
        this.core.set(core);
        this.ipaddress.set(ipaddress);
        this.macaddress.set(macaddress);
        this.period.set(period);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getAppid() {
        return appid.get();
    }

    public void setAppid(String appid) {
        this.appid.set(appid);
    }

    public String getHardware() {
        return hardware.get();
    }

    public void setHardware(String hardware) {
        this.hardware.set(hardware);
    }

    public String getPartitionid() {
        return partitionid.get();
    }

    public void setPartitionid(String partitionid) {
        this.partitionid.set(partitionid);
    }

    public String getCpu() {
        return cpu.get();
    }

    public void setCpu(String cpu) {
        this.cpu.set(cpu);
    }

    public String getCore() {
        return core.get();
    }

    public void setCore(String core) {
        this.core.set(core);
    }

    public String getIpaddress() {
        return ipaddress.get();
    }

    public void setIpaddress(String ipaddress) {
        this.ipaddress.set(ipaddress);
    }

    public String getMacaddress() {
        return macaddress.get();
    }

    public void setMacaddress(String macaddress) {
        this.macaddress.set(macaddress);
    }

    public String getPeriod() {
        return period.get();
    }

    public void setPeriod(String period) {
        this.period.set(period);
    }
}
