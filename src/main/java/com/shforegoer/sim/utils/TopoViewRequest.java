package com.shforegoer.sim.utils;

import java.util.List;

/**
 * 拓扑视图对象
 */
public class TopoViewRequest {

    private String noDataMsg;	//错误信息

    private TopologyViewDef topoViewDef;

    public String getNoDataMsg() {
        return noDataMsg;
    }

    public void setNoDataMsg(String noDataMsg) {
        this.noDataMsg = noDataMsg;
    }

    public TopologyViewDef getTopoViewDef() {
        return topoViewDef;
    }

    public void setTopoViewDef(TopologyViewDef topoViewDef) {
        this.topoViewDef = topoViewDef;
    }

    static class TopologyViewDef {
        private String clazz;
        private List<NodeData> nodeDataArray;
        private List<LinkData> linkDataArray;

        public TopologyViewDef(String clazz) {
            this.clazz = clazz;
        }

        public String getClazz() {
            return clazz;
        }

        public List<NodeData> getNodeDataArray() {
            return nodeDataArray;
        }

        public void setNodeDataArray(List<NodeData> nodeDataArray) {
            this.nodeDataArray = nodeDataArray;
        }

        public List<LinkData> getLinkDataArray() {
            return linkDataArray;
        }

        public void setLinkDataArray(List<LinkData> linkDataArray) {
            this.linkDataArray = linkDataArray;
        }
    }

    static class NodeData {
        Integer key;
        String type;
        String loc;
        String text;

        public NodeData(Integer key, String type, String loc, String text) {
            this.key = key;
            this.type = type;
            this.loc = loc;
            this.text = text;
        }

        public Integer getKey() {
            return key;
        }

        public String getType() {
            return type;
        }

        public String getLoc() {
            return loc;
        }

        public String getText() {
            return text;
        }
    }

    static class LinkData {
        Integer from;
        Integer to;

        public LinkData(Integer from, Integer to) {
            this.from = from;
            this.to = to;
        }

        public Integer getFrom() {
            return from;
        }

        public Integer getTo() {
            return to;
        }
    }
}
