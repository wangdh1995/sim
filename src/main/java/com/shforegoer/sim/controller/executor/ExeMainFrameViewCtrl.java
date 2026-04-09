package com.shforegoer.sim.controller.executor;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXReceiver;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.factory.FXControllerFactory;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.ApplicationPO;
import com.shforegoer.sim.model.ResultDataTable;
import com.shforegoer.sim.model.TestProject;
import com.shforegoer.sim.repo.SystemDaoImpl;
import com.shforegoer.sim.service.DeviceModellerService;
import com.shforegoer.sim.service.XmlManageService;
import com.shforegoer.sim.utils.BdkeJfxUtils;
import com.shforegoer.sim.utils.ConfigUtils;
import com.shforegoer.sim.utils.LangUtils;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@FXController(path = "fxml/executor/ExeMainFrame.fxml")
@FXWindow(title = "Simulation Analysis", icon = "AppIcon.png", mainStage = true, draggable = true, resizable = true)
public class ExeMainFrameViewCtrl extends FXBaseController {

    @FXML
    private BorderPane flexBP;

    @FXML
    private AnchorPane leftCtrlAP;

    @FXML
    private AnchorPane executorAP, dataViewAP;

    private TabPane dataViewTP;

    private ExeMenuTreeHieraViewCtrl ctrl;

    private SystemDaoImpl systemDao = new SystemDaoImpl();

    private Map<String, ExeDataMatrixViewCtrl> viewCtrlMap = new HashMap<>();

    @Override
    public void initialize() throws Exception {
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            flexBP.setPrefWidth(newWidth.doubleValue());
        };
        ChangeListener<Number> heightListener = (observableValue, oldHeight, newHeight)->{
            flexBP.setPrefHeight(newHeight.doubleValue());
            dataViewTP.setPrefHeight(newHeight.doubleValue()-100);
        };
        widthProperty().addListener(widthListener);
        heightProperty().addListener(heightListener);
        getStage().getScene().getStylesheets().add("FlatBee.css");
        this.setWindowTitle(LangUtils.getMsg("simAnalysis"));
        resetDataBase();  //重置数据库，重新导入配置文件

        this.dataViewTP = new TabPane();
        BdkeJfxUtils.addToAP(dataViewAP, dataViewTP);

        ctrl = (ExeMenuTreeHieraViewCtrl) FXControllerFactory.getFXController(ExeMenuTreeHieraViewCtrl.class);
        BdkeJfxUtils.refillAP(this.leftCtrlAP, ctrl);
        autoImportConfig();  //自动导入指定目录下的文件
    }

    @Override
    public void onShow() throws Exception {
        ctrl.setFrameCtrl(this);
        ctrl.refresh();     //左侧目录每次重新加载仿真结果内容
        resetExecutor();
    }

    @Override
    public void onClose() throws Exception {
        resetWorkspace();
        this.disposeAllBrowsers();
        this.closeStage();
    }

    public void autoImportConfig() {
        String path = System.getProperty("simConfigDir");
        File file = new File(path);
        if (null != file) {
            parsingFiles(file);
            ConfigUtils.setConfigValue("simConfigDir", path);
        }
    }

    private void parsingFiles(File file) {
        try {
            String configType = ConfigUtils.getConfigValue("configfile.type", "1");
            XmlManageService xmlLoad = new XmlManageService();
            if ("1".equals(configType)) {
                xmlLoad.loadConfigXml(file, Constants.ICD_VERSION);
            } else {
                xmlLoad.loadXml(file, Constants.ICD_VERSION);
            }
            DeviceModellerService devModeller = new DeviceModellerService();
            if ("1".equals(configType)) {
                devModeller.loadHardwares2();
            } else {
                devModeller.loadHardwares();
            }
            List<ApplicationPO> appList = devModeller.loadApplications();
            devModeller.loadMessages(appList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resetExecutor() {
        ExeSimulationViewCtrl simCtrl = (ExeSimulationViewCtrl) FXControllerFactory.getFXController(ExeSimulationViewCtrl.class);
        simCtrl.setFrameCtrl(this);
        simCtrl.refresh();
        BdkeJfxUtils.refillAP(executorAP, simCtrl);
    }

    /**
     * @param viewName
     * @return exists
     */
    public boolean viewExist(String viewName) {
        for (Tab tab : this.dataViewTP.getTabs()) {
            if (StringUtils.equals(tab.getText(), viewName)) {
                this.dataViewTP.getSelectionModel().select(tab);
                return true;
            }
        }
        return false;
    }

    /**
     * @return the matrixTP
     */
    public TabPane getMatrixTP() {
        return this.dataViewTP;
    }

    public Tab showDetailTab(String viewName, ResultDataTable dataTable, Callback callback) {
        Tab tab = new Tab(viewName);
        ExeDataMatrixViewCtrl ctrl = (ExeDataMatrixViewCtrl) FXControllerFactory.getFXController(ExeDataMatrixViewCtrl.class);
        ctrl.loadData(dataTable, callback, this);
        viewCtrlMap.put(viewName, ctrl);
        tab.setContent(ctrl.getChildren().get(0));
        this.dataViewTP.getTabs().add(tab);
        this.dataViewTP.getSelectionModel().select(tab);
        tab.setOnCloseRequest(evt -> {
            viewCtrlMap.remove(viewName);
            ctrl.disposeBrowser();
        });
        return tab;
    }

    public void refreshMenuTree() {
        ctrl.refresh();
    }

    public TestProject getCurrentProject() {
        String url = this.systemDao.getCurrentProjectUrl();
        int index = url.indexOf("&");
        String name = url;
        if (index > 0) {
            name = url.substring(0, url.indexOf("&"));
        }
        return new TestProject(name, url);
    }

    public void resetWorkspace() {
        this.dataViewTP.getTabs().clear();
        ((ExeSimulationViewCtrl)this.executorAP.getChildren().get(0)).closeThreadpool();
    }

    public void resetDataBase() {
        try {
            XmlManageService xmlLoad = new XmlManageService();
            xmlLoad.clearICDEntity();
            DeviceModellerService devModeller = new DeviceModellerService();
            devModeller.clearModel();
        } catch (Exception e) {

        }
    }

    @FXReceiver(name = "MainViewCtrl:sendToExe")
    public void handleReceiver(String name) {
        System.out.println("MainViewCtrl:sendToExe -> ExeMainFrameViewCtrl: " + name);
        this.disposeAllBrowsers();
        this.closeStage();
    }

    protected void disposeAllBrowsers() {
        // 关闭页面前需清空内嵌浏览器实例，否则软件无法完全关闭
        for (Map.Entry<String, ExeDataMatrixViewCtrl> tmp : viewCtrlMap.entrySet()) {
            tmp.getValue().disposeBrowser();
        }
    }
}
