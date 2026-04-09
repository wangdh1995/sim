package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.HardwareConfigBO;
import com.shforegoer.sim.model.PO.HardwarePortPO;
import com.shforegoer.sim.model.SwitchConfigBO;
import com.shforegoer.sim.model.enums.PortBondEnum;
import com.shforegoer.sim.service.HardwareService;
import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.LangUtils;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.List;

@FXController(path = "fxml/EndSystemConfig.fxml")
@FXWindow(title = "EndSystem Settings", icon = "AppIcon.png")
public class EndSystemConfigCtrl extends FXBaseController {
    @FXML
    private ComboBox status;

    @FXML
    private TextField maxSQwqe;
    @FXML
    private TextField maxRQwqe;
    @FXML
    private TextField maxCQwqe;

    @FXML
    private TextField depth0;
    @FXML
    private TextField maxbandwidth0;
    @FXML
    private TextField depth1;
    @FXML
    private TextField maxbandwidth1;
    @FXML
    private TextField depth3;
    @FXML
    private TextField maxbandwidth3;

    @FXML
    private TextField priority;

    @FXML
    private ComboBox congestDrop;
    @FXML
    private ComboBox arbiterPrio;

    @FXML
    private ComboBox mode;

    @FXML
    private ComboBox lfc;
    @FXML
    private TextField lfcThh;
    @FXML
    private TextField lfcThl;
    @FXML
    private TextField pfc;
    @FXML
    private ComboBox pfcType;
    @FXML
    private TextField pfcThh0;
    @FXML
    private TextField pfcThl0;
    @FXML
    private TextField pfcThh1;
    @FXML
    private TextField pfcThl1;
    @FXML
    private TextField pfcThh2;
    @FXML
    private TextField pfcThl2;
    @FXML
    private TextField pfcThh3;
    @FXML
    private TextField pfcThl3;

    @FXML
    private ComboBox ptpMode;
    @FXML
    private TextField ptpPeriod;
    @FXML
    private TextField ptpAccuracy;

    @FXML
    private TextField pciePeriod;
    @FXML
    private TextField pcieDepth;

    private Integer hardwareId;
    private String hardwareName;
    private SwitchConfigBO beforeConfig;    //配置前的对象
    private HardwareConfigBO beforeParam;   //配置前的参数对象
    private boolean changed = false;        //配置值是否发生变更
    private boolean paramChanged = false;   //参数配置是否发生变更

    private HardwareService hardwareService = new HardwareService();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(false, false);

        //初始化下拉框的选项
        this.status.getItems().addAll("ON", "OFF");
        this.status.setValue("ON");

        this.congestDrop.getItems().addAll("0", "1");
        this.congestDrop.setValue("0");

        this.arbiterPrio.getItems().addAll("0", "1");
        this.arbiterPrio.setValue("0");

        this.mode.getItems().addAll(PortBondEnum.M0.getName());
        this.mode.setValue(PortBondEnum.M0.getName());

        this.lfc.getItems().addAll("ON", "OFF");
        this.lfc.setValue("OFF");

//        this.pfcType.getItems().addAll("VLAN-Based", "DSCP-Based");
        this.pfcType.getItems().addAll("VLAN-Based");
        this.pfcType.setValue("VLAN-Based");

        this.ptpMode.getItems().addAll("", "Master", "Slave");
        this.ptpMode.setValue("");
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
        List<HardwarePortPO> portList = hardwareService.findPortsByHwId(hardwareId);
        boolean modeDisable = true;
        int linkedNum = 0;
        for (HardwarePortPO tmp : portList) {
            if (StringUtils.isNotEmpty(tmp.getLinkedHwName())) {
                linkedNum++;
                if (linkedNum > 1) {
                    modeDisable = false;
                    break;
                }
            }
        }
        SwitchConfigBO configBO = hardwareService.findSwitchConfigById(hardwareId);
        HardwareConfigBO config = hardwareService.findEsConfigByHardwareId(hardwareId);
        if (null == config) {
            config = new HardwareConfigBO();
        }
        if (StringUtils.isEmpty(configBO.getStatus())) {
            status.setValue("ON");
        } else {
            status.setValue(CommonToolUtil.transformString(configBO.getStatus()));
        }
        this.setFieldText(maxSQwqe, config.getMaxSQwqe(), "1000");
        this.setFieldText(maxRQwqe, config.getMaxRQwqe(), "1000");
        this.setFieldText(maxCQwqe, config.getMaxCQwqe(), "1000");
        this.setFieldText(depth0, config.getNicDepth0(), "1000");
        this.setFieldText(maxbandwidth0, config.getNicMaxbandwidth0(), "1000");
        this.setFieldText(depth1, config.getNicDepth1(), "1000");
        this.setFieldText(maxbandwidth1, config.getNicMaxbandwidth1(), "1000");
        this.setFieldText(depth3, config.getNicDepth3(), "1000");
        this.setFieldText(maxbandwidth3, config.getNicMaxbandwidth3(), "1000");
        this.setFieldText(priority, config.getPriority(), "00112233");
        congestDrop.setValue(StringUtils.isEmpty(config.getSwCongestDrop()) ? "0" : config.getSwCongestDrop());
        arbiterPrio.setValue(StringUtils.isEmpty(config.getSwArbiterPrio()) ? "0" : config.getSwArbiterPrio());
        mode.setValue(StringUtils.isEmpty(config.getBondStrategy()) ? PortBondEnum.M0.getName() : config.getBondStrategy());
        mode.setDisable(modeDisable);
        lfc.setValue(StringUtils.isEmpty(config.getLfc()) ? "ON" : CommonToolUtil.transformString(config.getLfc()));
        this.setFieldText(lfcThh, config.getLfcThh(), "0.7");
        this.setFieldText(lfcThl, config.getLfcThl(), "0.5");
        this.setFieldText(pfc, config.getPfc(), "0000");
        if (StringUtils.isEmpty(config.getPfctype())) {
            pfcType.setValue("VLAN-Based");
        } else {
            pfcType.setValue(config.getPfctype());
        }
        this.setFieldText(pfcThh0, config.getPfcThh0(), "0.7");
        this.setFieldText(pfcThl0, config.getPfcThl0(), "0.5");
        this.setFieldText(pfcThh1, config.getPfcThh1(), "0.7");
        this.setFieldText(pfcThl1, config.getPfcThl1(), "0.5");
        this.setFieldText(pfcThh2, config.getPfcThh2(), "0.7");
        this.setFieldText(pfcThl2, config.getPfcThl2(), "0.5");
        this.setFieldText(pfcThh3, config.getPfcThh3(), "0.7");
        this.setFieldText(pfcThl3, config.getPfcThl3(), "0.5");
        if (StringUtils.isEmpty(config.getPtpMode())) {
            ptpMode.setValue("");
        } else {
            ptpMode.setValue(config.getPtpMode());
        }
        this.setFieldText(ptpPeriod, config.getPtpPeriod(), "100");
        this.setFieldText(ptpAccuracy, config.getPtpAccuracy(), "1");
        this.setFieldText(pciePeriod, config.getPcieperiod(), "1000");
        this.setFieldText(pcieDepth, config.getPciedepth(), "1000");
        beforeConfig = configBO;
        beforeParam = config;
    }

    /**
     * 保存配置
     */
    public void clickBtn() {
        SwitchConfigBO config1 = new SwitchConfigBO();
        config1.setStatus(""+CommonToolUtil.transformBinary(fetchSelect(status)));
        if (changed) {
            config1.setModel(Constants.HWTYPE_GPM);
            config1.setAclStartTime("0");
            config1.setAclEndTime("0");
            hardwareService.updateSwitchConfig(hardwareId,  config1);
        }

        HardwareConfigBO config = new HardwareConfigBO();
        config.setMaxSQwqe(fetchParamStr(maxSQwqe, "1000")).setMaxRQwqe(fetchParamStr(maxRQwqe, "1000"))
                .setMaxCQwqe(fetchParamStr(maxCQwqe, "1000")).setNicDepth0(fetchParamStr(depth0, "1000"))
                .setNicMaxbandwidth0(fetchParamStr(maxbandwidth0, "1000")).setNicDepth1(fetchParamStr(depth1, "1000"))
                .setNicMaxbandwidth1(fetchParamStr(maxbandwidth1, "1000")).setNicDepth3(fetchParamStr(depth3, "1000"))
                .setNicMaxbandwidth3(fetchParamStr(maxbandwidth3, "1000")).setPriority(fetchParamStr(priority, "00112233"))
                .setSwCongestDrop(fetchParamSelect(congestDrop)).setSwArbiterPrio(fetchParamSelect(arbiterPrio))
                .setBondStrategy(fetchParamSelect(mode)).setLfc(""+CommonToolUtil.transformBinary(fetchParamSelect(lfc)))
                .setLfcThh(fetchParamStr(lfcThh, "")).setLfcThl(fetchParamStr(lfcThl, ""))
                .setPfc(fetchParamStr(pfc, "0000")).setPfctype(fetchParamSelect(pfcType))
                .setPfcThh0(fetchParamStr(pfcThh0, "")).setPfcThl0(fetchParamStr(pfcThl0, ""))
                .setPfcThh1(fetchParamStr(pfcThh1, "")).setPfcThl1(fetchParamStr(pfcThl1, ""))
                .setPfcThh2(fetchParamStr(pfcThh2, "")).setPfcThl2(fetchParamStr(pfcThl2, ""))
                .setPfcThh3(fetchParamStr(pfcThh3, "")).setPfcThl3(fetchParamStr(pfcThl3, ""))
                .setPtpMode(fetchParamSelect(ptpMode))
                .setPtpPeriod(fetchParamStr(ptpPeriod, "100")).setPtpAccuracy(fetchParamStr(ptpAccuracy, "1"))
                .setPcieperiod(fetchParamStr(pciePeriod, "1000")).setPciedepth(fetchParamStr(pcieDepth, "1000"));

        if (paramChanged) {
            hardwareService.addEsHardwareConfigs(hardwareId, hardwareName, config);
        }
        closeStage();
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

    private String fetchParamStr(TextField field, String defValue) {
        String text = field.getText().trim();
        if (StringUtils.isEmpty(text)) {
            text = defValue;
        }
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
