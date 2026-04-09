package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SwVlanMacGroupEntity extends BaseEntity{
    private StringProperty mac = new SimpleStringProperty();

    private StringProperty mask = new SimpleStringProperty();

    private StringProperty groupid = new SimpleStringProperty();

    public SwVlanMacGroupEntity() {
    }

    public SwVlanMacGroupEntity(String gid, String mac, String mask, String groupId) {
        setGid(gid);
        this.mac.set(mac);
        this.mask.set(mask);
        this.groupid.set(groupId);
    }

    public String getMac() {
        return mac.get();
    }

    public String getMask() {
        return mask.get();
    }

    public String getGroupid() {
        return groupid.get();
    }
}
