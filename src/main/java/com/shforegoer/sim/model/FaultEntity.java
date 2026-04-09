package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class FaultEntity extends BaseEntity {
    private StringProperty name;
    private StringProperty type;
    private StringProperty hardware;
    private StringProperty startTime;
    private StringProperty status;

    public FaultEntity(String id, String name, String type, String hardware, String startTime, String status) {
        this.setGid(id);
        this.name = new SimpleStringProperty(name);
        this.type = new SimpleStringProperty(type);
        this.hardware = new SimpleStringProperty(hardware);
        this.startTime = new SimpleStringProperty(startTime);
        this.status = new SimpleStringProperty(status);
    }

    public String getName() {
        return name.get();
    }

    public String getType() {
        return type.get();
    }

    public String getHardware() {
        return hardware.get();
    }

    public String getStartTime() {
        return startTime.get();
    }

    public String getStatus() {
        return status.get();
    }
}
