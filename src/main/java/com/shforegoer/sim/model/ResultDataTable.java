package com.shforegoer.sim.model;

import java.util.List;

public class ResultDataTable<T> {

    private Integer execId;     //仿真运行ID

    private String entityType;  //对应MatrixObjEntity中的类型

    private List<FieldDef> fields;

    private List<T> list;

    public Integer getExecId() {
        return execId;
    }

    public void setExecId(Integer execId) {
        this.execId = execId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public List<FieldDef> getFields() {
        return fields;
    }

    public void setFields(List<FieldDef> fields) {
        this.fields = fields;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public static class FieldDef {
        String name;    //field name

        String column;  //table column name

        String type;   //value type: 0-String, 1-Integer, 2-number, 3-percentage

        public FieldDef(String name, String column, String type) {
            this.name = name;
            this.column = column;
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public String getColumn() {
            return column;
        }

        public String getType() {
            return type;
        }
    }
}
