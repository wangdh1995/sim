package com.shforegoer.sim.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class MatrixObject {

    private String name;

    private String type;

    private List<String> columns;

    private LinkedHashMap<String, ColumnObject> columnMap = new LinkedHashMap<>();

    /**
     * @param name
     * @param type
     * @param columns
     */
    public MatrixObject(String name, String type, String...columns) {
        this.name = name;
        this.type = type;
        for (String col : columns) {
            this.addColumn(col);
        }
    }

    /**
     * @param column
     */
    public void addColumn(String column) {
        if (!this.getColumns().contains(column.toUpperCase())) {
            this.getColumns().add(column.toUpperCase());
        }
    }

    /**
     * 新增列对象
     * @param col
     */
    public MatrixObject add(ColumnObject col) {
        if (null != col) {
            columnMap.put(col.getName(), col);
        }
        return this;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getColumns() {
        if (null == this.columns) {
            this.columns = new ArrayList<>();
        }
        return columns;
    }

    public List<ColumnObject> getColumnList() {
        if (columnMap.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(columnMap.values());
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }
}
