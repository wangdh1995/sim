package com.shforegoer.sim.model.export;

import java.util.List;

public class TxPortDO extends BaseDO {
    String name;
    String direction;
    Integer portId;
    Integer refreshPeriod;

    List<MessageDO> msgList;

    public TxPortDO(String guid, String name, String direction, Integer portId, Integer refreshPeriod) {
        setGuid(guid);
        this.name = name;
        this.direction = direction;
        this.portId = portId;
        this.refreshPeriod = refreshPeriod;
    }

    public String getName() {
        return name;
    }

    public String getDirection() {
        return direction;
    }

    public Integer getPortId() {
        return portId;
    }

    public Integer getRefreshPeriod() {
        return refreshPeriod;
    }

    public List<MessageDO> getMsgList() {
        return msgList;
    }

    public void setMsgList(List<MessageDO> msgList) {
        this.msgList = msgList;
    }
}
