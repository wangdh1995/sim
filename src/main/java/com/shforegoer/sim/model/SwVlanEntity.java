package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SwVlanEntity extends BaseEntity{
    private StringProperty vid = new SimpleStringProperty("");

    private StringProperty name = new SimpleStringProperty("");

    private StringProperty state = new SimpleStringProperty("");

    private StringProperty mtu = new SimpleStringProperty("");

    public SwVlanEntity() {
    }

    public SwVlanEntity(String gid, String vid, String name, String state, String mtu) {
        setGid(gid);
        this.vid.set(vid);
        this.name.set(name);
        this.state.set(state);
        this.mtu.set(mtu);
    }

    public String getVid() {
        return vid.get();
    }

    public String getName() {
        return name.get();
    }

    public String getState() {
        return state.get();
    }

    public String getMtu() {
        return mtu.get();
    }
}
