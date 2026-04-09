package com.shforegoer.sim.model.PO;

public class SimLinkPO extends BaseModel {
    /**
     * 链接起点节点名称
     */
    String fromNode;
    /**
     * 链接起点端口号
     */
    Integer fromPort;
    /**
     * 链接终点节点名称
     */
    String toNode;
    /**
     * 链接终点端口号
     */
    Integer toPort;
    /**
     * 链接速率
     */
    Integer speed;
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    public SimLinkPO() {
    }

    public SimLinkPO(Integer id, String fromNode, Integer fromPort,
                     String toNode, Integer toPort, Integer speed, Integer exeId) {
        super.setId(id);
        this.fromNode = fromNode;
        this.fromPort = fromPort;
        this.toNode = toNode;
        this.toPort = toPort;
        this.speed = speed;
        this.exeId = exeId;
    }

    public String getFromNode() {
        return fromNode;
    }

    public void setFromNode(String fromNode) {
        this.fromNode = fromNode;
    }

    public Integer getFromPort() {
        return fromPort;
    }

    public void setFromPort(Integer fromPort) {
        this.fromPort = fromPort;
    }

    public String getToNode() {
        return toNode;
    }

    public void setToNode(String toNode) {
        this.toNode = toNode;
    }

    public Integer getToPort() {
        return toPort;
    }

    public void setToPort(Integer toPort) {
        this.toPort = toPort;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
