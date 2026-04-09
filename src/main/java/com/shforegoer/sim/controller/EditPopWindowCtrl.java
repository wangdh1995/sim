package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.*;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.service.datahandler.*;
import com.shforegoer.sim.utils.BdkeJfxUtils;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.List;

@FXController(path = "fxml/EditPopWindow.fxml")
@FXWindow(title = "PopWindow", icon = "AppIcon.png")
public class EditPopWindowCtrl extends FXBaseController {
    @FXML
    private VBox contentVB;

    private String operate;

    private String type;

    private SimDataHier parent;

    private BaseEntity entity;

    private DataHandlerService handlerService;

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(false, false);
        handlerService = new DataHandlerService();
    }

    @Override
    public void onShow() throws Exception {
        operate = (String)this.getParam().get("operate");
        type = (String)this.getParam().get("type");
        parent = (SimDataHier)this.getParam().get("parent");
        entity = (BaseEntity)this.getParam().get("entity");
        this.setWindowTitle(operate + " " + type);
        this.loadData();
    }

    protected void loadData() {
        this.contentVB.getChildren().clear();
        PopWindowHandler handler = handlerService.getHandler(type);
        List<Node> list = handler.initWindowContent(this, parent, this.contentVB);
        this.contentVB.getChildren().addAll(list);

        if (null != entity) {
            handler.loadEntityData(entity, this.contentVB);
        }
    }

    public void clickBtn() {
        BaseEntity savedEntity = handlerService.getHandler(type).saveEntity(entity, this.contentVB);
        if (null == savedEntity) {
            BdkeJfxUtils.showWarningAlert("Operation failed, please check form.");
        }
        else if (savedEntity.getGid().equals("-1")) {
            BdkeJfxUtils.showWarningAlert(savedEntity.getMsg());
        }
        else {
            this.sendToMatrix(savedEntity);
            closeStage();
        }
    }

    @FXSender
    public BaseEntity sendToMatrix(BaseEntity savedEntity) {
        return savedEntity;
    }

    /**
     * VLAN 选择弹出框
     */
    @FXML
    @FXRedirect(close = false)
    public FXRedirectParam selection(String type, Integer hwId, String selected) {
        FXRedirectParam frp = new FXRedirectParam("VlanListCtrl");
        frp.addParam("type", type);
        frp.addParam("hwId", hwId);
        frp.addParam("selected", selected);
        return frp;
    }

    /**
     * VLAN 选择框返回
     * @param vidList
     */
    @FXReceiver(name = "VlanListCtrl:sendToSwDataHandler")
    public void handleReceiver(List<String> vidList) {
        if (null == vidList) {
            return;
        }
        String type = vidList.remove(0);
        PopWindowHandler handler = handlerService.getHandler(type);
        handler.popWindowCallback(vidList);
    }

}
