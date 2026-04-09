package com.shforegoer.sim.controller;

import com.hubspot.jinjava.Jinjava;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXReceiver;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.sim.controller.executor.Callback;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.export.ApplicationDO;
import com.shforegoer.sim.model.export.EndSystemDO;
import com.shforegoer.sim.model.export.SwitchDO;
import com.shforegoer.sim.model.export.SwitchNetConfigDO;
import com.shforegoer.sim.service.DataExportService;
import com.shforegoer.sim.service.ModelRetrieverService;
import com.shforegoer.sim.utils.*;
import com.shforegoer.sim.utils.tablefilter.ColumnFilter;
import com.shforegoer.sim.utils.tablefilter.TableFilter;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@FXController(path = "fxml/MenuTreeHiera.fxml")
public class MenuTreeHieraViewCtrl extends FXBaseController {

    private static String staticTemplateFolder = ConfigUtils.getConfigValue("workPath") + "templates/";

    @FXML
    private BorderPane flexBP;

    @FXML
    private Button reloadBTN, topologyBTN, runSimBTN, exportBTN;

    @FXML
    private TreeTableView<SimDataHier> dataHieraTTV;

    @FXML
    private TreeTableColumn<SimDataHier, String> nameCol;

    private MainFrameViewCtrl frameCtrl;

    private ObjectProperty<TestProject> projectProperty;

    private ModelRetrieverService retriever = new ModelRetrieverService();

    private DataExportService exportService = new DataExportService();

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

        this.projectProperty = new SimpleObjectProperty<>();
        initICONs();
        loadData();
    }

    protected void initICONs() {
        this.reloadBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_REFRESH));
        this.topologyBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_VIEW));
        this.exportBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_EXPORT));
//        this.runSimBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_RUN));
    }

    public void loadData() {
        this.dataHieraTTV.setShowRoot(false);
        this.nameCol.setCellValueFactory(param -> {
            return param.getValue().getValue().nameProperty();
        });

        MenuItem viewDetailMI = new MenuItem(LangUtils.getMsg("viewDetails"));
        viewDetailMI.setOnAction(evt -> {
            this.viewDetails();
        });
        MenuItem configsMI = new MenuItem(LangUtils.getMsg("settings"));
        configsMI.setOnAction(evt -> {
            this.configurations();
        });
        Menu vlanMI = new Menu(LangUtils.getMsg("vlanConfig"));
        MenuItem vlanListMI = new MenuItem(LangUtils.getMsg("vlanList"));
        vlanListMI.setOnAction(evt -> {
            this.configVlan();
        });
        Menu macVlan = new Menu(LangUtils.getMsg("macBasedConfig"));
        MenuItem vlanMacMI = new MenuItem(LangUtils.getMsg("macGroup"));
        vlanMacMI.setOnAction(evt -> {
            this.configMacGroup();
        });
        MenuItem vlanGroupMI = new MenuItem(LangUtils.getMsg("groupMapping"));
        vlanGroupMI.setOnAction(evt -> {
            this.configGroupMapping();
        });
        macVlan.getItems().addAll(vlanMacMI, vlanGroupMI);
        vlanMI.getItems().addAll(vlanListMI, macVlan);

        Menu aclMI = new Menu(LangUtils.getMsg("aclConfig"));
        MenuItem basicAclMI = new MenuItem(LangUtils.getMsg("basicAcl"));
        basicAclMI.setOnAction(evt -> {
            this.configACL("Basic");
        });
        MenuItem advAclMI = new MenuItem(LangUtils.getMsg("advanceAcl"));
        advAclMI.setOnAction(evt -> {
            this.configACL("Advance");
        });
        MenuItem macAclMI = new MenuItem(LangUtils.getMsg("linkAcl"));
        macAclMI.setOnAction(evt -> {
            this.configACL("Link");
        });
        aclMI.getItems().addAll(basicAclMI, advAclMI, macAclMI);

        Menu exColMenu = new Menu("Tree");
        MenuItem expandMI = new MenuItem(LangUtils.getMsg("expand"));
        expandMI.setOnAction(evt -> {
            BdkeJfxUtils.expandAll(this.dataHieraTTV.getSelectionModel().getSelectedItem());
        });
        MenuItem collapseMI = new MenuItem(LangUtils.getMsg("collapse"));
        collapseMI.setOnAction(evt -> {
            TreeItem<SimDataHier> item = this.dataHieraTTV.getSelectionModel().getSelectedItem();
            BdkeJfxUtils.collapseAll(item);
            this.dataHieraTTV.getSelectionModel().clearSelection();
            BdkeJfxUtils.selectTreeTableItem(item, this.dataHieraTTV);
        });
        exColMenu.getItems().addAll(expandMI, collapseMI);

        ContextMenu menu = new ContextMenu(exColMenu);
        this.dataHieraTTV.setContextMenu(menu);
        this.dataHieraTTV.setOnContextMenuRequested(evt -> {
            menu.getItems().clear();
            TreeItem<SimDataHier> item = this.dataHieraTTV.getSelectionModel().getSelectedItem();
            if (null != item) {
                SimDataHier data = item.getValue();
                if (MatrixObjEntity.isEndSystem(data.getType())) {
                    menu.getItems().addAll(viewDetailMI, configsMI);

                } else if (MatrixObjEntity.isSwitch(data.getType())) {
                    menu.getItems().addAll(viewDetailMI, vlanMI, aclMI, configsMI);

                } else if ("Category".equalsIgnoreCase(data.getType())) {
                    menu.getItems().addAll(expandMI, collapseMI);
                }
            }
            BdkeJfxUtils.endContextMenuRequest(menu);
        });
    }

    /**
     * export configuration
     */
    public void exportConfig() {
        String path = ConfigUtils.getConfigValue("simConfigDir");
        File file = null;
        if (StringUtils.isEmpty(path)) {
            DirectoryChooser dc = new DirectoryChooser();
            file = dc.showDialog(this.getScene().getWindow());
            if (null == file) {
                return;
            }
        } else {
            file = new File(path);
        }
        this.exportFiles(file);
//        BdkeJfxUtils.showInfoAlert("Export Config to '"+file.getAbsolutePath()+"' finish.");
        BdkeJfxUtils.showInfoAlert("导出配置文件到 '"+file.getAbsolutePath()+"'.");
    }

    /**
     * 导出 xml 配置文件
     * @param file 指定的目录地址
     */
    private void exportFiles(File file) {
        try {
            String configType = ConfigUtils.getConfigValue("configfile.type", "1");
            /**
             * 导出 ether_TopoInfo.xml 配置文件
             */
            List<SwitchDO> switchlist = exportService.findAllSwitches();
            List<EndSystemDO> endsystemlist = exportService.findAllEndSystem();
            Map<String, Object> context = new HashMap<>();
            context.put("switchList", switchlist);
            context.put("endSystemList", endsystemlist);
            context.put("releaseDate", CommonToolUtil.getDatetimeByFormat("MM/dd/yy HH:mm:ss"));
            String targetFilePath = file.getAbsolutePath() + File.separator + "ether_TopoInfo.xml";
            if ("1".equals(configType)) {
                this.writeFile("ether_TopoInfo_template_1.xml", targetFilePath, context);
                String configFilePath = file.getAbsolutePath() + File.separator + "ether_Config.xml";
                this.writeFile("ether_Config_template_1.xml", configFilePath, context);
            } else {
                this.writeFile("ether_TopoInfo_template.xml", targetFilePath, context);
            }
            /**
             * 导出 ether_AppInfo.xml 配置文件
             */
            List<ApplicationDO> appList = exportService.findAllApplications();
            Map<String, Object> appContext = new HashMap<>();
            appContext.put("appList", appList);
            String targetFilePath1 = file.getAbsolutePath() + File.separator + "ether_AppInfo.xml";
            this.writeFile("ether_AppInfo_template.xml", targetFilePath1, appContext);
            /**
             * 导出 SwitchNetConfig.xml 配置文件
             */
            SwitchNetConfigDO netConfig = exportService.findSwitchNetConfig();
            Map<String, Object> netContext = new HashMap<>();
            netContext.put("netConfig", netConfig);
            String targetFilePath2 = file.getAbsolutePath() + File.separator + "SwitchNetConfig.xml";
            this.writeFile("SwitchNetConfig_template.xml", targetFilePath2, netContext);
        } catch (Exception ioe) {
            ioe.printStackTrace();
        }
    }

    private void writeFile(String templateName, String targetPath, Map<String, Object> context) {
        try {
            File f = new File(staticTemplateFolder + templateName);
            Scanner scanner = new Scanner(new FileInputStream(f), "UTF-8");
            String template = scanner.useDelimiter("\\A").next();
            Jinjava jinjava = new Jinjava();
            String result = jinjava.render(template, context);

            Path output = Paths.get(targetPath);
            Files.write(output, result.getBytes("UTF-8"));
        } catch (Exception e) {
        }
    }

    /**
     * 刷新目录树数据
     */
    protected void refresh() {
        TestProject project = this.projectProperty.get();
        try {
            this.frameCtrl.resetWorkspace();
            this.dataHieraTTV.setRoot(this.buildTree(this.loadProjectData()));
            this.dataHieraTTV.setOnMouseClicked(ce -> {
                if (ce.getClickCount() >= 2) {
                    this.viewDetails();
                }
            });
            this.nameCol.setText(project.getProjectName());
        } catch (Exception e) {
            BdkeJfxUtils.showWarningAlert("Failed to load hierarchy menu tree.");
        }
    }

    /**
     * 查询项目的所有数据，准备构建目录树
     * @return  模型的层级化数据
     */
    private ModelRetrieverService.ModelHierarchy loadProjectData() {
        return retriever.findHardwares();
    }

    /**
     * 根据项目的数据构建目录树
     * @param modelHier   项目数据
     * @return  目录树的根节点
     */
    private FilterableTreeItem<SimDataHier> buildTree(ModelRetrieverService.ModelHierarchy modelHier) {
        SimDataHier node = new SimDataHier(modelHier.getId(), modelHier.getName(), modelHier.getType());
        FilterableTreeItem<SimDataHier> root = new FilterableTreeItem<>(node, IconConstant.getIconImageView(IconConstant.IMG_RESOURCE));
        if (CollectionUtils.isNotEmpty(modelHier.getChildren())) {
            root.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_GROUP));
            List<FilterableTreeItem<SimDataHier>> list = new ArrayList<>();
            for (ModelRetrieverService.ModelHierarchy item : modelHier.getChildren()) {
                list.add(buildTree(item));
            }
            root.getInternalChildren().addAll(list);
        }
        return root;
    }

    /**
     * View details of selected item
     * 查看选中记录的详情
     */
    private void viewDetails() {
        TreeItem<SimDataHier> item = this.dataHieraTTV.getSelectionModel().getSelectedItem();
        if (null == item) {
            return;
        }
        SimDataHier selected = item.getValue();
        if (this.frameCtrl.viewExist(selected.getName())) {
            this.frameCtrl.focusWindow();
            return;
        }
        if (MatrixObjEntity.isEndSystem(selected.getType())) {
            BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                    ()->{
                        try {
                            ResultDataTable<AppEntity> resList = new ResultDataTable<>();
                            resList.setEntityType(MatrixObjEntity.TYPE_APP);
                            List<AppEntity> dataList = retriever.findApplicationsByHardware(selected.getName());
                            resList.setList(dataList);

                            List<ResultDataTable.FieldDef> fields = new ArrayList();
                            for (ColumnObject col : MatrixObjEntity.appMXObject().getColumnList()) {
                                fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                            }
                            resList.setFields(fields);
                            return resList;
                        } catch (Exception e) {
                            BdkeJfxUtils.showWarningAlert("Failed to load project data.");
                        }
                        return null;
                    }, (s, r) -> {
                        if (s == Worker.State.SUCCEEDED) {
                            Platform.runLater(() -> {
                                Callback callback = new Callback() {
                                    @Override
                                    public void onCallback(TableView tableView) {
                                        ObservableList<AppEntity> data = FXCollections.observableArrayList(r.getList());
                                        tableView.setItems(data);
                                        TableFilter<AppEntity> tableFilter = new TableFilter<>(tableView);
                                        ObservableList<TableColumn<AppEntity, ?>> col = tableView.getColumns();
                                        col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                    }

                                    @Override
                                    public Map<String, String> getAttributes(BaseEntity entity) {
                                        if (null != entity) {
                                            AppEntity obj = (AppEntity) entity;
                                            List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                            return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                        }
                                        return new HashMap<>();
                                    }
                                };
                                this.frameCtrl.showDetailTab(selected.getName(), selected, r, callback);
                            });
                        }
                    });

        }
        else if (MatrixObjEntity.isSwitch(selected.getType())) {
            BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                    ()->{
                        try {
                            ResultDataTable<SwPortEntity> resList = new ResultDataTable<>();
                            resList.setEntityType(MatrixObjEntity.TYPE_SWPORT);
                            List<SwPortEntity> dataList = retriever.findPortsByHardware(selected.getName(), selected.getType());
                            resList.setList(dataList);

                            List<ResultDataTable.FieldDef> fields = new ArrayList();
                            for (ColumnObject col : MatrixObjEntity.swportMXObject().getColumnList()) {
                                fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                            }
                            resList.setFields(fields);
                            return resList;
                        } catch (Exception e) {
                            BdkeJfxUtils.showWarningAlert("Failed to load project data.");
                        }
                        return null;
                    }, (s, r) -> {
                        if (s == Worker.State.SUCCEEDED) {
                            Platform.runLater(() -> {
                                Callback callback = new Callback() {
                                    @Override
                                    public void onCallback(TableView tableView) {
                                        ObservableList<SwPortEntity> data = FXCollections.observableArrayList(r.getList());
                                        tableView.setItems(data);
                                        TableFilter<SwPortEntity> tableFilter = new TableFilter<>(tableView);
                                        ObservableList<TableColumn<SwPortEntity, ?>> col = tableView.getColumns();
                                        col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                    }

                                    @Override
                                    public Map<String, String> getAttributes(BaseEntity entity) {
                                        if (null != entity) {
                                            SwPortEntity obj = (SwPortEntity) entity;
                                            List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                            return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                        }
                                        return new HashMap<>();
                                    }
                                };
                                this.frameCtrl.showDetailTab(selected.getName(), selected, r, callback);
                            });
                        }
                    });
        }
    }

    /**
     * EndSystem/Switch settings configuration
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    protected FXRedirectParam configurations() {
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        String controller = "";
        if (Constants.ENDSYSTEM.equalsIgnoreCase(selected.getType())) {
            controller = "EndSystemConfigCtrl";
        } else if (Constants.SWITCH.equalsIgnoreCase(selected.getType())) {
            controller = "SwitchConfigCtrl";
        }
        FXRedirectParam frp = new FXRedirectParam(controller);
        frp.addParam("id", selected.getId());
        frp.addParam("name", selected.getName());
        return frp;
    }

    /**
     * 配置 VLAN 信息
     */
    private void configVlan() {
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
            ()->{
                try {
                    ResultDataTable<SwVlanEntity> resList = new ResultDataTable<>();
                    resList.setEntityType(MatrixObjEntity.TYPE_SWVLAN);
                    List<SwVlanEntity> dataList = retriever.findVlanByHardware(selected.getId());
                    resList.setList(dataList);

                    List<ResultDataTable.FieldDef> fields = new ArrayList();
                    for (ColumnObject col : MatrixObjEntity.swvlanMXObject().getColumnList()) {
                        fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                    }
                    resList.setFields(fields);
                    return resList;
                } catch (Exception e) {
                    BdkeJfxUtils.showWarningAlert("Failed to load project data.");
                }
                return null;
            }, (s, r) -> {
                if (s == Worker.State.SUCCEEDED) {
                    Platform.runLater(() -> {
                        Callback callback = new Callback() {
                            @Override
                            public void onCallback(TableView tableView) {
                                ObservableList<SwVlanEntity> data = FXCollections.observableArrayList(r.getList());
                                tableView.setItems(data);
                                TableFilter<SwVlanEntity> tableFilter = new TableFilter<>(tableView);
                                ObservableList<TableColumn<SwVlanEntity, ?>> col = tableView.getColumns();
                                col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                            }

                            @Override
                            public Map<String, String> getAttributes(BaseEntity entity) {
                                if (null != entity) {
                                    SwVlanEntity obj = (SwVlanEntity) entity;
                                    List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                    return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                }
                                return new HashMap<>();
                            }
                        };
                        this.frameCtrl.showDetailTab(selected.getName()+" VLANs", selected, r, callback);
                    });
                }
            });
    }

    /**
     * 配置 MAC Group 列表
     */
    private void configMacGroup() {
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                ()->{
                    try {
                        ResultDataTable<SwVlanMacGroupEntity> resList = new ResultDataTable<>();
                        resList.setEntityType(MatrixObjEntity.TYPE_SWVLAN_MACGROUP);
                        List<SwVlanMacGroupEntity> dataList = retriever.findVlanMacGroupByHardware(selected.getId());
                        resList.setList(dataList);

                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        for (ColumnObject col : MatrixObjEntity.swvlanmacgroupMXObject().getColumnList()) {
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    } catch (Exception e) {
                        BdkeJfxUtils.showWarningAlert("Failed to load mac_group data.");
                    }
                    return null;
                }, (s, r) -> {
                    if (s == Worker.State.SUCCEEDED) {
                        Platform.runLater(() -> {
                            Callback callback = new Callback() {
                                @Override
                                public void onCallback(TableView tableView) {
                                    ObservableList<SwVlanMacGroupEntity> data = FXCollections.observableArrayList(r.getList());
                                    tableView.setItems(data);
                                    TableFilter<SwVlanMacGroupEntity> tableFilter = new TableFilter<>(tableView);
                                    ObservableList<TableColumn<SwVlanMacGroupEntity, ?>> col = tableView.getColumns();
                                    col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                }

                                @Override
                                public Map<String, String> getAttributes(BaseEntity entity) {
                                    if (null != entity) {
                                        SwVlanMacGroupEntity obj = (SwVlanMacGroupEntity) entity;
                                        List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                        return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                    }
                                    return new HashMap<>();
                                }
                            };
                            this.frameCtrl.showDetailTab(selected.getName()+" MACGroup", selected, r, callback);
                        });
                    }
                });
    }

    /**
     * 配置MAC Group与VLAN的映射关系
     */
    private void configGroupMapping() {
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                ()->{
                    try {
                        ResultDataTable<SwVlanGroupMappingEntity> resList = new ResultDataTable<>();
                        resList.setEntityType(MatrixObjEntity.TYPE_SWVLAN_GROUPMAP);
                        List<SwVlanGroupMappingEntity> dataList = retriever.findVlanGroupMappingByHardware(selected.getId());
                        resList.setList(dataList);

                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        for (ColumnObject col : MatrixObjEntity.swvlangroupmapMXObject().getColumnList()) {
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    } catch (Exception e) {
                        BdkeJfxUtils.showWarningAlert("Failed to load group_mapping data.");
                    }
                    return null;
                }, (s, r) -> {
                    if (s == Worker.State.SUCCEEDED) {
                        Platform.runLater(() -> {
                            Callback callback = new Callback() {
                                @Override
                                public void onCallback(TableView tableView) {
                                    ObservableList<SwVlanGroupMappingEntity> data = FXCollections.observableArrayList(r.getList());
                                    tableView.setItems(data);
                                    TableFilter<SwVlanGroupMappingEntity> tableFilter = new TableFilter<>(tableView);
                                    ObservableList<TableColumn<SwVlanGroupMappingEntity, ?>> col = tableView.getColumns();
                                    col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                }

                                @Override
                                public Map<String, String> getAttributes(BaseEntity entity) {
                                    if (null != entity) {
                                        SwVlanGroupMappingEntity obj = (SwVlanGroupMappingEntity) entity;
                                        List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                        return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                    }
                                    return new HashMap<>();
                                }
                            };
                            this.frameCtrl.showDetailTab(selected.getName()+" GroupMapping", selected, r, callback);
                        });
                    }
                });
    }

    /**
     * 配置 ACL
     */
    private void configACL(String type) {
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                ()->{
                    try {
                        ResultDataTable<SwAclEntity> resList = new ResultDataTable<>();
                        List<SwAclEntity> dataList = retriever.findAclConfigsByHardware(selected.getId(), type);
                        resList.setList(dataList);
                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        List<ColumnObject> columns;
                        if ("Advance".equals(type)) {
                            resList.setEntityType(MatrixObjEntity.TYPE_SWADVACL);
                            columns = MatrixObjEntity.swAdvanceAclMXObject().getColumnList();
                        } else if ("Link".equals(type)) {
                            resList.setEntityType(MatrixObjEntity.TYPE_SWMACACL);
                            columns = MatrixObjEntity.swMacAclMXObject().getColumnList();
                        } else {
                            resList.setEntityType(MatrixObjEntity.TYPE_SWBASICACL);
                            columns = MatrixObjEntity.swBasicAclMXObject().getColumnList();
                        }
                        for (ColumnObject col : columns) {
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    } catch (Exception e) {
                        BdkeJfxUtils.showWarningAlert("Failed to load project data.");
                    }
                    return null;
                }, (s, r) -> {
                    if (s == Worker.State.SUCCEEDED) {
                        Platform.runLater(() -> {
                            Callback callback = new Callback() {
                                @Override
                                public void onCallback(TableView tableView) {
                                    ObservableList<SwAclEntity> data = FXCollections.observableArrayList(r.getList());
                                    tableView.setItems(data);
                                    TableFilter<SwAclEntity> tableFilter = new TableFilter<>(tableView);
                                    ObservableList<TableColumn<SwAclEntity, ?>> col = tableView.getColumns();
                                    col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                }

                                @Override
                                public Map<String, String> getAttributes(BaseEntity entity) {
                                    if (null != entity) {
                                        SwAclEntity obj = (SwAclEntity) entity;
                                        List<String> fields = r.getFields().stream().map(ResultDataTable.FieldDef::getName).collect(Collectors.toList());
                                        return CommonToolUtil.getDeclaredFields(obj.getClass(), obj, fields);
                                    }
                                    return new HashMap<>();
                                }
                            };
                            this.frameCtrl.showDetailTab(selected.getName() + " " + type + " ACL", selected, r, callback);
                        });
                    }
                });
    }

    /**
     * reload menu tree hierarchy
     */
    public void reload() {
        if (BdkeJfxUtils.showConfirmAlertWithResult("Reload project data?")) {
            this.refresh();
        }
    }

    /**
     * show the topology of devices
     */
    public void showTopo() {
        this.showTopology();
    }

    @FXML
    @FXRedirect(close = false)  //popup window
    protected FXRedirectParam showTopology() {
        FXRedirectParam frp = new FXRedirectParam("TopologyCtrl");
        return frp;
    }

    /**
     * start simulation
     */
    public void runSim() {
        this.frameCtrl.executeSim();
    }

    @FXReceiver(name = "NewProjectCtrl:sendToNav")
    public void handleReceiver(String name) {
        this.projectProperty.set(this.frameCtrl.getCurrentProject());
        System.out.println("NewProjectCtrl:sendToNav -> MenuTreeHieraViewCtrl: " + name);
        this.frameCtrl.resetWorkspace();
        this.refresh();
    }

    @FXReceiver(name = "ProjectManageCtrl:sendToNav")
    public void handleReceiver2(String name) {
        this.projectProperty.set(this.frameCtrl.getCurrentProject());
        System.out.println("ProjectManageCtrl:sendToNav -> MenuTreeHieraViewCtrl: " + name);
        this.frameCtrl.resetWorkspace();
        this.refresh();
    }

    @FXReceiver(name = "MainViewCtrl:sendToNav")
    public void handleReceiver3(String name) {
        System.out.println("MainViewCtrl:sendToNav -> MenuTreeHieraViewCtrl: " + name);
        this.refresh();
    }

    @FXReceiver(name = "MainViewCtrl:sendToNav2")
    public void handleReceiver4(String name) {
        this.projectProperty.set(this.frameCtrl.getCurrentProject());
        System.out.println("MainViewCtrl:sendToNav2 -> MenuTreeHieraViewCtrl: " + name);
        this.frameCtrl.resetWorkspace();
        this.refresh();
    }

    public void setFrameCtrl(MainFrameViewCtrl frameCtrl) {
        this.frameCtrl = frameCtrl;
        this.projectProperty.set(this.frameCtrl.getCurrentProject());
    }

}
