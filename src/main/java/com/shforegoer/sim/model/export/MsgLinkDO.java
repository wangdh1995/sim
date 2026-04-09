package com.shforegoer.sim.model.export;

import java.util.List;

public class MsgLinkDO extends BaseDO {
    private String name;
    private String msgType;
    private Integer msgSize;
    private Integer transIntervalMin;
    private Integer period;
    private String qpType;
    private Integer priority;
    private List<RTPathDO> destEsList;

    public MsgLinkDO() {
    }

    public MsgLinkDO(String name, String msgType, Integer msgSize, Integer transIntervalMin, Integer period, String qpType, Integer priority) {
        this.name = name;
        this.msgType = msgType;
        this.msgSize = msgSize;
        this.transIntervalMin = transIntervalMin;
        this.period = period;
        this.qpType = qpType;
        this.priority = priority;
    }

    public String getName() {
        return name;
    }

    public String getMsgType() {
        return msgType;
    }

    public Integer getMsgSize() {
        return msgSize;
    }

    public Integer getTransIntervalMin() {
        return transIntervalMin;
    }

    public Integer getPeriod() {
        return period;
    }

    public String getQpType() {
        return qpType;
    }

    public Integer getPriority() {
        return priority;
    }

    public List<RTPathDO> getDestEsList() {
        return destEsList;
    }

    public void setDestEsList(List<RTPathDO> destEsList) {
        this.destEsList = destEsList;
    }
}
