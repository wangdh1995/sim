package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.controller.EditPopWindowCtrl;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.service.EntityDataManageService;
import com.shforegoer.sim.service.HardwareService;
import com.shforegoer.sim.utils.CommonToolUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.apache.commons.collections4.MapUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class AppDataHandler implements PopWindowHandler {

    private EntityDataManageService entityDataManageService = new EntityDataManageService();

    private HardwareService hardwareService = new HardwareService();

    private Map<String, Integer> cpuCoreMap = new HashMap<>();
    private Map<String, String> cpuMacMap = new HashMap<>();

    @Override
    public List<Node> initWindowContent(EditPopWindowCtrl editWindowCtrl, SimDataHier parent, VBox contentVB) {
        List<Node> list = new ArrayList<>();
        for (ColumnObject item : MatrixObjEntity.appMXObject().getColumnList()) {
            Node hbox;
            if (item.getName().equalsIgnoreCase("APPID")) {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", "", false);
            }
            else if (item.getName().equalsIgnoreCase("hardware")) {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", parent.getName(), false);
            }
            else if (item.getName().equalsIgnoreCase("CPU")) {
                Map<String, String> paramsMap = hardwareService.findHardwareConfigsByHwId(parent.getId());
                Integer cpuNum = MapUtils.getInteger(paramsMap,"CPUNum", 0);
                List<String> cpuList = new ArrayList<>();
                for (int i = 0; i < cpuNum; i++) {
                    String cpuName = MapUtils.getString(paramsMap,"CPU#"+i+"_Name", "");
                    cpuList.add(cpuName);
                    cpuCoreMap.put(cpuName, MapUtils.getInteger(paramsMap,"CPU#"+i+"_Core", 1));
                    cpuMacMap.put(cpuName, MapUtils.getString(paramsMap,"CPU#"+i+"_Mac", ""));
                }
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "1", cpuList, true);
                ComboBox choiceBox = (ComboBox)((HBox)hbox).getChildren().get(1);
                choiceBox.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
                    @Override
                    public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                        TextField txtField = (TextField) contentVB.lookup("#macaddress");
                        txtField.setText(cpuMacMap.get(choiceBox.getItems().get((Integer)newValue)));
                    }
                });
            }
            else if (item.getName().equalsIgnoreCase("MACADDRESS")) {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", cpuMacMap.get("1"), false);
            }
            else {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", null, true);
            }
            list.add(hbox);
        }
        return list;
    }

    @Override
    public void loadEntityData(BaseEntity entity, VBox contentVB) {
        List<String> fieldList = MatrixObjEntity.appMXObject().getColumns().stream().map(e->e.toLowerCase()).collect(Collectors.toList());
        Map<String, String> map = CommonToolUtil.getDeclaredFields(AppEntity.class, entity, fieldList);
        for (ColumnObject item : MatrixObjEntity.appMXObject().getColumnList()) {
            if (item.getName().equalsIgnoreCase("CPU")) {
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                field.setValue(map.get(item.getName().toLowerCase()));
            } else {
                TextField field = (TextField) contentVB.lookup("#"+item.getName().toLowerCase());
                field.setText(map.get(item.getName().toLowerCase()));
            }
        }
    }

    @Override
    public BaseEntity saveEntity(BaseEntity entity, VBox contentVB) {
        Map<String, String> map = new LinkedHashMap<>();
        for (ColumnObject item : MatrixObjEntity.appMXObject().getColumnList()) {
            if (item.getName().equalsIgnoreCase("CPU")) {
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), field.getSelectionModel().getSelectedItem().toString());
            } else {
                TextField field = (TextField) contentVB.lookup("#"+item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), field.getText());
            }
        }
        try {
            Class<AppEntity> clazz = AppEntity.class;
            AppEntity obj = clazz.newInstance();
            if (null != entity) {
                obj = (AppEntity) entity;
            }
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, new SimpleStringProperty(map.get(f.getName())));
            }
            obj = this.entityDataManageService.addOrUpdateAppEntity(obj);
            return obj;
        } catch (Exception e) {
        }
        return null;
    }

    @Override
    public Integer delEntity(BaseEntity entity) {
        return this.entityDataManageService.deleteAppEntity(Integer.valueOf(entity.getGid()));
    }
}
