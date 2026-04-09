package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.SwitchConfigBO;
import com.shforegoer.sim.model.SwitchParamBO;
import com.shforegoer.sim.model.enums.SwitchModelEnum;
import com.shforegoer.sim.service.HardwareService;
import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.LangUtils;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;

@FXController(path = "fxml/SwitchConfig.fxml")
@FXWindow(title = "Switch Settings", icon = "AppIcon.png")
public class SwitchConfigCtrl extends FXBaseController {
    @FXML
    private ComboBox status;

    @FXML
    private ComboBox hwType;

    @FXML
    private ComboBox vlanMode;

    @FXML
    private ComboBox acl;

    @FXML
    private TextField aclStartTime;

    @FXML
    private TextField aclEndTime;

    @FXML
    private ComboBox learnEnable;

    @FXML
    private GridPane skQosConfig;
    @FXML
    private GridPane dtQosConfig;
    @FXML
    private ComboBox hqosMode;
    @FXML
    private ComboBox l0nodeScheme;
    @FXML
    private ComboBox l1nodeScheme;
    @FXML
    private ComboBox l2nodeScheme;
    @FXML
    private ComboBox l3nodeScheme;
    @FXML
    private ComboBox l4queueGroupScheme;
    @FXML
    private ComboBox l4groupNodeScheme;
    @FXML
    private TextField priorityQueueDepth1;
    @FXML
    private TextField priorityQueueDepth2;
    @FXML
    private TextField priorityQueueDepth3;
    @FXML
    private TextField priorityQueueDepth4;
    @FXML
    private TextField priorityQueueDepth5;
    @FXML
    private ComboBox ingressScheduleScheme;
    @FXML
    private ComboBox egressScheduleScheme;
    @FXML
    private TextField ingressPriorityQueueCapacity;
    @FXML
    private TextField egressPriorityQueueCapacity;
    @FXML
    private TextField ingressPriorityQueueDepth1;
    @FXML
    private TextField ingressPriorityQueueDepth2;
    @FXML
    private TextField ingressPriorityQueueDepth3;
    @FXML
    private TextField ingressPriorityQueueDepth4;
    @FXML
    private TextField ingressPriorityQueueDepth5;
    @FXML
    private TextField ingressPriorityQueueDepth6;
    @FXML
    private TextField ingressPriorityQueueDepth7;
    @FXML
    private TextField ingressPriorityQueueDepth8;
    @FXML
    private TextField egressPriorityQueueDepth1;
    @FXML
    private TextField egressPriorityQueueDepth2;
    @FXML
    private TextField egressPriorityQueueDepth3;
    @FXML
    private TextField egressPriorityQueueDepth4;
    @FXML
    private TextField egressPriorityQueueDepth5;
    @FXML
    private TextField egressPriorityQueueDepth6;
    @FXML
    private TextField egressPriorityQueueDepth7;
    @FXML
    private TextField egressPriorityQueueDepth8;

    private Integer hardwareId;
    private String hardwareName;
    private SwitchConfigBO beforeConfig;  //配置前的对象
    private SwitchParamBO beforeParam;  //配置前的参数对象
    private boolean changed = false;  //配置值是否发生变更
    private boolean paramChanged = false;  //参数配置是否发生变更

    private HardwareService hardwareService = new HardwareService();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(false, false);

        //初始化下拉框的选项
        this.status.getItems().addAll("ON", "OFF");
        this.status.setValue("ON");

        this.hwType.getItems().addAll(SwitchModelEnum.getAllModels());
        this.hwType.setValue(SwitchModelEnum.SK.getType());
        this.hwType.getSelectionModel().selectedItemProperty().addListener((observableValue, oldVal, newVal)->{
            if (oldVal != newVal) {
                if (SwitchModelEnum.DT.getType().equals(newVal)) {
                    this.skQosConfig.setVisible(false);
                    this.dtQosConfig.setVisible(true);
                } else {
                    this.dtQosConfig.setVisible(false);
                    this.skQosConfig.setVisible(true);
                }
            }
        });
        this.vlanMode.getItems().addAll("No-VLANS", "Port-Based", "Mac-Based");
        this.vlanMode.setValue("No-VLANS");
        this.acl.getItems().addAll("ON", "OFF");
        this.acl.setValue("OFF");
        this.learnEnable.getItems().addAll("ON", "OFF");
        this.learnEnable.setValue("ON");
        this.hqosMode.getItems().addAll("0", "1");
        this.hqosMode.setValue("1");
        this.l0nodeScheme.getItems().addAll("WDRR", "SP");
        this.l0nodeScheme.setValue("SP");
        this.l1nodeScheme.getItems().addAll("WDRR", "SP");
        this.l1nodeScheme.setValue("SP");
        this.l2nodeScheme.getItems().addAll("WDRR", "SP");
        this.l2nodeScheme.setValue("SP");
        this.l3nodeScheme.getItems().addAll("WDRR", "SP");
        this.l3nodeScheme.setValue("SP");
        this.l4queueGroupScheme.getItems().addAll("WDRR", "SP");
        this.l4queueGroupScheme.setValue("SP");
        this.l4groupNodeScheme.getItems().addAll("WDRR", "SP");
        this.l4groupNodeScheme.setValue("SP");
        this.ingressScheduleScheme.getItems().addAll("WDRR", "SP");
        this.ingressScheduleScheme.setValue("SP");
        this.egressScheduleScheme.getItems().addAll("WDRR", "SP");
        this.egressScheduleScheme.setValue("SP");
    }

    @Override
    public void onShow() throws Exception {
        super.onShow();
        hardwareId = (Integer)this.getParam().get("id");
        hardwareName = (String)this.getParam().get("name");
        this.setWindowTitle(hardwareName + " " + LangUtils.getMsg("config"));
        changed = false;
        paramChanged = false;
        this.loadData();
    }

    protected void loadData() {
        SwitchConfigBO configBO = hardwareService.findSwitchConfigById(hardwareId);
        SwitchParamBO config = hardwareService.findSwConfigByHardwareId(hardwareId);
        if (null == config) {
            config = new SwitchParamBO();
        }
        this.setFieldText(aclStartTime, configBO.getAclStartTime(), "0");
        this.setFieldText(aclEndTime, configBO.getAclEndTime(), "0");

        if (StringUtils.isEmpty(configBO.getStatus())) {
            status.setValue("ON");
        } else {
            status.setValue(CommonToolUtil.transformString(configBO.getStatus()));
        }
        if (StringUtils.isEmpty(configBO.getModel())) {
            hwType.setValue(SwitchModelEnum.DT.getType());
        } else {
            hwType.setValue(configBO.getModel());
        }
        if (StringUtils.isEmpty(configBO.getVlanmode())) {
            vlanMode.setValue("Port-Based");
        } else {
            vlanMode.setValue(configBO.getVlanmode());
        }
        if (StringUtils.isEmpty(configBO.getAcl())) {
            acl.setValue("ON");
        } else {
            acl.setValue(configBO.getAcl());
        }
        if (StringUtils.isEmpty(configBO.getLearnEnable())) {
            learnEnable.setValue("ON");
        } else {
            learnEnable.setValue(configBO.getLearnEnable());
        }
        if (SwitchModelEnum.SK.getType().equalsIgnoreCase(configBO.getModel())) {
            this.hqosMode.setValue(config.getHqosmode());
            this.l0nodeScheme.setValue(config.getL0nodescheme());
            this.l1nodeScheme.setValue(config.getL1nodescheme());
            this.l2nodeScheme.setValue(config.getL2nodescheme());
            this.l3nodeScheme.setValue(config.getL3nodescheme());
            this.l4queueGroupScheme.setValue(config.getL4queuegroupscheme());
            this.l4groupNodeScheme.setValue(config.getL4groupnodescheme());
            this.setFieldText(this.priorityQueueDepth1, config.getPriorityqueuedepth1(), "1000");
            this.setFieldText(this.priorityQueueDepth2, config.getPriorityqueuedepth2(), "1000");
            this.setFieldText(this.priorityQueueDepth3, config.getPriorityqueuedepth3(), "1000");
            this.setFieldText(this.priorityQueueDepth4, config.getPriorityqueuedepth4(), "1000");
            this.setFieldText(this.priorityQueueDepth5, config.getPriorityqueuedepth5(), "1000");
        } else {
            String ingScheme = StringUtils.isEmpty(config.getIngressschedulescheme()) ? "SP" : config.getIngressschedulescheme();
            String egScheme = StringUtils.isEmpty(config.getEgressschedulescheme()) ? "SP" : config.getEgressschedulescheme();
            this.ingressScheduleScheme.setValue(ingScheme);
            this.egressScheduleScheme.setValue(egScheme);
            this.setFieldText(this.ingressPriorityQueueCapacity, config.getIngresspriorityqueuecapacity(), "1000000");
            this.setFieldText(this.egressPriorityQueueCapacity, config.getEgresspriorityqueuecapacity(), "1000000");
            this.setFieldText(this.ingressPriorityQueueDepth1, config.getIngresspriorityqueuedepth1(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth2, config.getIngresspriorityqueuedepth2(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth3, config.getIngresspriorityqueuedepth3(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth4, config.getIngresspriorityqueuedepth4(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth5, config.getIngresspriorityqueuedepth5(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth6, config.getIngresspriorityqueuedepth6(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth7, config.getIngresspriorityqueuedepth7(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.ingressPriorityQueueDepth8, config.getIngresspriorityqueuedepth8(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth1, config.getEgresspriorityqueuedepth1(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth2, config.getEgresspriorityqueuedepth2(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth3, config.getEgresspriorityqueuedepth3(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth4, config.getEgresspriorityqueuedepth4(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth5, config.getEgresspriorityqueuedepth5(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth6, config.getEgresspriorityqueuedepth6(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth7, config.getEgresspriorityqueuedepth7(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
            this.setFieldText(this.egressPriorityQueueDepth8, config.getEgresspriorityqueuedepth8(), "" + Constants.DEFAULT_SW_QUEUE_DEPTH);
        }

        beforeConfig = configBO;
        beforeParam = config;
    }

    /**
     * 保存配置
     */
    public void clickBtn() {
        SwitchConfigBO config = new SwitchConfigBO();
        config.setModel(fetchSelect(hwType)).setVlanmode(fetchSelect(vlanMode)).setAcl(fetchSelect(acl))
                .setAclStartTime(fetchStr(aclStartTime)).setAclEndTime(fetchStr(aclEndTime))
                .setLearnEnable(fetchSelect(learnEnable)).setStatus(""+CommonToolUtil.transformBinary(fetchSelect(status)));

        if (changed) {
            hardwareService.updateSwitchConfig(hardwareId,  config);
        }
        SwitchParamBO param = new SwitchParamBO();
        if (SwitchModelEnum.DT.getType().equalsIgnoreCase(config.getModel())) {
            param.setIngressschedulescheme(fetchParamSelect(ingressScheduleScheme))
                    .setEgressschedulescheme(fetchParamSelect(egressScheduleScheme))
                    .setIngresspriorityqueuecapacity(fetchParamStr(ingressPriorityQueueCapacity))
                    .setEgresspriorityqueuecapacity(fetchParamStr(egressPriorityQueueCapacity))
                    .setIngresspriorityqueuedepth1(fetchParamStr(ingressPriorityQueueDepth1))
                    .setIngresspriorityqueuedepth2(fetchParamStr(ingressPriorityQueueDepth2))
                    .setIngresspriorityqueuedepth3(fetchParamStr(ingressPriorityQueueDepth3))
                    .setIngresspriorityqueuedepth4(fetchParamStr(ingressPriorityQueueDepth4))
                    .setIngresspriorityqueuedepth5(fetchParamStr(ingressPriorityQueueDepth5))
                    .setIngresspriorityqueuedepth6(fetchParamStr(ingressPriorityQueueDepth6))
                    .setIngresspriorityqueuedepth7(fetchParamStr(ingressPriorityQueueDepth7))
                    .setIngresspriorityqueuedepth8(fetchParamStr(ingressPriorityQueueDepth8))
                    .setEgresspriorityqueuedepth1(fetchParamStr(egressPriorityQueueDepth1))
                    .setEgresspriorityqueuedepth2(fetchParamStr(egressPriorityQueueDepth2))
                    .setEgresspriorityqueuedepth3(fetchParamStr(egressPriorityQueueDepth3))
                    .setEgresspriorityqueuedepth4(fetchParamStr(egressPriorityQueueDepth4))
                    .setEgresspriorityqueuedepth5(fetchParamStr(egressPriorityQueueDepth5))
                    .setEgresspriorityqueuedepth6(fetchParamStr(egressPriorityQueueDepth6))
                    .setEgresspriorityqueuedepth7(fetchParamStr(egressPriorityQueueDepth7))
                    .setEgresspriorityqueuedepth8(fetchParamStr(egressPriorityQueueDepth8));

        } else {
            param.setHqosmode(fetchParamSelect(hqosMode)).setL0nodescheme(fetchParamSelect(l0nodeScheme))
                    .setL1nodescheme(fetchParamSelect(l1nodeScheme)).setL2nodescheme(fetchParamSelect(l2nodeScheme))
                    .setL3nodescheme(fetchParamSelect(l3nodeScheme)).setL4queuegroupscheme(fetchParamSelect(l4queueGroupScheme))
                    .setL4groupnodescheme(fetchParamSelect(l4groupNodeScheme)).setPriorityqueuedepth1(fetchParamStr(priorityQueueDepth1))
                    .setPriorityqueuedepth2(fetchParamStr(priorityQueueDepth2)).setPriorityqueuedepth3(fetchParamStr(priorityQueueDepth3))
                    .setPriorityqueuedepth4(fetchParamStr(priorityQueueDepth4)).setPriorityqueuedepth5(fetchParamStr(priorityQueueDepth5));
        }
        if (paramChanged) {
            hardwareService.addSwHardwareConfigs(hardwareId, hardwareName, param);
        }
        closeStage();
    }

    private String fetchStr(TextField field) {
        String text = field.getText().trim();
        try {
            Class<?> clazz = beforeConfig.getClass();
            Field f = clazz.getDeclaredField(field.getId().toLowerCase());
            f.setAccessible(true);
            Object obj = f.get(beforeConfig);
            String orig = (null == obj ? "" : (String)obj);
            if (!text.equals(orig)) {
                changed = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    private String fetchSelect(ComboBox box) {
        String select = box.getSelectionModel().getSelectedItem().toString();
        try {
            Class<?> clazz = beforeConfig.getClass();
            Field f = clazz.getDeclaredField(box.getId().toLowerCase());
            f.setAccessible(true);
            Object obj = f.get(beforeConfig);
            String orig = (null == obj ? "" : (String)obj);
            if (!select.equals(orig)) {
                changed = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return select;
    }

    private String fetchParamStr(TextField field) {
        String text = field.getText().trim();
        try {
            Class<?> clazz = beforeParam.getClass();
            Field f = clazz.getDeclaredField(field.getId().toLowerCase());
            f.setAccessible(true);
            Object obj = f.get(beforeParam);
            String orig = (null == obj ? "" : (String)obj);
            if (!text.equals(orig)) {
                paramChanged = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    private String fetchParamSelect(ComboBox box) {
        String select = box.getSelectionModel().getSelectedItem().toString();
        try {
            Class<?> clazz = beforeParam.getClass();
            Field f = clazz.getDeclaredField(box.getId().toLowerCase());
            f.setAccessible(true);
            Object obj = f.get(beforeParam);
            String orig = (null == obj ? "" : (String)obj);
            if (!select.equals(orig)) {
                paramChanged = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return select;
    }

    private void setFieldText(TextField field, String text, String defaultVal) {
        if (StringUtils.isEmpty(text)) {
            field.setText(defaultVal);
        } else {
            field.setText(text);
        }
    }
}
