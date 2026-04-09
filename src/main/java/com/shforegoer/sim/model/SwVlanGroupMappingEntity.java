package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SwVlanGroupMappingEntity extends BaseEntity{

    private StringProperty groupid = new SimpleStringProperty();

    private StringProperty vlanid = new SimpleStringProperty();

    public SwVlanGroupMappingEntity() {
    }

    public SwVlanGroupMappingEntity(String gid, String groupid, String vlanid) {
        setGid(gid);
        this.groupid.set(groupid);
        this.vlanid.set(vlanid);
    }

    public String getGroupid() {
        return groupid.get();
    }

    public String getVlanid() {
        return vlanid.get();
    }
}
