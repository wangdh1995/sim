package com.shforegoer.sim.controller.executor;

import com.google.gson.Gson;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.factory.FXControllerFactory;
import com.shforegoer.sim.controller.RowDataTableViewCtrl;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.ExecutionPO;
import com.shforegoer.sim.service.SimulationService;
import com.shforegoer.sim.service.StatisticService;
import com.shforegoer.sim.utils.*;
import com.teamdev.jxbrowser.chromium.Browser;
import com.teamdev.jxbrowser.chromium.JSArray;
import com.teamdev.jxbrowser.chromium.JSValue;
import com.teamdev.jxbrowser.chromium.events.*;
import com.teamdev.jxbrowser.chromium.javafx.BrowserView;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@FXController(path = "fxml/executor/ExeDataMatrix.fxml")
public class ExeDataMatrixViewCtrl extends FXBaseController {
    private static String staticTemplateFolder = System.getProperty("user.dir") + "/templates/";
    public static Integer REFRESH_THRESHOLD = 100;

    @FXML
    private BorderPane flexBP;

    @FXML
    private SplitPane resultSP;

    @FXML
    private AnchorPane dataViewAP;

    @FXML
    private AnchorPane browserAP;

    private ResultDataTable lastDataTable;  //当前加载的数据表

    private BaseEntity lastObj;         //当前加载的历史数据对象

    private Browser browser;            //内嵌浏览器

    private ChartBridge bridge;

    private int renderTime;     //渲染次数

    private String currentChart = "";   //当前显示的图表：Chart/History

    private RowDataTableViewCtrl tableViewCtrl;

    private StatisticService statService = new StatisticService();

    private SimulationService simService = new SimulationService();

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

        if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
            staticTemplateFolder = ConfigUtils.getConfigValue("workPath") + "templates/";
        }
        this.showChartView(false);
    }

    /**
     * 释放浏览器对象资源
     */
    public void disposeBrowser() {
        if (null != this.browser) {
            new Thread(() -> {
                this.browser.dispose();
                this.browser = null;
            }).start();
        }
    }

    public void loadData(ResultDataTable dataTable, Callback callback, ExeMainFrameViewCtrl prntCtrl) {
        tableViewCtrl = (RowDataTableViewCtrl) FXControllerFactory.getFXController(RowDataTableViewCtrl.class);
        tableViewCtrl.loadData(dataTable, callback);
        this.initBrowser();
        this.lastDataTable = dataTable;
        if (MatrixObjEntity.isChart(dataTable.getEntityType())) {
            MenuItem viewDetailMI = new MenuItem(LangUtils.getMsg("viewCharts"));
            viewDetailMI.setOnAction(evt -> {
                if (this.resultSP.getItems().size() == 1 || !this.currentChart.equals("Chart")) {
                    this.viewChart(dataTable);
                    this.currentChart = "Chart";
                    viewDetailMI.setText(LangUtils.getMsg("hideCharts"));
                } else {
                    this.showChartView(false);
                    viewDetailMI.setText(LangUtils.getMsg("viewCharts"));
                }
            });
            MenuItem exportDataMI = new MenuItem(LangUtils.getMsg("exportData"));
            exportDataMI.setOnAction(evt -> {
                this.exportReport(dataTable, prntCtrl);
            });
            ContextMenu menu = new ContextMenu();
            menu.getItems().addAll(viewDetailMI, exportDataMI);
            tableViewCtrl.getTableView().setContextMenu(menu);
            tableViewCtrl.getTableView().setOnMouseClicked(evt->{
                if (evt.getButton() == MouseButton.PRIMARY && evt.getClickCount() >= 2) {
                    BaseEntity obj = tableViewCtrl.getTableView().getSelectionModel().getSelectedItem();
                    if (null != obj) {
                        if (this.resultSP.getItems().size() == 1) {
                            this.showChartView(true);
                        }
                        viewDetailMI.setText(LangUtils.getMsg("viewCharts"));
                        this.viewLineChart(dataTable.getEntityType(), dataTable.getExecId(), obj);
                        this.currentChart = "History";
                        this.lastObj = obj;
                    }
                }
            });
        }
        BdkeJfxUtils.refillAP(this.dataViewAP, tableViewCtrl);
    }

    /**
     * @param method
     * @param args
     */
    public JSValue executeJSMethodJson(String method, String... args) {
        StringBuilder javaScript = new StringBuilder();
        javaScript.append(method).append("(");
        if (args.length > 0) {
            for (String arg : args) {
                javaScript.append(arg).append(",");
            }
            javaScript.deleteCharAt(javaScript.length() - 1);
        }
        javaScript.append(")");
        JSValue value = this.browser.executeJavaScriptAndReturnValue(javaScript.toString());
        return value;
    }

    public void refreshChart() {
        this.reload();
    }

    public void focusTableRow(int index) {
        tableViewCtrl.focusRow(index);
    }

    /**
     * 初始化内嵌浏览器
     */
    protected void initBrowser() {
        if (null == this.browser) {
            this.browser = BrowserHelper.buildBrowser();
            this.browser.addConsoleListener(new ConsoleListener() {
                public void onMessage(ConsoleEvent event) {
                    // logger.debug(event.getMessage());
                }
            });
            this.browser.addLoadListener(new LoadAdapter() {
            });
            this.bridge = new ChartBridge(this, browser);
            browser.addScriptContextListener(new ScriptContextAdapter() {
                @Override
                public void onScriptContextCreated(ScriptContextEvent event) {
                    Browser browser = event.getBrowser();
                    JSValue window = browser.executeJavaScriptAndReturnValue("window");
                    window.asObject().setProperty("test", bridge);
                }
            });
            if (StringUtils.isNotEmpty(currentChart)) {
                this.reload();
            } else {
                this.browser.loadURL(this.getClass().getClassLoader().getResource("chart/VLPE2EDelay.html").toString());
            }
//        browser.loadURL("http://www.baidu.com");
            BrowserView view = new BrowserView(browser);
            browser.setContextMenuHandler(new BrowserContextMenuHandler(view, bridge));

            BdkeJfxUtils.addToAP(this.browserAP, view);
            this.resultSP.setDividerPositions(0.4);
        }
    }

    /**
     * 加载数据，并渲染图表
     * @param dataTable
     */
    private void loadChart(ResultDataTable dataTable) {
        if (CollectionUtils.isEmpty(dataTable.getList())) {
            return;
        }
        if (this.renderTime >= REFRESH_THRESHOLD) {
            this.reload();
        }
        ChartViewRequest request = null;
        String type = dataTable.getEntityType();
        if (MatrixObjEntity.TYPE_CHART_PORT.equalsIgnoreCase(type)) {
            List<StatisticPortEntity> list = new ArrayList<>();
            for (Object tmp : dataTable.getList()) {
                if (tmp instanceof StatisticPortEntity) {
                    list.add((StatisticPortEntity)tmp);
                }
            }
            request = ChartRequestBuilder.buildPortBandWidthRequest(list, false);
        } else if (MatrixObjEntity.TYPE_CHART_MSG.equalsIgnoreCase(type)) {
            List<StatisticMsgEntity> list = new ArrayList<>();
            for (Object tmp : dataTable.getList()) {
                if (tmp instanceof StatisticMsgEntity) {
                    list.add((StatisticMsgEntity)tmp);
                }
            }
            request = ChartRequestBuilder.buildMessageDelayRequest(list, true);
        }
        if (request != null) {
            String strReq = new Gson().toJson(request);
            this.executeJSMethodJson("loadData", strReq);
            this.renderTime++;
        }
    }

    /**
     * 数据图表展示
     * @param dataTable
     */
    private void viewChart(ResultDataTable dataTable) {
        this.showChartView(true);
        Platform.runLater(() -> {
            this.loadChart(dataTable);
        });
    }

    /**
     * 历史时序数据图表展示
     */
    private void viewLineChart(String type, Integer execId, BaseEntity obj) {
        ChartViewRequest request = null;
        if (MatrixObjEntity.TYPE_CHART_PORT.equalsIgnoreCase(type)) {
            StatisticPortEntity port = (StatisticPortEntity) obj;
            List<StatisticPortEntity> list = statService.findPortBandwidthSequence(execId, port.getHardware(), port.getPort());
            request = ChartRequestBuilder.buildPortBandwidthSequenceRequest(list);

        } else if (MatrixObjEntity.TYPE_CHART_MSG.equalsIgnoreCase(type)) {
            StatisticMsgEntity msg = (StatisticMsgEntity) obj;
            List<StatisticMsgEntity> list = statService.findMsgDelaySequenceByMsg(execId, msg.getMessage(), msg.getRecves());
            request = ChartRequestBuilder.buildMessageDelaySequenceRequest(list);
        }
        if (request != null) {
            String strReq = new Gson().toJson(request);
            this.executeJSMethodJson("loadData", strReq);
            this.renderTime++;
        }
    }

    private void showChartView(boolean show) {
        if (!show) {
            this.resultSP.getItems().remove(this.browserAP);
        } else {
            if (this.resultSP.getItems().size() == 1) {
                this.resultSP.getItems().add(this.browserAP);
            }
        }
    }

    /**
     * 重新加载
     */
    private void reload() {
        this.bridge.loadURL(this.getClass().getClassLoader().getResource("chart/VLPE2EDelay.html").toString(), t -> {
            if ("Chart".equals(this.currentChart)) {
                this.loadChart(this.lastDataTable);
                if (this.bridge.isHidePieView()) {
                    this.executeJSMethodJson("hidePieView", "true");
                }
            } else if ("History".equals(this.currentChart)) {
                this.viewLineChart(this.lastDataTable.getEntityType(), this.lastDataTable.getExecId(), this.lastObj);
            }

            return null;
        });
        this.renderTime = 0;
    }

    /**
     * 仿真结果数据输出报告
     * @param dataTable
     */
    private void exportReport(ResultDataTable dataTable, ExeMainFrameViewCtrl prntCtrl) {
        if (null == dataTable) {
            return;
        }
        List dataList = dataTable.getList();
        if (null == dataList) {
            return;
        }
        DirectoryChooser dc = new DirectoryChooser();
        File file = dc.showDialog(prntCtrl.getScene().getWindow());
        if (null == file) {
            return;
        }
        ExecutionPO exec = this.simService.findExecutionById(dataTable.getExecId());
        String suffix = exec.getName().replaceAll(":", "");
        String type = dataTable.getEntityType();
        if (MatrixObjEntity.TYPE_CHART_PORT.equalsIgnoreCase(type)) {
            String srcFilePath = staticTemplateFolder + "export_Port_statistic_template.docx";
            String dstFilePath = file.getAbsolutePath() + File.separator + "Port Analysis Report_" + suffix + ".docx";
            FileUtils.copyFile(srcFilePath, dstFilePath);
            this.writeDataToWord(dstFilePath, dataList, "com.shforegoer.sim.model.StatisticPortEntity");
            BdkeJfxUtils.showInfoAlert("Export Port Analysis Report finish.");

        } else if (MatrixObjEntity.TYPE_CHART_MSG.equalsIgnoreCase(type)) {
            String srcFilePath = staticTemplateFolder + "export_MsgDelay_statistic_template.docx";
            String dstFilePath = file.getAbsolutePath() + File.separator + "MessageDelay Analysis Report_" + suffix + ".docx";
            FileUtils.copyFile(srcFilePath, dstFilePath);
            this.writeDataToWord(dstFilePath, dataList, "com.shforegoer.sim.model.StatisticMsgEntity");
            BdkeJfxUtils.showInfoAlert("Export MessageDelay Analysis Report finish.");
        }
    }

    /**
     * 将数据写入指定 Word 文档
     * @param filePath
     * @param dataList
     * @param clazzType
     */
    private void writeDataToWord(String filePath, List dataList, String clazzType) {
        try {
            MyWordUtil myWord = new MyWordUtil(filePath);
            XWPFTable configTable = myWord.getTable(0);
            myWord.writeDataListToTable(configTable, dataList, 1, clazzType);
            if (this.resultSP.getItems().size() > 1) {
                JSArray array = this.executeJSMethodJson("getImageUrls").asArray();
                List<byte[]> imageList = new ArrayList();
                int i = 0;
                while (i < array.length()) {
                    String url = array.get(i++).getStringValue();
                    byte[] imageBytes = Base64.getDecoder().decode(url.split(",")[1]);
                    if (imageBytes != null) {
                        imageList.add(imageBytes);
                    }
                }
                if (CollectionUtils.isNotEmpty(imageList)) {
                    List<XWPFParagraph> parags = myWord.getParagraphs(false);
                    for (byte[] tmpPic : imageList) {
                        myWord.writePictureToParagraph(parags.get(parags.size() - 1), tmpPic, 420, 220);
                    }
                }
            }
            myWord.saveAndClose(null, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
