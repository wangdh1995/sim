package com.shforegoer.sim.model.PO;

public class SimNodePO extends BaseModel {
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    /**
     * 拓扑图的位置坐标
     */
    Integer x;
    Integer y;

    public SimNodePO() {
    }

    public SimNodePO(Integer id, String name, String type, Integer exeId) {
        super.setId(id);
        super.setName(name);
        super.setType(type);
        this.exeId = exeId;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }

    public void setPosition(Integer x, Integer y) {
        this.x = x;
        this.y = y;
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }
}
