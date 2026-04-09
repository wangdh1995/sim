package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXReceiver;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.commons.factory.FXControllerFactory;
import com.shforegoer.sim.controller.executor.Callback;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.service.ModelRetrieverService;
import com.shforegoer.sim.service.datahandler.DataHandlerService;
import com.shforegoer.sim.utils.*;
import com.shforegoer.sim.utils.tablefilter.ColumnFilter;
import com.shforegoer.sim.utils.tablefilter.TableFilter;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import org.apache.commons.lang3.StringUtils;
import org.controlsfx.control.PropertySheet;
import org.controlsfx.property.BeanProperty;

import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.util.*;
import java.util.stream.Collectors;

@FXController(path = "fxml/DataMatrix.fxml")
public class DataMatrixViewCtrl extends FXBaseController {

    @FXML
    private BorderPane flexBP;

    @FXML
    private SplitPane mainSP, resultSP;

    @FXML
    private AnchorPane dataViewAP;

    @FXML
    private TitledPane subResultTP;

    @FXML
    private PropertySheet itemAttrPS;

    private RowDataTableViewCtrl ctrl;
    private RowDataTableViewCtrl subCtrl;

    private ModelRetrieverService retriever = new ModelRetrieverService();

    private DataHandlerService handlerService = new DataHandlerService();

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

        this.resultSP.getItems().remove(this.subResultTP);
        this.itemAttrPS.setPropertyEditorFactory(new BdkePropertyEditorFactory());
        this.mainSP.getItems().remove(this.itemAttrPS);
    }

    public void loadData(SimDataHier parent, ResultDataTable dataTable, Callback callback) {
        ctrl = (RowDataTableViewCtrl) FXControllerFactory.getFXController(RowDataTableViewCtrl.class);
        ctrl.loadData(dataTable, callback);
        ctrl.getTableView().setOnMouseClicked(evt->{
            BaseEntity obj = ctrl.getTableView().getSelectionModel().getSelectedItem();
            if (null != obj) {
                this.itemAttrPS.getItems().setAll(this.getEntityAttrItems(dataTable.getFields(), callback.getAttributes(obj)));
            }
            if (MatrixObjEntity.isApp(dataTable.getEntityType())) {
                if (evt.getButton() == MouseButton.PRIMARY && evt.getClickCount() >= 2) {
                    this.viewDetails(ctrl);
                }
            }
        });
        ContextMenu menu = new ContextMenu();
        if (MatrixObjEntity.isApp(dataTable.getEntityType())) {
            MenuItem viewDetailMI = new MenuItem(LangUtils.getMsg("viewDetails"));
            viewDetailMI.setOnAction(evt -> {
                this.viewDetails(ctrl);
            });
            menu.getItems().add(viewDetailMI);
        }
        MenuItem addItemMI = new MenuItem(LangUtils.getMsg("add"));
        addItemMI.setOnAction(evt -> {
            this.addItem(parent, dataTable.getEntityType(), dataTable.getFields());
        });
        MenuItem editItemMI = new MenuItem(LangUtils.getMsg("edit"));
        editItemMI.setOnAction(evt -> {
            this.editItem(parent, dataTable.getEntityType(), dataTable.getFields(), ctrl);
        });
        MenuItem delItemMI = new MenuItem(LangUtils.getMsg("delete"));
        delItemMI.setOnAction(evt -> {
            this.delItem(dataTable.getEntityType(), ctrl);
        });
        menu.getItems().add(addItemMI);
        menu.getItems().add(editItemMI);
        menu.getItems().add(delItemMI);
        ctrl.getTableView().setContextMenu(menu);
        BdkeJfxUtils.refillAP(this.dataViewAP, ctrl);
    }

    /**
     * @param viewName
     * @return exists
     */
    public boolean viewExist(String viewName) {
        if (null == this.subResultTP.getContent()) {
            return false;
        }
        if (this.subResultTP.getText().equalsIgnoreCase(viewName)) {
            return true;
        }
        return false;
    }

    public void showDetailTab(String viewName, AppEntity parent, ResultDataTable dataTable, Callback callback) {
        subCtrl = (RowDataTableViewCtrl) FXControllerFactory.getFXController(RowDataTableViewCtrl.class);
        subCtrl.loadData(dataTable, callback);
        subCtrl.getTableView().setOnMouseClicked(evt->{
            BaseEntity obj = subCtrl.getTableView().getSelectionModel().getSelectedItem();
            if (null != obj) {
                this.itemAttrPS.getItems().setAll(this.getEntityAttrItems(dataTable.getFields(), callback.getAttributes(obj)));
            }
        });
        MenuItem addItemMI = new MenuItem(LangUtils.getMsg("add"));
        addItemMI.setOnAction(evt -> {
            this.addMessage(parent, dataTable.getFields());
        });
        MenuItem editItemMI = new MenuItem(LangUtils.getMsg("edit"));
        editItemMI.setOnAction(evt -> {
            this.editMessage(parent, dataTable.getFields(), subCtrl);
        });
        MenuItem delItemMI = new MenuItem(LangUtils.getMsg("delete"));
        delItemMI.setOnAction(evt -> {
            this.delMessage(MatrixObjEntity.TYPE_MESSAGE, subCtrl);
        });
        ContextMenu menu = new ContextMenu(addItemMI, editItemMI, delItemMI);
        subCtrl.getTableView().setContextMenu(menu);
        this.subResultTP.setVisible(true);
        this.subResultTP.setText(viewName);
        this.subResultTP.setCollapsible(false);
        this.subResultTP.setContent(subCtrl);

        if (!this.resultSP.getItems().contains(this.subResultTP)) {
            this.resultSP.getItems().add(this.subResultTP);
        }
    }

    public boolean showOrHideDetailAP() {
        if (this.mainSP.getItems().contains(this.itemAttrPS)) {
            this.mainSP.getItems().remove(this.itemAttrPS);
            return false;
        } else {
            this.mainSP.getItems().add(1, this.itemAttrPS);
            return true;
        }
    }

    private void viewDetails(RowDataTableViewCtrl ctrl) {
        AppEntity selected = (AppEntity)ctrl.getTableView().getSelectionModel().getSelectedItem();
        if (null == selected || this.viewExist(selected.getName())) {
            return;
        }
        BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty(LangUtils.getMsg("loading")),
            () -> {
                try {
                    ResultDataTable<MsgEntity> resList = new ResultDataTable<>();
                    List<MsgEntity> dataList = this.retriever.findMessagesByApp(selected.getGid());
                    resList.setList(dataList);

                    List<ResultDataTable.FieldDef> fields = new ArrayList();
                    for (ColumnObject col : MatrixObjEntity.msgMXObject().getColumnList()) {
                        fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                    }
                    resList.setFields(fields);
                    return resList;
                } catch (Exception e) {
                    BdkeJfxUtils.showWarningAlert("Failed to load message data.");
                }
                return null;
            }, (s, r) -> {
                if (s == Worker.State.SUCCEEDED) {
                    if (s == Worker.State.SUCCEEDED) {
                        Platform.runLater(() -> {
                            Callback callback = new Callback() {
                                @Override
                                public void onCallback(TableView tableView) {
                                    ObservableList<MsgEntity> data = FXCollections.observableArrayList(r.getList());
                                    tableView.setItems(data);
                                    TableFilter<MsgEntity> tableFilter = new TableFilter<>(tableView);
                                    ObservableList<TableColumn<MsgEntity, ?>> col = tableView.getColumns();
                                    col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                }

                                @Override
                                public Map<String, String> getAttributes(BaseEntity entity) {
                                    if (null != entity) {
                                        MsgEntity obj = (MsgEntity) entity;
                                        List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                        return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                    }
                                    return new HashMap<>();
                                }
                            };
                            this.showDetailTab(selected.getName()+" "+LangUtils.getMsg("messages"), selected, r, callback);
                        });
                    }
                }
            });
    }

    private void addItem(SimDataHier parent, String type, List<ResultDataTable.FieldDef> fields) {
        addOrEditItem("Add", type, parent, null);
    }

    private void editItem(SimDataHier parent, String type, List<ResultDataTable.FieldDef> fields, RowDataTableViewCtrl ctrl) {
        BaseEntity selected = ctrl.getTableView().getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        addOrEditItem("Edit", type, parent, selected);
    }

    private void delItem(String type, RowDataTableViewCtrl ctrl) {
        BaseEntity selected = ctrl.getTableView().getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        if (BdkeJfxUtils.showConfirmAlertWithResult("Delete selected item?")) {
            handlerService.getHandler(type).delEntity(selected);
            ObservableList<BaseEntity> list = ctrl.getTableView().getItems();
            updateTable(list, selected, "delete");
            ctrl.refreshTable();
        }
    }

    @FXReceiver(name = "EditPopWindowCtrl:sendToMatrix")
    public void handleReceiver(BaseEntity savedEntity) {
        if (null == savedEntity) {
            return;
        }
        if (savedEntity instanceof MsgEntity) {
            ObservableList<BaseEntity> list = subCtrl.getTableView().getItems();
            this.updateTable(list, savedEntity, "update");
            subCtrl.refreshTable();
        } else {
            ObservableList<BaseEntity> list = ctrl.getTableView().getItems();
            this.updateTable(list, savedEntity, "update");
            ctrl.refreshTable();
        }
    }

    private void updateTable(ObservableList<BaseEntity> list, BaseEntity savedEntity, String operate) {
        List<Integer> index = new ArrayList<>();
        Platform.runLater(()->{
            for (int i=0; i<list.size(); i++) {
                if (list.get(i).getGid().equals(savedEntity.getGid())) {
                    list.remove(i);
                    index.add(i);
                    break;
                }
            }
        });
        if ("update".equalsIgnoreCase(operate)) {
            try {
                Thread.sleep(500);  //等待片刻，连续操作TableView的ObservableList，UI同步渲染可能失效
            } catch (Exception e) {
            }
            Platform.runLater(() -> {
                if (index.isEmpty() || index.get(0) == list.size()) {
                    list.add(savedEntity);
                } else {
                    list.add(index.get(0), savedEntity);
                }
            });
        }
    }

    private void addMessage(AppEntity selectParent, List<ResultDataTable.FieldDef> fields) {
        SimDataHier parent = new SimDataHier(Integer.valueOf(selectParent.getGid()), selectParent.getName(), MatrixObjEntity.TYPE_APP);
        parent.setData(selectParent);
        addOrEditItem("Add", MatrixObjEntity.TYPE_MESSAGE, parent, null);
    }

    private void editMessage(AppEntity selectParent, List<ResultDataTable.FieldDef> fields, RowDataTableViewCtrl ctrl) {
        BaseEntity selected = ctrl.getTableView().getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        SimDataHier parent = new SimDataHier(Integer.valueOf(selectParent.getGid()), selectParent.getName(), MatrixObjEntity.TYPE_APP);
        parent.setData(selectParent);
        addOrEditItem("Edit", MatrixObjEntity.TYPE_MESSAGE, parent, selected);
    }

    private void delMessage(String type, RowDataTableViewCtrl ctrl) {
        BaseEntity selected = ctrl.getTableView().getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        if (BdkeJfxUtils.showConfirmAlertWithResult("Delete selected message?")) {
            handlerService.getHandler(type).delEntity(selected);
            ObservableList<BaseEntity> list = ctrl.getTableView().getItems();
            updateTable(list, selected, "delete");
            ctrl.refreshTable();
        }
    }

    /**
     * Edit popup window
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    protected FXRedirectParam addOrEditItem(String operate, String type, SimDataHier parent, BaseEntity entity) {
        FXRedirectParam frp = new FXRedirectParam("EditPopWindowCtrl");
        frp.addParam("operate", operate);
        frp.addParam("type", type);
        frp.addParam("parent", parent);
        frp.addParam("entity", entity);
        return frp;
    }

    /**
     * @param attributes
     * @return items
     */
    private ObservableList<PropertySheet.Item> getEntityAttrItems(List<ResultDataTable.FieldDef> fieldList, Map<String, String> attributes) {
        ObservableList<PropertySheet.Item> itemList = FXCollections.observableArrayList();
        attributes.entrySet().forEach(es -> {
            BeanProperty bp;
            try {
                if (!StringUtils.startsWith(es.getKey(), "#")) {
                    if (Constants.NULL.equalsIgnoreCase(es.getValue())) {
                        es.setValue(Constants.EMPTY);
                    }
                    bp = new JFXTextBeanProperty(es, new PropertyDescriptor(es.getKey(), Map.Entry.class, "getValue", null));
                    bp.setEditable(true);
                    itemList.add(bp);
                }
            } catch (IntrospectionException e) {
            }
        });
        return itemList;
    }
}
