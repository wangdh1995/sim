package com.shforegoer.sim.controller.executor;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXReceiver;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.sim.model.FaultEntity;
import com.shforegoer.sim.model.PO.FaultPO;
import com.shforegoer.sim.repo.FaultDaoImpl;
import com.shforegoer.sim.utils.LangUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

@FXController(path = "fxml/executor/ExeFaultManage.fxml")
@FXWindow(title = "Fault Injection", icon = "AppIcon.png")
public class ExeFaultInjectionCtrl extends FXBaseController {

    @FXML
    private TableView<FaultEntity> faultTBV;

    @FXML
    private MenuItem addFault, editFault, removeFault;

    private FaultDaoImpl faultDao = new FaultDaoImpl();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(true, false);
        this.setWindowTitle(LangUtils.getMsg("faultInjection"));
        this.faultTBV.getColumns().get(0)
                .setCellValueFactory(new PropertyValueFactory<>("name"));
        this.faultTBV.getColumns().get(1)
                .setCellValueFactory(new PropertyValueFactory<>("type"));
        this.faultTBV.getColumns().get(2)
                .setCellValueFactory(new PropertyValueFactory<>("hardware"));
        this.faultTBV.getColumns().get(3)
                .setCellValueFactory(new PropertyValueFactory<>("startTime"));
        this.faultTBV.getColumns().get(4)
                .setCellValueFactory(new PropertyValueFactory<>("status"));

        addFault.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                addFaultInjection();
            }
        });

        editFault.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                editFaultInjection();
            }
        });

        removeFault.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                removeFaultInjection();
            }
        });
    }

    @Override
    public void onShow() throws Exception {
        super.onShow();
        reloadData();
    }

    /**
     * 加载Fault列表
     */
    protected void reloadData() {
        this.faultTBV.getItems().clear();
        try {
            List<FaultPO> fList = this.faultDao.findAllFaults();
            List<FaultEntity> list = new ArrayList<>();
            for (FaultPO tmp : fList) {
                FaultEntity entity = new FaultEntity(""+tmp.getId(), tmp.getName(), tmp.getType(), tmp.getHardware(), tmp.getStartTime(), tmp.getStatus());
                list.add(entity);
            }
            this.faultTBV.getItems().addAll(list);
        } catch (Exception se) {
            se.printStackTrace();
        }
    }

    /**
     * 添加注入故障
     */
    protected void addFaultInjection() {
        editFault(null);
    }

    /**
     * 编辑注入故障
     */
    protected void editFaultInjection() {
        FaultEntity selected = this.faultTBV.getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        editFault(selected);
    }

    /**
     * 清空注入故障
     */
    protected void removeFaultInjection() {
        FaultEntity selected = this.faultTBV.getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        try {
            this.faultDao.deleteFaultById(Integer.valueOf(selected.getGid()));
        } catch (Exception e) {
        }
        this.reloadData();
    }

    /**
     * Edit Fault
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    public FXRedirectParam editFault(FaultEntity fault) {
        FXRedirectParam frp = new FXRedirectParam("EditFaultInjectCtrl");
        frp.addParam("fault", fault);
        return frp;
    }

    @FXReceiver(name = "EditFaultInjectCtrl:sendToList")
    public void handleReceiver(String name) {
        System.out.println("EditFaultInjectCtrl:sendToList -> ExeFaultInjectionCtrl: " + name);
        this.reloadData();
    }

}
