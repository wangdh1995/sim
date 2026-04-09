package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.annotation.FXSender;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.commons.factory.FXControllerFactory;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.ApplicationPO;
import com.shforegoer.sim.model.PO.CustomParams;
import com.shforegoer.sim.model.TestProject;
import com.shforegoer.sim.repo.ConnectionProvider;
import com.shforegoer.sim.repo.SystemDaoImpl;
import com.shforegoer.sim.service.DeviceMergeModellerService;
import com.shforegoer.sim.service.XmlManageService;
import com.shforegoer.sim.utils.*;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Menu;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

@FXController(path = "fxml/Main.fxml")
//@FXWindow(title = "高速网络仿真分析系统", icon = "AppIcon.png", mainStage = true, draggable = true, resizable = true)
//@FXWindow(title = "Simulation Config", icon = "AppIcon.png", mainStage = true, draggable = true, resizable = true)
public class MainViewCtrl extends FXBaseController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private AnchorPane dataMgrAP;

    @FXML
    private Menu fileMenu, helpMenu;

    private SystemDaoImpl systemDao = new SystemDaoImpl();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            mainPane.setPrefWidth(newWidth.doubleValue());
        };
        ChangeListener<Number> heightListener = (observableValue, oldHeight, newHeight)->{
            mainPane.setPrefHeight(newHeight.doubleValue());
        };
        getStage().getScene().widthProperty().addListener(widthListener);
        getStage().getScene().heightProperty().addListener(heightListener);
        getStage().getScene().getStylesheets().add("FlatBee.css");
        this.setWindowTitle(LangUtils.getMsg("simConfig"));
        this.createProject();
        initICONs();

        MainFrameViewCtrl ctrl = (MainFrameViewCtrl)FXControllerFactory.getFXController(MainFrameViewCtrl.class);
        ctrl.setMainCtrl(this);
        BdkeJfxUtils.refillAP(this.dataMgrAP, ctrl);
        Thread.sleep(500);
        autoImportConfig();
    }

    public void autoImportConfig() {
        String path = System.getProperty("simConfigDir");
        File file = new File(path);
        if (null != file) {
            parsingFiles(null, file);
            ConfigUtils.setConfigValue("simConfigDir", path);
            this.sendToNav("Config");
        }
    }

    @Override
    public void onClose() throws Exception {
        this.sendToExe("Shutdown");
    }

    protected void initICONs() {
        this.fileMenu.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_FILE));
        this.fileMenu.getItems().get(0).setGraphic(IconConstant.getIconImageView(IconConstant.IMG_NEW));
        this.fileMenu.getItems().get(1).setGraphic(IconConstant.getIconImageView(IconConstant.IMG_MENU));
        this.fileMenu.getItems().get(2).setGraphic(IconConstant.getIconImageView(IconConstant.IMG_IMPORT));
        this.helpMenu.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_PROMPT));
        this.helpMenu.getItems().get(0).setGraphic(IconConstant.getIconImageView(IconConstant.IMG_ABOUT));
    }

    protected void createProject() {
        try {
            String name = "Data";
            String dbUrl = name + "&202410.db";
            //先清空历史记录
            this.systemDao.removeWorkspaceByName(name);
            String dbDir = ConfigUtils.getConfigValue("workPath") + ConnectionProvider.databaseDir;
            String dbPath = dbDir + dbUrl;
            FileUtils.deleteFile(dbPath+ "-shm");
            FileUtils.deleteFile(dbPath + "-wal");
            FileUtils.deleteFile(dbPath);
            //重新生成数据库
            TestProject pj = new TestProject(name, dbUrl);
            // 复制新项目的sqlite数据库文件
            Files.copy(new File(dbDir + "default.db").toPath(),
                    new File(dbDir + dbUrl).toPath());
            this.systemDao.insertWorkspaces(pj);

            // 更新当前项目的名称
            CustomParams param = new CustomParams("active_db_url", dbUrl, 1, null);
            this.systemDao.updateSystemByName(param);

            sendToNav2(name, dbUrl);
        } catch (Exception e) {
            CommonToolUtil.println(e.getMessage());
        }
    }

    /**
     * About
     */
    public void about() {
        Platform.runLater(() -> {
            BdkeJfxUtils.showInfoAlert(getStage(), Constants.SOFT_VERSION_INFO);
        });
    }

    /**
     * New Project
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    public FXRedirectParam newProject() {
        FXRedirectParam frp = new FXRedirectParam("NewProjectCtrl");
        return frp;
    }

    /**
     * Manage Project
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    public FXRedirectParam manageProject() {
        FXRedirectParam frp = new FXRedirectParam("ProjectManageCtrl");
        return frp;
    }

    @FXML
    @FXRedirect  //popup window
    public FXRedirectParam executeSim() {
        FXRedirectParam frp = new FXRedirectParam("ExeMainFrameViewCtrl");
        return frp;
    }

    /**
     * Import Configs
     */
    @FXML
    public void importConfig() {
        DirectoryChooser dc = new DirectoryChooser();
        File file = dc.showDialog(this.getScene().getWindow());
        if (null == file) {
            return;
        }
        JFXWidgetUtils.showInfoDialogWithCallback(this.dataMgrAP, textArea -> {
            parsingFiles(textArea, file);
            this.sendToNav("Config");
        });
    }

    private void parsingFiles(TextArea console, File file) {
        try {
            String configType = ConfigUtils.getConfigValue("configfile.type", "1");
            CommonToolUtil.setLogConsole(console);
            Thread.sleep(200);
            XmlManageService xmlLoad = new XmlManageService();
            if ("1".equals(configType)) {
                xmlLoad.loadSpecifiedXml(file, Constants.ICD_VERSION);
            } else {
                xmlLoad.loadXml(file, Constants.ICD_VERSION);
            }
            CommonToolUtil.println("[#] File parsing Finished.");

            CommonToolUtil.println("[#] Start building Hardware.");
            DeviceMergeModellerService devModeller = new DeviceMergeModellerService();
            devModeller.loadAndMergeHardware();
            CommonToolUtil.println("[#] Hardware building Finished.");
            Thread.sleep(200);

            CommonToolUtil.println("[#] Start building Application.");
            List<ApplicationPO> appList = devModeller.loadApplications();
            CommonToolUtil.println("[#] Application building Finished.");
            Thread.sleep(200);

            CommonToolUtil.println("[#] Start building Message.");
            devModeller.loadMessages(appList);
            CommonToolUtil.println("[#] Message building Finished.");
            Thread.sleep(200);

            CommonToolUtil.println("[#] All Models building Finished.");
            CommonToolUtil.setLogConsole(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXSender
    public String sendToNav(String name) {
        return name;
    }

    @FXSender
    public String sendToExe(String name) {
        return name;
    }

    @FXSender
    public String sendToNav2(String name, String dbUrl) {
        this.systemDao.switchProjectUrl(dbUrl);
        return name;
    }

    /**
     * Show Bottom Log Console
     */
    public void showConsole() {
        BdkeJfxUtils.refillAP(this.dataMgrAP, new Console().getConsole());
    }

}
