package com.shforegoer.sim.model;

import java.util.List;

public class ColumnObject {
    /**
     * 属性名称
     */
    private String name;
    /**
     * 显示列名
     */
    private String desc;
    /**
     * 属性类型
     */
    private String type;
    /**
     * 属性值
     */
    private String value;
    /**
     * 枚举属性的候选项
     */
    private List<Object> valueList;

    public ColumnObject(String name, String desc, String type) {
        this.name = name;
        this.desc = desc;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public List<Object> getValueList() {
        return valueList;
    }

    public void setValueList(List<Object> valueList) {
        this.valueList = valueList;
    }
}
