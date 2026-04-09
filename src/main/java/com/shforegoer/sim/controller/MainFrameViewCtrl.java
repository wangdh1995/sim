package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.factory.FXControllerFactory;
import com.shforegoer.sim.controller.executor.Callback;
import com.shforegoer.sim.model.ResultDataTable;
import com.shforegoer.sim.model.SimDataHier;
import com.shforegoer.sim.model.TestProject;
import com.shforegoer.sim.repo.SystemDaoImpl;
import com.shforegoer.sim.utils.BdkeJfxUtils;
import com.shforegoer.sim.utils.LangUtils;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;

@FXController(path = "fxml/MainFrame.fxml")
public class MainFrameViewCtrl extends FXBaseController {

    @FXML
    private BorderPane flexBP;

    @FXML
    private AnchorPane leftCtrlAP;

    @FXML
    private TitledPane rightViewTP;

    private MainViewCtrl mainCtrl;

    private SystemDaoImpl systemDao = new SystemDaoImpl();

    @Override
    public void initialize() throws Exception {
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            flexBP.setPrefWidth(newWidth.doubleValue());
        };
        ChangeListener<Number> heightListener = (observableValue, oldHeight, newHeight)->{
            flexBP.setPrefHeight(newHeight.doubleValue());
            rightViewTP.setPrefHeight(newHeight.doubleValue());
        };
        widthProperty().addListener(widthListener);
        heightProperty().addListener(heightListener);

        MenuTreeHieraViewCtrl ctrl = (MenuTreeHieraViewCtrl) FXControllerFactory.getFXController(MenuTreeHieraViewCtrl.class);
        ctrl.setFrameCtrl(this);
        ctrl.refresh();     //初始化加载上次项目内容
        BdkeJfxUtils.refillAP(this.leftCtrlAP, ctrl);

        rightViewTP.setVisible(false);
    }

    /**
     * @param viewName
     * @return exists
     */
    public boolean viewExist(String viewName) {
        if (null == this.rightViewTP.getContent()) {
            return false;
        }
        if (this.rightViewTP.getText().equalsIgnoreCase(viewName)) {
            return true;
        }
        return false;
    }

    public void executeSim() {
        this.mainCtrl.executeSim();
    }

    /**
     * 重复点击目录内容，右侧窗口聚焦提示
     */
    public void focusWindow() {
        this.rightViewTP.requestFocus();
    }

    public void showDetailTab(String viewName, SimDataHier parent, ResultDataTable dataTable, Callback callback) {
        DataMatrixViewCtrl ctrl = (DataMatrixViewCtrl) FXControllerFactory.getFXController(DataMatrixViewCtrl.class);
        ctrl.loadData(parent, dataTable, callback);
        this.rightViewTP.setVisible(true);

        this.rightViewTP.setText(viewName);
        this.rightViewTP.setCollapsible(false);
        this.rightViewTP.setContent(ctrl);
        MenuItem showDetailMI = new MenuItem(LangUtils.getMsg("showDetail"));
        showDetailMI.setOnAction(evt -> {
            if (ctrl.showOrHideDetailAP()) {
                showDetailMI.setText(LangUtils.getMsg("hideDetail"));
            } else {
                showDetailMI.setText(LangUtils.getMsg("showDetail"));
            }
        });
        ContextMenu menu = new ContextMenu(showDetailMI);
        this.rightViewTP.setContextMenu(menu);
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
        this.rightViewTP.setContent(null);
        this.rightViewTP.setVisible(false);
    }

    public void setMainCtrl(MainViewCtrl ctrl) {
        this.mainCtrl = ctrl;
    }
}
