package com.shforegoer.sim.controller.executor;

import com.hubspot.jinjava.Jinjava;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXReceiver;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.BaseModel;
import com.shforegoer.sim.model.PO.ExecutionPO;
import com.shforegoer.sim.model.PO.SimConfigPO;
import com.shforegoer.sim.model.PO.SimMessagePO;
import com.shforegoer.sim.model.enums.PortBondEnum;
import com.shforegoer.sim.model.export.ApplicationDO;
import com.shforegoer.sim.model.export.EndSystemDO;
import com.shforegoer.sim.model.export.SwitchDO;
import com.shforegoer.sim.model.export.SwitchNetConfigDO;
import com.shforegoer.sim.service.*;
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
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.stream.Collectors;

@FXController(path = "fxml/executor/ExeMenuTreeHiera.fxml")
public class ExeMenuTreeHieraViewCtrl extends FXBaseController {
    private static String staticTemplateFolder = System.getProperty("user.dir") + "/templates/";
    private static Integer MAX_TABS = 8;

    @FXML
    private BorderPane flexBP;

    @FXML
    private Button backBTN, importBTN, exportBTN, topologyBTN;

    @FXML
    private TreeTableView<SimDataHier> dataHieraTTV;

    @FXML
    private TreeTableColumn<SimDataHier, String> nameCol;

    private ExeMainFrameViewCtrl frameCtrl;

    private ObjectProperty<TestProject> projectProperty;

    private File resultDir;

    private ModelRetrieverService retriever = new ModelRetrieverService();

    private SimulationService simService = new SimulationService();

    private StatisticService statService = new StatisticService();

    private DataExportService exportService = new DataExportService();

    private ReportExportService reportService = new ReportExportService();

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
        if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
            staticTemplateFolder = ConfigUtils.getConfigValue("workPath") + "templates/";
        }
        initICONs();
        loadData();
    }

    @Override
    public void onShow() throws Exception {
        this.refresh();
    }

    protected void initICONs() {
//        this.backBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_BACK));
        this.importBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_IMPORT));
//        this.exportBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_EXPORT));
        this.topologyBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_VIEW));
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
        MenuItem configsMI = new MenuItem("View Config");
        configsMI.setOnAction(evt -> {
            this.configurations();
        });
        MenuItem deleteMI = new MenuItem(LangUtils.getMsg("delete"));
        deleteMI.setOnAction(evt -> {
            this.deleteSim();
        });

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
                if ("Chart".equals(data.getType())) {
                    menu.getItems().addAll(viewDetailMI);

                } else if ("Category".equalsIgnoreCase(data.getType())) {
                    menu.getItems().addAll(expandMI, collapseMI);
                    if (data.getName().equalsIgnoreCase("Simulation Result")
                            || data.getName().equalsIgnoreCase("仿真结果")) {
                        Menu repMI = new Menu(LangUtils.getMsg("exportReport"));
                        MenuItem flowMI = new MenuItem(LangUtils.getMsg("flowControl"));
                        flowMI.setOnAction(evt1 -> {
                            selection("FlowControl");
                        });
                        MenuItem prioMI = new MenuItem(LangUtils.getMsg("priorityQueue"));
                        prioMI.setOnAction(evt1 -> {
                            selection("PriorityQueue");
                        });
                        MenuItem portBmMI = new MenuItem(LangUtils.getMsg("portBondMode"));
                        portBmMI.setOnAction(evt1 -> {
                            selection("PortBondMode");
                        });
                        repMI.getItems().addAll(flowMI, prioMI, portBmMI);

                        menu.getItems().addAll(repMI);
                    }

                } else if ("Simulation".equalsIgnoreCase(data.getType())) {
                    List<TreeItem<SimDataHier>> simList = this.dataHieraTTV.getRoot().getChildren().get(0).getChildren();
                    Integer lastItemId = simList.get(simList.size() - 1).getValue().getId();
                    if (lastItemId == data.getId()) {
                        MenuItem strategyMI = new MenuItem(LangUtils.getMsg("exportStrategy"));
                        strategyMI.setOnAction(evt1 -> {
                            exportStrategy(data.getId());
                        });
                        menu.getItems().addAll(expandMI, collapseMI, strategyMI, deleteMI);
                    } else {
                        menu.getItems().addAll(expandMI, collapseMI, deleteMI);
                    }
                }
            }
            BdkeJfxUtils.endContextMenuRequest(menu);
        });
        this.dataHieraTTV.setOnMouseClicked(ce->{
            if (ce.getClickCount() >= 2) {
                this.viewDetails();
            }
        });
    }

    /**
     * Selection popup window
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    protected FXRedirectParam selection(String type) {
        FXRedirectParam frp = new FXRedirectParam("ExeSimulationListCtrl");
        frp.addParam("type", type);
        return frp;
    }

    @FXReceiver(name = "ExeSimulationListCtrl:sendToExeMenu")
    public void handleReceiver(List<String> simIdList) {
        if (CollectionUtils.isEmpty(simIdList)) {
            return;
        }
        System.out.println("ExeSimulationListCtrl:sendToMenu -> ExeMenuTreeHieraViewCtrl: " + simIdList.get(0));
        String type = simIdList.remove(0);
        if ("import".equals(type)) {
            if (simIdList.size() > 1) {
                BdkeJfxUtils.showWarningAlert("Please select no more than 1 execution.");
                return;
            }
            ExecutionPO exec = null;
            if (CollectionUtils.isEmpty(simIdList)) {
                exec = simService.startExecution();
            } else {
                exec = simService.findExecutionById(Integer.valueOf(simIdList.get(0)));
            }
            simService.collectSimResults(exec, resultDir, false);
            frameCtrl.refreshMenuTree();
//            BdkeJfxUtils.showInfoAlert("Import simulation files success.");
            BdkeJfxUtils.showInfoAlert("仿真结果文件导入完成.");
        } else {
            DirectoryChooser dc = new DirectoryChooser();
            File file = dc.showDialog(this.getScene().getWindow());
            if (null == file) {
                return;
            }
            if (simIdList.size() < 1) {
                return;
            }
            // 转换仿真ID数据类型并按正序排列
            List<Integer> simIdIntList = simIdList.stream().map(Integer::parseInt).sorted().collect(Collectors.toList());
            try {
                List expVOs = new ArrayList();
                if ("FlowControl".equals(type)) {
                    String srcFilePath = staticTemplateFolder + "export_FlowControl.docx";
                    String dstFilePath = file.getAbsolutePath() + File.separator + "FlowControl Report.docx";
                    FileUtils.copyFile(srcFilePath, dstFilePath);
                    MyWordUtil myWord = new MyWordUtil(dstFilePath);
                    this.fillSimulationConfig(myWord, simIdIntList.get(0));

                    for (Integer sim : simIdIntList) {
                        List<SimConfigPO> configs = this.simService.findSimulationConfigsByExeId(sim);
                        List<StatisticPortEntity> portStatList = this.statService.findStatisticPortByExec(sim, null);
                        Map<String, StatisticPortEntity> portStatMap = new HashMap<>();
                        for (StatisticPortEntity tmp : portStatList) {
                            String key = tmp.getHardware()+"#"+tmp.getPortindex();
                            portStatMap.put(key, tmp);
                        }

                        for (SimConfigPO tmp : configs) {
                            ExportConfigVO vo = new ExportConfigVO(sim, tmp.getHardware(), tmp.getPort());
                            String flowcontrol;
                            StringBuilder fc = new StringBuilder();
                            if (1 == tmp.getLfc()) {
                                fc.append("lfc\n").append("thh=").append(tmp.getLfcthh()).append(", thl=").append(tmp.getLfcthl());
                                flowcontrol = fc.toString();
                            }
                            else {
                                fc.append("pfc=").append(tmp.getPfc()).append("\nthh0=").append(tmp.getPfcthh0())
                                        .append(", thl0=").append(tmp.getPfcthl0())
                                        .append("\nthh1=").append(tmp.getPfcthh1())
                                        .append(", thl1=").append(tmp.getPfcthl1())
                                        .append("\nthh2=").append(tmp.getPfcthh2())
                                        .append(", thl2=").append(tmp.getPfcthl2())
                                        .append("\nthh3=").append(tmp.getPfcthh3())
                                        .append(", thl3=").append(tmp.getPfcthl3());
                                flowcontrol = fc.toString();
                            }
                            vo.setFlowcontrol(flowcontrol);
                            String key = tmp.getHardware()+"#"+(StringUtils.isBlank(tmp.getPort()) ? "0" : tmp.getPort());
                            StatisticPortEntity portStat = portStatMap.get(key);
                            if (null == portStat && Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                                portStat = portStatMap.get(tmp.getHardware()+"#1");
                            }
                            if (null != portStat) {
                                String bandwidth = portStat.getReceivebandwidth().compareTo(portStat.getSendbandwidth()) > 0 ?
                                        portStat.getReceivebandwidth() : portStat.getSendbandwidth();
                                vo.setBandwidth(bandwidth);
                                if (portStat.getDropnum().equals("0")) {
                                    vo.setLossrate("0.00%");
                                } else {
                                    Double dropRate = Double.valueOf(portStat.getDropnum()) * 100 / (Integer.valueOf(portStat.getSendnum()) + Integer.valueOf(portStat.getReceivenum()));
                                    vo.setLossrate(CommonToolUtil.formatBound(dropRate, 2) + "%");
                                }
                            }
                            expVOs.add(vo);
                        }
                    }
                    XWPFTable configTable = myWord.getTable(3);
                    myWord.writeDataListToTable(configTable, expVOs, 1, "com.shforegoer.sim.model.ExportConfigVO");

                    myWord.saveAndClose(null, true);
//                    BdkeJfxUtils.showInfoAlert("Export FlowControl report finish.");
                    BdkeJfxUtils.showInfoAlert("导出流量控制分析报告成功.");
                }
                else if ("PriorityQueue".equals(type)) {
                    String srcFilePath = staticTemplateFolder + "export_PriorityQueue.docx";
                    String dstFilePath = file.getAbsolutePath() + File.separator + "PriorityQueue Report.docx";
                    FileUtils.copyFile(srcFilePath, dstFilePath);
                    MyWordUtil myWord = new MyWordUtil(dstFilePath);
                    this.fillSimulationConfig(myWord, simIdIntList.get(0));

                    for (Integer sim : simIdIntList) {
                        List<SimConfigPO> configs = this.simService.findSimulationConfigsByExeId(sim);
                        List<StatisticMsgEntity> msgStatList = this.statService.findStatisticMsgByExec(sim);
                        Map<String, List<StatisticMsgEntity>> msgStatMap = new HashMap<>();
                        for (StatisticMsgEntity tmp : msgStatList) {
                            String key = tmp.getSendes();
                            List<StatisticMsgEntity> tmpList = msgStatMap.get(key);
                            if (null == tmpList) {
                                tmpList = new ArrayList<>();
                                msgStatMap.put(key, tmpList);
                            }
                            tmpList.add(tmp);
                        }
                        for (SimConfigPO tmp : configs) {
                            if (Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                                ExportConfigVO vo = new ExportConfigVO(sim, tmp.getHardware(), tmp.getPort());
                                vo.setPriority(tmp.getPriority());
                                vo.setSenddelay("—");
                                List<StatisticMsgEntity> msgList = msgStatMap.get(tmp.getHardware());
                                if (CollectionUtils.isNotEmpty(msgList)) {
                                    Double time = 0.0d;
                                    for (StatisticMsgEntity item : msgList) {
                                        time = time + Double.valueOf(item.getSendschdelay())
                                                + Double.valueOf(item.getSendbufdelay())
                                                + Double.valueOf(item.getSendportdelay());
                                    }
                                    vo.setSenddelay(CommonToolUtil.formatBound(time / msgList.size(), 3));
                                }
                                expVOs.add(vo);
                            }
                        }
                    }
                    XWPFTable configTable = myWord.getTable(3);
                    myWord.writeDataListToTable(configTable, expVOs, 1, "com.shforegoer.sim.model.ExportConfigVO");

                    myWord.saveAndClose(null, true);
//                    BdkeJfxUtils.showInfoAlert("Export PriorityQueue report finish.");
                    BdkeJfxUtils.showInfoAlert("导出优先级队列设置分析报告成功.");
                }
                else if ("PortBondMode".equals(type)) {
                    String srcFilePath = staticTemplateFolder + "export_PortBondMode.docx";
                    String dstFilePath = file.getAbsolutePath() + File.separator + "PortBondMode Report.docx";
                    FileUtils.copyFile(srcFilePath, dstFilePath);
                    MyWordUtil myWord = new MyWordUtil(dstFilePath);
                    this.fillSimulationConfig(myWord, simIdIntList.get(0));

                    for (Integer sim : simIdIntList) {
                        List<SimConfigPO> configs = this.simService.findSimulationConfigsByExeId(sim);
                        List<StatisticPortEntity> portStatList = this.statService.findStatisticPortByExec(sim, null);
                        List<StatisticMsgEntity> msgStatList = this.statService.findStatisticMsgByExec(sim);
                        Map<String, StatisticPortEntity> portStatMap = new HashMap<>();
                        for (StatisticPortEntity tmp : portStatList) {
                            String key = tmp.getHardware()+"#"+tmp.getPortindex();
                            portStatMap.put(key, tmp);
                        }
                        Map<String, List<StatisticMsgEntity>> msgStatMap = new HashMap<>();
                        for (StatisticMsgEntity tmp : msgStatList) {
                            String key = tmp.getSendes();
                            List<StatisticMsgEntity> tmpList = msgStatMap.get(key);
                            if (null == tmpList) {
                                tmpList = new ArrayList<>();
                                msgStatMap.put(key, tmpList);
                            }
                            tmpList.add(tmp);
                        }
                        for (SimConfigPO tmp : configs) {
                            if (Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                                ExportConfigVO vo = new ExportConfigVO(sim, tmp.getHardware(), tmp.getPort());
                                PortBondEnum bondEnum = PortBondEnum.findByCode(tmp.getPortbond().toString());
                                vo.setPortbond(bondEnum.getCode()+"-"+bondEnum.getName());
                                String key = tmp.getHardware()+"#"+(StringUtils.isBlank(tmp.getPort()) ? "0" : tmp.getPort());
                                StatisticPortEntity portStat = portStatMap.get(key);
                                if (null == portStat && Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                                    portStat = portStatMap.get(tmp.getHardware()+"#1");
                                }
                                if (null != portStat) {
                                    String bandwidth = portStat.getReceivebandwidth().compareTo(portStat.getSendbandwidth()) > 0 ?
                                            portStat.getReceivebandwidth() : portStat.getSendbandwidth();
                                    vo.setBandwidth(bandwidth);
                                    List<StatisticMsgEntity> tmpList = msgStatMap.get(tmp.getHardware());
                                    if (CollectionUtils.isEmpty(tmpList)) {
                                        vo.setSenddelay("—");
                                    } else {
                                        Double sum = 0.0d;
                                        for (StatisticMsgEntity tmpMsg : tmpList) {
                                            sum = sum + Double.valueOf(tmpMsg.getSendschdelay())
                                                    + Double.valueOf(tmpMsg.getSendbufdelay())
                                                    + Double.valueOf(tmpMsg.getSendportdelay());
                                        }
                                        vo.setSenddelay(CommonToolUtil.formatBound(sum / tmpList.size(), 3));
                                    }
                                }
                                expVOs.add(vo);
                            }
                        }
                    }
                    XWPFTable configTable = myWord.getTable(3);
                    myWord.writeDataListToTable(configTable, expVOs, 1, "com.shforegoer.sim.model.ExportConfigVO");

                    myWord.saveAndClose(null, true);
//                    BdkeJfxUtils.showInfoAlert("Export PortBondMode report finish.");
                    BdkeJfxUtils.showInfoAlert("导出端口绑定模式分析报告.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Export strategy of the latest sim execution
     * @param exeId
     */
    protected void exportStrategy(Integer exeId) {
        DirectoryChooser dc = new DirectoryChooser();
        File file = dc.showDialog(this.getScene().getWindow());
        if (null == file) {
            return;
        }
        try {
            String srcFilePath = staticTemplateFolder + "export_Strategy.docx";
            String dstFilePath = file.getAbsolutePath() + File.separator + "Strategy Report.docx";
            FileUtils.copyFile(srcFilePath, dstFilePath);
            MyWordUtil myWord = new MyWordUtil(dstFilePath);
            this.fillSimulationConfig(myWord, exeId);
            List expVOs = new ArrayList();
            List<SimMessagePO> messages = this.simService.findSimulationMsgsByExeId(exeId);

            List<StatisticMsgEntity> msgStatList = this.statService.findStatisticMsgByExec(exeId);
            Map<String, StatisticMsgEntity> msgStatMap = new HashMap<>();
            for (StatisticMsgEntity tmp : msgStatList) {
                msgStatMap.put(tmp.getMessage(), tmp);
            }

            for (SimMessagePO tmp : messages) {
                if ("RX".equalsIgnoreCase(tmp.getDirection())) {
                    continue;
                }
                ExportConfigVO vo = new ExportConfigVO(exeId, tmp.getMessage());
                vo.setPriority(String.valueOf(tmp.getPriority()));
                StatisticMsgEntity msgStat = msgStatMap.get(tmp.getMessage());
                if (null != msgStat) {
                    vo.setSendes(msgStat.getSendes());
                    vo.setSwitchlist(msgStat.getSwitchname());
                    vo.setRecves(msgStat.getRecves());
                    vo.setDelay(msgStat.getEndtoenddelay());
                }
                expVOs.add(vo);
            }
            XWPFTable configTable = myWord.getTable(3);
            myWord.writeDataListToTable(configTable, expVOs, 1, "com.shforegoer.sim.model.ExportConfigVO");

            myWord.saveAndClose(null, true);
//            BdkeJfxUtils.showInfoAlert("Export Strategy report finish.");
            BdkeJfxUtils.showInfoAlert("导出策略分析报告.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 填充仿真配置信息表，包括终端表、交换机表、应用消息表
     * @param myWord
     * @param exeId
     */
    protected void fillSimulationConfig(MyWordUtil myWord, Integer exeId) {
        try {
            List esList = new ArrayList<>();
            List swList = new ArrayList<>();
            List msgList = new ArrayList();
            List<ExportHardwareVO> hwList = reportService.findHardwares(exeId);
            List<ExportMessageVO> messageList = reportService.findMessages(exeId);
            for (ExportHardwareVO tmp : hwList) {
                if (Constants.SWITCH.equals(tmp.getType())) {
                    swList.add(tmp);
                } else {
                    esList.add(tmp);
                }
            }
            msgList.addAll(messageList);
            XWPFTable esTable = myWord.getTable(0);
            XWPFTable swTable = myWord.getTable(1);
            XWPFTable msgTable = myWord.getTable(2);
            myWord.writeDataListToTable(esTable, esList, 1, "com.shforegoer.sim.model.ExportHardwareVO");
            myWord.writeDataListToTable(swTable, swList, 1, "com.shforegoer.sim.model.ExportHardwareVO");
            myWord.writeDataListToTable(msgTable, msgList, 1, "com.shforegoer.sim.model.ExportMessageVO");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 刷新目录树数据
     */
    protected void refresh() {
        TestProject project = this.projectProperty.get();
        try {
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
     * 查询项目的所有仿真运行数据，准备构建目录树
     * 按执行时间倒序排列
     * @return  模型的层级化数据
     */
    private ModelRetrieverService.ModelHierarchy loadProjectData() {
        BaseModel rt = new BaseModel("Root", "Root");
        ModelRetrieverService.ModelHierarchy root = new ModelRetrieverService.ModelHierarchy(rt);

        ModelRetrieverService.ModelHierarchy simTree = findSimulations();
        List<ModelRetrieverService.ModelHierarchy> children = new ArrayList<>();
        children.add(simTree);
        root.setChildren(children);
        return root;
    }

    private ModelRetrieverService.ModelHierarchy findSimulations() {
//        BaseModel rt = new BaseModel("Simulation Result", "Category");
        BaseModel rt = new BaseModel("仿真结果", "Category");
        ModelRetrieverService.ModelHierarchy root = new ModelRetrieverService.ModelHierarchy(rt);
        List<ModelRetrieverService.ModelHierarchy> children = new ArrayList<>();

        List<ExecutionPO> execList = this.simService.findAllExecutions();
        for (ExecutionPO exec : execList) {
            BaseModel model = new BaseModel(exec.getId(), exec.getName(), "Simulation");
            model.setId(exec.getId());
            ModelRetrieverService.ModelHierarchy sim = new ModelRetrieverService.ModelHierarchy(model);
            sim.setChildren(findStatisticResult(exec.getId()));
            children.add(sim);
        }
        root.setChildren(children);
        return root;
    }

    private List<ModelRetrieverService.ModelHierarchy> findStatisticResult(Integer id) {
        List<ModelRetrieverService.ModelHierarchy> children = new ArrayList<>();
//        ModelRetrieverService.ModelHierarchy sim1 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "Link_EndSystem_statistic_"+id, "Chart"));
//        ModelRetrieverService.ModelHierarchy sim2 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "Link_Switch_statistic_"+id, "Chart"));
//        ModelRetrieverService.ModelHierarchy sim3 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "Message_delay_"+id, "Chart"));
        ModelRetrieverService.ModelHierarchy sim1 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "链路分析(终端)_"+id, "Chart"));
        ModelRetrieverService.ModelHierarchy sim2 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "链路分析(交换机)_"+id, "Chart"));
        ModelRetrieverService.ModelHierarchy sim3 = new ModelRetrieverService.ModelHierarchy(new BaseModel(id, "消息延迟分析_"+id, "Chart"));
        children.add(sim1);
        children.add(sim2);
        children.add(sim3);
        return children;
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
            if (modelHier.getName().equalsIgnoreCase("Simulation Result")) {
                root.setExpanded(true);
            }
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
     */
    private void viewDetails() {
        TreeItem<SimDataHier> item = this.dataHieraTTV.getSelectionModel().getSelectedItem();
        if (null == item) {
            return;
        }
        SimDataHier selected = item.getValue();
        if (this.frameCtrl.viewExist(selected.getName())) {
            return;
        }
        if (this.frameCtrl.getMatrixTP().getTabs().size() > MAX_TABS) {
            BdkeJfxUtils.showWarningAlert("Can't open more than " + MAX_TABS + " data viewers.");
            return;
        }

        if (selected.getName().contains("_EndSystem") || selected.getName().contains("终端")) {
            BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                    ()->{
                        ResultDataTable<StatisticPortEntity> resList = new ResultDataTable<>();
                        resList.setEntityType(MatrixObjEntity.TYPE_CHART_PORT);
                        List<StatisticPortEntity> dataList = statService.findStatisticPortByExec(selected.getId(), Constants.ENDSYSTEM);
                        resList.setList(dataList);
                        resList.setExecId(selected.getId());

                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        List<ColumnObject> columns = MatrixObjEntity.chartPortMXObject().getColumnList();
                        for (ColumnObject col : columns) {
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    }, (s, r) -> {
                        if (s == Worker.State.SUCCEEDED) {
                            Platform.runLater(() -> {
                                if (null == r) {
                                    BdkeJfxUtils.showWarningAlert("No data");
                                } else {
                                    Callback callback = new Callback() {
                                        @Override
                                        public void onCallback(TableView tableView) {
                                            ObservableList<StatisticPortEntity> data = FXCollections.observableArrayList(r.getList());
                                            tableView.setItems(data);
                                            TableFilter<StatisticPortEntity> tableFilter = new TableFilter<>(tableView);
                                            ObservableList<TableColumn<StatisticPortEntity, ?>> col = tableView.getColumns();
                                            col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                        }
                                    };
                                    this.frameCtrl.showDetailTab(selected.getName(), r, callback);
                                }
                            });
                        }
                    });
        }
        else if (selected.getName().contains("_Switch") || selected.getName().contains("交换机")) {
            BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                    ()->{
                        ResultDataTable<StatisticPortEntity> resList = new ResultDataTable<>();
                        resList.setEntityType(MatrixObjEntity.TYPE_CHART_PORT);
                        List<StatisticPortEntity> dataList = statService.findStatisticPortByExec(selected.getId(), Constants.SWITCH);
                        resList.setList(dataList);
                        resList.setExecId(selected.getId());

                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        List<ColumnObject> columns = MatrixObjEntity.chartPortMXObject().getColumnList();
                        for (ColumnObject col : columns) {
                            //交换机不显示发送包数量和接收包数量这两列
                            if (col.getName().equals("SENDPKTNUM") || col.getName().equals("RECVPKTNUM")) {
                                continue;
                            }
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    }, (s, r) -> {
                        if (s == Worker.State.SUCCEEDED) {
                            Platform.runLater(() -> {
                                if (null == r) {
                                    BdkeJfxUtils.showWarningAlert("No data");
                                } else {
                                    Callback callback = new Callback() {
                                        @Override
                                        public void onCallback(TableView tableView) {
                                            ObservableList<StatisticPortEntity> data = FXCollections.observableArrayList(r.getList());
                                            tableView.setItems(data);
                                            TableFilter<StatisticPortEntity> tableFilter = new TableFilter<>(tableView);
                                            ObservableList<TableColumn<StatisticPortEntity, ?>> col = tableView.getColumns();
                                            col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                        }
                                    };
                                    this.frameCtrl.showDetailTab(selected.getName(), r, callback);
                                }
                            });
                        }
                    });
        }
        else if (selected.getName().startsWith("Message_delay") || selected.getName().startsWith("消息延迟")) {
            BdkeJfxUtils.showWorkerAlert(new SimpleStringProperty("Loading Details..."),
                    ()->{
                        ResultDataTable<StatisticMsgEntity> resList = new ResultDataTable<>();
                        resList.setEntityType(MatrixObjEntity.TYPE_CHART_MSG);
                        List<StatisticMsgEntity> dataList = statService.findStatisticMsgByExec(selected.getId());
                        resList.setList(dataList);
                        resList.setExecId(selected.getId());

                        List<ResultDataTable.FieldDef> fields = new ArrayList();
                        List<ColumnObject> columns = MatrixObjEntity.chartMessageMXObject().getColumnList();
                        for (ColumnObject col : columns) {
                            fields.add(new ResultDataTable.FieldDef(col.getName().toLowerCase(), col.getDesc(), col.getType()));
                        }
                        resList.setFields(fields);
                        return resList;
                    }, (s, r) -> {
                        if (s == Worker.State.SUCCEEDED) {
                            Platform.runLater(() -> {
                                if (null == r) {
                                    BdkeJfxUtils.showWarningAlert("No data");
                                } else {
                                    Callback callback = new Callback() {
                                        @Override
                                        public void onCallback(TableView tableView) {
                                            ObservableList<StatisticMsgEntity> data = FXCollections.observableArrayList(r.getList());
                                            tableView.setItems(data);
                                            TableFilter<StatisticMsgEntity> tableFilter = new TableFilter<>(tableView);
                                            ObservableList<TableColumn<StatisticMsgEntity, ?>> col = tableView.getColumns();
                                            col.forEach(e -> tableFilter.filterColumn(e, ColumnFilter.COLUMN_TYPE_REGULAR));
                                        }
                                    };
                                    this.frameCtrl.showDetailTab(selected.getName(), r, callback);
                                }
                            });
                        }
                    });
        }
    }

    private void deleteSim() {
        TreeItem<SimDataHier> item = this.dataHieraTTV.getSelectionModel().getSelectedItem();
        if (null == item) {
            return;
        }
//        if (BdkeJfxUtils.showConfirmAlertWithResult("Delete selected result?")) {
        if (BdkeJfxUtils.showConfirmAlertWithResult("删除该仿真结果?")) {
            simService.cancelExecution(item.getValue().getId());
            this.refresh();
        }
    }

    /**
     * EndSystem parameters configuration
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    protected FXRedirectParam configurations() {
        FXRedirectParam frp = new FXRedirectParam("EndSystemConfigCtrl");
        SimDataHier selected = this.dataHieraTTV.getSelectionModel().getSelectedItem().getValue();
        frp.addParam("name", selected.getName());
        return frp;
    }

    /**
     * close popup executor window
     */
    public void backSpace() {
        this.frameCtrl.resetWorkspace();
        this.frameCtrl.closeStage();
    }

    /**
     * import simulation result files
     */
    public void importResult() {
        DirectoryChooser dc = new DirectoryChooser();
        resultDir = null;
        resultDir = dc.showDialog(this.getScene().getWindow());
        if (null == resultDir) {
            return;
        }
        selection("import");
    }

    /**
     * export configuration
     */
    public void exportConfig() {
        DirectoryChooser dc = new DirectoryChooser();
        File file = dc.showDialog(this.getScene().getWindow());
        if (null == file) {
            return;
        }
        this.exportFiles(file);
        BdkeJfxUtils.showInfoAlert("Export Config finish.");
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
             * 导出 ether_SwitchNetConfig.xml 配置文件
             */
            SwitchNetConfigDO netConfig = exportService.findSwitchNetConfig();
            Map<String, Object> netContext = new HashMap<>();
            netContext.put("netConfig", netConfig);
            String targetFilePath2 = file.getAbsolutePath() + File.separator + "ether_SwitchNetConfig.xml";
            this.writeFile("ether_SwitchNetConfig_template.xml", targetFilePath2, netContext);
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

            FileUtils.writeTxt(result, targetPath);
        } catch (Exception e) {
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

    public void setFrameCtrl(ExeMainFrameViewCtrl frameCtrl) {
        this.frameCtrl = frameCtrl;
        this.projectProperty.set(this.frameCtrl.getCurrentProject());
    }

}
