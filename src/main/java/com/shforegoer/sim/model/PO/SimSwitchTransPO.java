package com.shforegoer.sim.model.PO;

public class SimSwitchTransPO extends BaseModel {
    /**
     * 交换机名称，name
     */
    /**
     * 端口号
     */
    Integer port;
    /**
     * 方向
     */
    String direction;
    /**
     * 收发时刻，精确到小数点后9位
     */
    Double simTime;

    public SimSwitchTransPO() {
    }

    public SimSwitchTransPO(String name, Integer port,
                            String direction, Double simTime) {
        super.setName(name);
        this.port = port;
        this.direction = direction;
        this.simTime = simTime;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public Double getSimTime() {
        return simTime;
    }

    public void setSimTime(Double simTime) {
        this.simTime = simTime;
    }
}
