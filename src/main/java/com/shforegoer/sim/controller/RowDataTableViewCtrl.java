package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.controller.executor.Callback;
import com.shforegoer.sim.model.BaseEntity;
import com.shforegoer.sim.model.ResultDataTable;
import com.shforegoer.sim.utils.ModuleUtils;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

import java.util.*;

@FXController(path = "fxml/RowDataTable.fxml")
public class RowDataTableViewCtrl extends FXBaseController {

    @FXML
    private BorderPane flexBP;

    @FXML
    private TableView<BaseEntity> tableView;

    // 删除集合
    private List<String> deleteList = new ArrayList<>();
    // 编辑集合
    private List<String> updateList = new ArrayList<>();

    @Override
    public void initialize() throws Exception {
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            flexBP.setPrefWidth(newWidth.doubleValue());
        };
        ChangeListener<Number> heightListener = (observableValue, oldHeight, newHeight)->{
            flexBP.setPrefHeight(newHeight.doubleValue());
        };
        widthProperty().addListener(widthListener);
        heightProperty().addListener(heightListener);

    }

    @Override
    public void onShow() throws Exception {
        tableView.getItems().clear();
    }

    public void loadData(ResultDataTable dataTable, Callback callback) {
        LinkedHashMap<String, String> columns = new LinkedHashMap<>();
        columns.put("gid", "ID");
        List<ResultDataTable.FieldDef> list = dataTable.getFields();
        for (ResultDataTable.FieldDef def : list) {
            columns.put(def.getName(), def.getColumn());
        }
        List<TableColumn> columnList = ModuleUtils.createColumn(false, columns, deleteList, updateList);
        ModuleUtils.createDynamicTable(tableView, columnList, dataTable.getList());
        if (null != callback) {
            callback.onCallback(tableView);
        }
    }

    public TableView<BaseEntity> getTableView() {
        return tableView;
    }

    public void refreshTable() {
        this.tableView.refresh();
    }

    public void focusRow(int index) {
        this.tableView.getSelectionModel().clearAndSelect(index);
        this.tableView.scrollTo(index);
    }
}
