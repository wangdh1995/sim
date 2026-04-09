package com.shforegoer.sim.model;

import com.shforegoer.commons.annotation.FXEntity;
import com.shforegoer.commons.annotation.FXField;

@FXEntity
public class CustomParam {
    @FXField
    String timeMajorA825;
    @FXField
    String maxLatencyA825;
    @FXField
    String timeReceiveAnalog;
    @FXField
    String maxLatencyAnalog;
    @FXField
    Boolean timeMajorA825Active = new Boolean(false);
    @FXField
    Boolean maxLatencyA825Active = new Boolean(false);
    @FXField
    Boolean timeReceiveAnalogActive = new Boolean(false);
    @FXField
    Boolean maxLatencyAnalogActive = new Boolean(false);

    public String getTimeMajorA825() {
        return timeMajorA825;
    }

    public void setTimeMajorA825(String timeMajorA825) {
        this.timeMajorA825 = timeMajorA825;
    }

    public String getMaxLatencyA825() {
        return maxLatencyA825;
    }

    public void setMaxLatencyA825(String maxLatencyA825) {
        this.maxLatencyA825 = maxLatencyA825;
    }

    public String getTimeReceiveAnalog() {
        return timeReceiveAnalog;
    }

    public void setTimeReceiveAnalog(String timeReceiveAnalog) {
        this.timeReceiveAnalog = timeReceiveAnalog;
    }

    public String getMaxLatencyAnalog() {
        return maxLatencyAnalog;
    }

    public void setMaxLatencyAnalog(String maxLatencyAnalog) {
        this.maxLatencyAnalog = maxLatencyAnalog;
    }

    public Boolean getTimeMajorA825Active() {
        return timeMajorA825Active;
    }

    public void setTimeMajorA825Active(Boolean timeMajorA825Active) {
        this.timeMajorA825Active = timeMajorA825Active;
    }

    public Boolean getMaxLatencyA825Active() {
        return maxLatencyA825Active;
    }

    public void setMaxLatencyA825Active(Boolean maxLatencyA825Active) {
        this.maxLatencyA825Active = maxLatencyA825Active;
    }

    public Boolean getTimeReceiveAnalogActive() {
        return timeReceiveAnalogActive;
    }

    public void setTimeReceiveAnalogActive(Boolean timeReceiveAnalogActive) {
        this.timeReceiveAnalogActive = timeReceiveAnalogActive;
    }

    public Boolean getMaxLatencyAnalogActive() {
        return maxLatencyAnalogActive;
    }

    public void setMaxLatencyAnalogActive(Boolean maxLatencyAnalogActive) {
        this.maxLatencyAnalogActive = maxLatencyAnalogActive;
    }

    @Override
    public String toString() {
        return "CustomParam{" +
                "timeMajorA825='" + timeMajorA825 + '\'' +
                ", maxLatencyA825='" + maxLatencyA825 + '\'' +
                ", timeReceiveAnalog='" + timeReceiveAnalog + '\'' +
                ", maxLatencyAnalog='" + maxLatencyAnalog + '\'' +
                ", timeMajorA825Active=" + timeMajorA825Active +
                ", maxLatencyA825Active=" + maxLatencyA825Active +
                ", timeReceiveAnalogActive=" + timeReceiveAnalogActive +
                ", maxLatencyAnalogActive=" + maxLatencyAnalogActive +
                '}';
    }
}
