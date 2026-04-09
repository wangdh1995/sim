package com.shforegoer.sim.controller.executor;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXSender;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.PO.BaseModel;
import com.shforegoer.sim.model.PO.ExecutionPO;
import com.shforegoer.sim.service.SimulationService;
import com.shforegoer.sim.utils.LangUtils;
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

import java.util.*;

@FXController(path = "fxml/executor/ExeSimulationList.fxml")
@FXWindow(title = "Select Simulation", icon = "AppIcon.png")
public class ExeSimulationListCtrl extends FXBaseController {

    @FXML
    private TableView<ExecutionPO> simTBV;

    private String type;

    private SimulationService simService = new SimulationService();

    // 选择集合
    private List<String> selectList;

    @Override
    public void initialize() throws Exception {
        this.setDragAndResize(true, false);
        this.setWindowTitle(LangUtils.getMsg("selectSim"));
    }

    @Override
    public void onShow() {
        type = (String)this.getParam().get("type");
        selectList = new LinkedList<>();
        this.simTBV.getItems().clear();

        LinkedHashMap<String, String> columns = new LinkedHashMap<>();
        columns.put("name", LangUtils.getMsg("simResult"));
        List<TableColumn> columnList = this.createColumn(columns, selectList);
        createDynamicTable(simTBV, columnList);

        List<ExecutionPO> execList = this.simService.findAllExecutions();
        if (CollectionUtils.isNotEmpty(execList)) {
            ObservableList<ExecutionPO> data = FXCollections.observableArrayList(execList);
            simTBV.setItems(data);
        }
    }

    public void clickBtn() {
        sendToExeMenu(selectList);
        closeStage();
    }

    private List<TableColumn> createColumn(LinkedHashMap<String, String> columns, List<String> updList) {
        List<TableColumn> columnList = new ArrayList<>();
        TableColumn<BaseModel, CheckBox> checkCol = new TableColumn(LangUtils.getMsg("check"));
        checkCol.setPrefWidth(70);
        checkCol.setResizable(false);
        checkCol.setSortable(false);
        checkCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<BaseModel, CheckBox>, ObservableValue<CheckBox>>() {
            @Override
            public ObservableValue<CheckBox> call(TableColumn.CellDataFeatures<BaseModel, CheckBox> param) {
                CheckBox checkBox = new CheckBox();
                checkBox.setAlignment(Pos.CENTER);
                checkBox.setOnAction(event -> {
                    boolean selected = checkBox.isSelected();
                    String gid = "" + param.getValue().getId();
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
            TableColumn<ExecutionPO, String> column = new TableColumn(v);
            column.setCellValueFactory(new PropertyValueFactory<ExecutionPO, String>(k));
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            column.setPrefWidth(225);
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
    public List<String> sendToExeMenu(List<String> simIdList) {
        simIdList.add(0, type);
        return simIdList;
    }
}
