package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class BaseEntity {

    private StringProperty gid = new SimpleStringProperty();

    private String msg;

    public String getGid() {
        return gid.get();
    }

    public void setGid(String gid) {
        this.gid.set(gid);
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
