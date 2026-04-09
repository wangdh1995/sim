package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXSender;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.BaseEntity;
import com.shforegoer.sim.model.SwVlanEntity;
import com.shforegoer.sim.service.ModelRetrieverService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.Callback;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;

@FXController(path = "fxml/VlanList.fxml")
@FXWindow(title = "Select VLANS", icon = "AppIcon.png")
public class VlanListCtrl extends FXBaseController {

    @FXML
    private TableView<SwVlanEntity> simTBV;

    private ModelRetrieverService modelRetriever = new ModelRetrieverService();

    private String type;

    // 选择集合
    private List<String> selectList;

    @Override
    public void initialize() throws Exception {
        this.setDragAndResize(true, false);
    }

    @Override
    public void onShow() {
        type = (String)this.getParam().get("type");
        Integer hwId = (Integer)this.getParam().get("hwId");
        selectList = new LinkedList<>();
        String selectVids = (String)this.getParam().get("selected");
        if (StringUtils.isNotEmpty(selectVids)) {
            String[] arr = selectVids.split(",");
            for (String tmp : arr) {
                selectList.add(tmp);
            }
        }
        this.simTBV.getItems().clear();

        LinkedHashMap<String, String> columns = new LinkedHashMap<>();
        columns.put("vid", "VLAN ID");
        columns.put("name", "VLAN NAME");
        List<TableColumn> columnList = this.createColumn(columns, selectList);
        createDynamicTable(simTBV, columnList);

        List<SwVlanEntity> vlanList = this.modelRetriever.findVlanByHardware(hwId);
        if (CollectionUtils.isNotEmpty(vlanList)) {
            for (SwVlanEntity tmp : vlanList) {
                tmp.setGid(tmp.getVid());
            }
            ObservableList<SwVlanEntity> data = FXCollections.observableArrayList(vlanList);
            simTBV.setItems(data);
        }
    }

    public void clickBtn() {
        sendToSwDataHandler(selectList);
        closeStage();
    }

    private List<TableColumn> createColumn(LinkedHashMap<String, String> columns, List<String> updList) {
        List<TableColumn> columnList = new ArrayList<>();
        TableColumn<BaseEntity, CheckBox> checkCol = new TableColumn("Check");
        checkCol.setPrefWidth(70);
        checkCol.setResizable(false);
        checkCol.setSortable(false);
        checkCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<BaseEntity, CheckBox>, ObservableValue<CheckBox>>() {
            @Override
            public ObservableValue<CheckBox> call(TableColumn.CellDataFeatures<BaseEntity, CheckBox> param) {
                CheckBox checkBox = new CheckBox();
                checkBox.setAlignment(Pos.CENTER);
                if (updList.contains("" + param.getValue().getGid())) {
                    checkBox.setSelected(true);
                }
                checkBox.setOnAction(event -> {
                    boolean selected = checkBox.isSelected();
                    String gid = "" + param.getValue().getGid();
                    if (selected) {
                        updList.add(gid);
                    } else {
                        updList.remove(gid);
                    }
                });
                return new ReadOnlyObjectWrapper<CheckBox>(checkBox);
            }
        });
        columnList.add(checkCol);

        columns.forEach((k, v) -> {
            TableColumn<SwVlanEntity, String> column = new TableColumn(v);
            column.setCellValueFactory(new PropertyValueFactory<SwVlanEntity, String>(k));
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            column.setPrefWidth(110);
            column.setResizable(false);
            column.setSortable(false);
            columnList.add(column);
        });
        return FXCollections.observableArrayList(columnList);
    }

    private void createDynamicTable(TableView tableView, List<TableColumn> columnList) {
        // 设置表格可编辑
        tableView.setEditable(false);
        // 设置多选
        tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        // 去掉空白多余列
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        tableView.getColumns().clear();
        tableView.getColumns().addAll(columnList);
    }

    @Override
    public void onClose() throws Exception {
    }

    @FXSender
    public List<String> sendToSwDataHandler(List<String> vidList) {
        vidList.add(0, type);
        return vidList;
    }
}
