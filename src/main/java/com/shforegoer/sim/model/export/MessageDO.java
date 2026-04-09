package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.PO.MessagePO;

import java.util.List;

public class MessageDO extends BaseDO {
    String name;
    String msgType;
    Integer msgSize;
    Integer transIntervalMin;
    Integer period;
    String qpType;
    String qpn;
    Integer priority;
    String sendType;
    List<DestPortDO> destList;

    public MessageDO(MessagePO msgPO) {
        setGuid(msgPO.getGuid());
        this.name = msgPO.getName();
        this.msgType = msgPO.getMsgType();
        this.msgSize = msgPO.getMsgSize();
        this.transIntervalMin = msgPO.getTransIntervalMin();
        this.period = msgPO.getPeriod();
        this.qpType = msgPO.getQpType();
        this.qpn = msgPO.getQpn();
        this.priority = msgPO.getPriority();
        this.sendType = msgPO.getSendType();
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

    public String getQpn() {
        return qpn;
    }

    public Integer getPriority() {
        return priority;
    }

    public String getSendType() {
        return sendType;
    }

    public List<DestPortDO> getDestList() {
        return destList;
    }

    public void setDestList(List<DestPortDO> destList) {
        this.destList = destList;
    }
}
