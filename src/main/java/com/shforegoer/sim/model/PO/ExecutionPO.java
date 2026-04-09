package com.shforegoer.sim.model.PO;

public class ExecutionPO extends BaseModel {
    /**
     * 仿真开始时间
     */
    String startTime;
    /**
     * 仿真时长
     */
    Integer duration;
    /**
     * 仿真执行结束时间
     */
    String endTime;
    /**
     * 仿真执行备注，记录最后将生成的转发表数量
     */
    String notes;

    public ExecutionPO() {
    }

    public ExecutionPO(String name, String startTime, Integer duration, String endTime, String notes) {
        super.setName(name);
        this.startTime = startTime;
        this.duration = duration;
        this.endTime = endTime;
        this.notes = notes;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
