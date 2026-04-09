package com.shforegoer.sim.model.PO;

public class BaseModel {
    /**
     * 主键
     */
    Integer id;
    /**
     * 名称
     */
    String name;
    /**
     * 唯一识别码 GUID
     */
    String guid;
    /**
     * 标签名/类型
     */
    String type;
    /**
     * Constructor
     */
    public BaseModel() { }
    /**
     * Constructor
     */
    public BaseModel(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public BaseModel(Integer id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGuid() {
        return guid;
    }

    public void setGuid(String guid) {
        this.guid = guid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
