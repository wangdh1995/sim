package com.shforegoer.sim.controller;

import com.google.gson.Gson;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.PO.SimLinkPO;
import com.shforegoer.sim.model.PO.SimNodePO;
import com.shforegoer.sim.service.SimulationService;
import com.shforegoer.sim.utils.*;
import com.teamdev.jxbrowser.chromium.Browser;
import com.teamdev.jxbrowser.chromium.JSValue;
import com.teamdev.jxbrowser.chromium.events.*;
import com.teamdev.jxbrowser.chromium.javafx.BrowserView;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@FXController(path = "fxml/Topology.fxml")
@FXWindow(title = "View Topology", icon = "AppIcon.png")
public class TopologyCtrl extends FXBaseController {

    public static Integer REFRESH_THRESHOLD = 100;

    @FXML
    private BorderPane flexBP;

    @FXML
    private AnchorPane browserAP;

    private SimulationService simService;

    private Browser browser;    //内嵌浏览器

    private TopologyBridge bridge;

    private int renderTime;     //渲染次数

    @Override
    public void initialize() throws Exception {
        super.initialize();
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            flexBP.setPrefWidth(newWidth.doubleValue());
        };
        ChangeListener<Number> heightListener = (observableValue, oldHeight, newHeight)->{
            flexBP.setPrefHeight(newHeight.doubleValue());
        };
        getStage().getScene().widthProperty().addListener(widthListener);
        getStage().getScene().heightProperty().addListener(heightListener);

        this.setWindowTitle(LangUtils.getMsg("viewTopology"));
        simService = new SimulationService();
    }

    @Override
    public void onShow() {
        this.flexBP.setPrefWidth(500);
        this.flexBP.setPrefHeight(450);
        initBrowser();
        loadTopo();
    }

    @Override
    public void onClose() throws Exception {
        super.onClose();
        disposeBrowser();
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
            this.bridge = new TopologyBridge(this, browser);
            browser.addScriptContextListener(new ScriptContextAdapter() {
                @Override
                public void onScriptContextCreated(ScriptContextEvent event) {
                    Browser browser = event.getBrowser();
                    JSValue window = browser.executeJavaScriptAndReturnValue("window");
                    window.asObject().setProperty("bridge", bridge);
                }
            });
            this.reload();
            BrowserView view = new BrowserView(browser);

            BdkeJfxUtils.addToAP(this.browserAP, view);
        }
    }

    /**
     * 加载数据，并渲染拓扑
     */
    private void loadTopo() {
        if (this.renderTime >= REFRESH_THRESHOLD) {
            this.reload();
        }
        TopoViewRequest request = new TopoViewRequest();
        List<SimNodePO> nodeList = simService.findAllSimNodes();
        if (CollectionUtils.isEmpty(nodeList)) {
            request.setNoDataMsg("No Data");
        } else {
            List<SimLinkPO> linkList = simService.findAllSimLinks(nodeList);
            request = TopoRequestBuilder.buildTopoRequest(nodeList, linkList);
            request.setNoDataMsg("undefined");
        }
        String strReq = new Gson().toJson(request);
        strReq = strReq.replace("clazz", "class");
        strReq = strReq.replace("\"undefined\"", "undefined");
        this.executeJSMethodJson("loadData", strReq);
        this.renderTime++;
    }

    /**
     * 重新加载
     * 注意：使用System.getProperty("user.dir")+path的方式，为了兼容打包后拓扑页面中图标路径URL，否则图标无法显示
     * 若打包jar后，使用getClass().getProtectionDomain().getCodeSource().getLocation().getPath()的方式
     */
    private void reload() {
        String path;
        if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
            path = ConfigUtils.getConfigValue("workPath") + "topology/Topology.html";
        } else {
            path = System.getProperty("user.dir") + "/topology/Topology.html";
        }
        this.bridge.loadURL(path, t -> {
            this.loadTopo();
            return null;
        });
        this.renderTime = 0;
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
        try {
            Thread.sleep(500);  //等待渲染
        }catch (Exception e) {
        }
        JSValue value = this.browser.executeJavaScriptAndReturnValue(javaScript.toString());
        return value;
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

}
