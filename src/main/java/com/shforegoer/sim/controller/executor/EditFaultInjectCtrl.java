package com.shforegoer.sim.controller.executor;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXSender;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.FaultEntity;
import com.shforegoer.sim.model.PO.FaultPO;
import com.shforegoer.sim.model.PO.HardwarePO;
import com.shforegoer.sim.repo.FaultDaoImpl;
import com.shforegoer.sim.service.HardwareService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

@FXController(path = "fxml/executor/EditFaultInjection.fxml")
@FXWindow(title = "Edit Fault", icon = "AppIcon.png")
public class EditFaultInjectCtrl extends FXBaseController {

    @FXML
    private ComboBox faultType, status;

    @FXML
    private ComboBox hardware;

    @FXML
    private TextField faultName, startTime;

    private FaultDaoImpl faultDao = new FaultDaoImpl();

    private FaultEntity faultEntity;

    private HardwareService hardwareService = new HardwareService();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(false, false);

        this.faultType.getItems().addAll("ES ALL", "ES RDMA", "ES TCP/IP", "ES Switch", "ES FlowControl", "SW ALL", "SW CPU");
        this.faultType.setValue("ES ALL");

        this.status.getItems().addAll("ON", "OFF");
        this.status.setValue("ON");
    }

    @Override
    public void onShow() throws Exception {
        faultEntity = (FaultEntity)this.getParam().get("fault");
        initView();
        loadData();
    }

    protected void initView() {
        faultName.setText("");
        faultType.setValue("ES ALL");
        this.hardware.getItems().clear();
        List<HardwarePO> hd = hardwareService.findAllActiveHardwares();
        List<String> hdName = hd.stream().map(HardwarePO::getName).collect(Collectors.toList());
        this.hardware.getItems().addAll(hdName);
        this.hardware.setValue(CollectionUtils.isEmpty(hdName) ? "" : hdName.get(0));

        startTime.setText("");
        status.setValue("ON");
    }

    protected void loadData() {
        if (null != faultEntity) {
            faultName.setText(faultEntity.getName());
            faultType.setValue(faultEntity.getType());
            hardware.setValue(faultEntity.getHardware());
            startTime.setText(faultEntity.getStartTime());
            status.setValue(faultEntity.getStatus());
        }
    }

    public void clickBtn() {
        try {
            String name = faultName.getText();
            String type = faultType.getSelectionModel().getSelectedItem().toString();
            String hdname = hardware.getSelectionModel().getSelectedItem().toString();
            String time = startTime.getText();
            String state = status.getSelectionModel().getSelectedItem().toString();
            FaultPO fault = new FaultPO(name, type, hdname, time, state);
            if (null == faultEntity) {
                this.faultDao.insertFault(fault);
            } else {
                fault.setId(Integer.valueOf(faultEntity.getGid()));
                this.faultDao.updateFaultEntity(fault);
            }
        } catch (Exception e) {
        } finally {
            sendToList("OK");
            closeStage();
        }
    }

    @FXSender
    public String sendToList(String name) {
        return name;
    }

}
