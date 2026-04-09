package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SimDataHier {
    private StringProperty name;
    private Integer id;
    private String type;
    private Object data;

    public SimDataHier(Integer id, String name, String type) {
        this.id = id;
        this.name = new SimpleStringProperty(name);
        this.type = type;
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
