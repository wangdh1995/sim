package com.shforegoer.sim.model.export;

import java.util.List;
import java.util.Map;

public class SwitchNetConfigDO extends BaseDO {
    private Map<String, List<RouteDO>> hwRouteMap;

    private Map<String, List<ArpItemDO>> hwArpMap;

    private Map<String, List<MacItemDO>> hwMacMap;

    private List<MsgLinkDO> msgLinkList;

    public SwitchNetConfigDO() {
    }

    public Map<String, List<RouteDO>> getHwRouteMap() {
        return hwRouteMap;
    }

    public void setHwRouteMap(Map<String, List<RouteDO>> hwRouteMap) {
        this.hwRouteMap = hwRouteMap;
    }

    public Map<String, List<ArpItemDO>> getHwArpMap() {
        return hwArpMap;
    }

    public void setHwArpMap(Map<String, List<ArpItemDO>> hwArpMap) {
        this.hwArpMap = hwArpMap;
    }

    public Map<String, List<MacItemDO>> getHwMacMap() {
        return hwMacMap;
    }

    public void setHwMacMap(Map<String, List<MacItemDO>> hwMacMap) {
        this.hwMacMap = hwMacMap;
    }

    public List<MsgLinkDO> getMsgLinkList() {
        return msgLinkList;
    }

    public void setMsgLinkList(List<MsgLinkDO> msgLinkList) {
        this.msgLinkList = msgLinkList;
    }
}
