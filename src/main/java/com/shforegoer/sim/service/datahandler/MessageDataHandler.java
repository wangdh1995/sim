package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.controller.EditPopWindowCtrl;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.HardwarePO;
import com.shforegoer.sim.service.EntityDataManageService;
import com.shforegoer.sim.service.HardwareService;
import com.shforegoer.sim.service.ModelRetrieverService;
import com.shforegoer.sim.utils.CommonToolUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.apache.commons.collections4.CollectionUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class MessageDataHandler implements PopWindowHandler {

    private EntityDataManageService entityDataManageService = new EntityDataManageService();

    private HardwareService hardwareService = new HardwareService();

    private ModelRetrieverService retriever = new ModelRetrieverService();

    @Override
    public List<Node> initWindowContent(EditPopWindowCtrl editWindowCtrl, SimDataHier parent, VBox contentVB) {
        List<Node> list = new ArrayList<>();
        HBox destEsName = null;
        HBox destAppName = null;
        final List<String> appColumn = new ArrayList<>();
        for (ColumnObject item : MatrixObjEntity.msgMXObject().getColumnList()) {
            Node hbox;
            if (item.getName().equalsIgnoreCase("MSGTYPE")) {
                List<String> msgTypes = Arrays.asList("UDP", "TCP", "RDMA");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "UDP", msgTypes, true);
            } else if (item.getName().equalsIgnoreCase("QPTYPE")) {
                List<String> qpTypes = Arrays.asList("UD", "RC");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "", qpTypes, true);
            } else if (item.getName().equalsIgnoreCase("PRIORITY")) {
                List<String> priorities = Arrays.asList("0", "1", "2", "3");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "0", priorities, true);
            } else if (item.getName().equalsIgnoreCase("SENDTYPE")) {
                List<String> directions = Arrays.asList("Unicast", "Broadcast");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "Unicast", directions, true);
            } else if (item.getName().equalsIgnoreCase("DESTESNAME")) {
                List<HardwarePO> hd = hardwareService.findAllActiveHardwares();
                List<String> hdNames = hd.stream().map(HardwarePO::getName).collect(Collectors.toList());
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", null, hdNames, true);
                destEsName = (HBox) hbox;
            } else if (item.getName().equalsIgnoreCase("DESTAPP")) {
                appColumn.add(item.getDesc());
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", null, Arrays.asList("1"), true);
                destAppName = (HBox) hbox;
            } else if (item.getName().equalsIgnoreCase("DESTCPU")
                    || item.getName().equalsIgnoreCase("DESTCORE")
                    || item.getName().equalsIgnoreCase("DESTPARTITION")
                    || item.getName().equalsIgnoreCase("DESTIP")
                    || item.getName().equalsIgnoreCase("DESTMAC")) {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", null, false);
            } else {
                String defaultVal = null;
                if (item.getName().equalsIgnoreCase("NAME")) {
                    if (parent.getName().startsWith("HF_")) {
                        defaultVal = "MSG_" + parent.getName().substring(3) + "_";
                    } else {
                        defaultVal = "MSG_" + parent.getName() + "_";
                    }
                }
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", defaultVal, true);
            }
            list.add(hbox);
        }
        ((ComboBox)(destEsName.getChildren().get(1))).valueProperty()
                .addListener((obs, oldValue, newValue) -> {
                    if (null == newValue) return;
                    List<AppEntity> appList = retriever.findApplicationsByHardware(newValue.toString());
                    List<String> appNames = appList.stream().map(AppEntity::getName).collect(Collectors.toList());
                    for (Node tmp : list) {
                        ObservableList list1 = ((HBox)tmp).getChildren();
                        if (((Label)list1.get(0)).getText().equals(appColumn.get(0)+":")) {
                            ((ComboBox)list1.get(1)).setItems(FXCollections.observableArrayList(appNames));
                            break;
                        }
                    }
                });
        ((ComboBox)(destAppName.getChildren().get(1))).valueProperty()
                .addListener((obs, oldValue, newValue) -> {
                    if (null == newValue) return;
                    List<AppEntity> appList = retriever.findApplicationByName(newValue.toString());
                    if (CollectionUtils.isNotEmpty(appList)) {
                        AppEntity app = appList.get(0);
                        fillTextField("DESTCPU", app.getCpu(), contentVB);
                        fillTextField("DESTCORE", app.getCore(), contentVB);
                        fillTextField("DESTPARTITION", app.getPartitionid(), contentVB);
                        fillTextField("DESTIP", app.getIpaddress(), contentVB);
                        fillTextField("DESTMAC", app.getMacaddress(), contentVB);
                    }
                });

        Node hbox = createRow("appid", "appid:", ((AppEntity)parent.getData()).getGid(), false);
        hbox.setVisible(false);
        list.add(hbox);
        return list;
    }

    @Override
    public void loadEntityData(BaseEntity entity, VBox contentVB) {
        List<String> fieldList = MatrixObjEntity.msgMXObject().getColumns().stream().map(e->e.toLowerCase()).collect(Collectors.toList());
        Map<String, String> map = CommonToolUtil.getDeclaredFields(MsgEntity.class, entity, fieldList);
        for (ColumnObject item : MatrixObjEntity.msgMXObject().getColumnList()) {
            if (item.getType().equalsIgnoreCase("Enum")) {
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                field.setValue(map.get(item.getName().toLowerCase()));
            } else {
                TextField field = (TextField) contentVB.lookup("#" + item.getName().toLowerCase());
                field.setText(map.get(item.getName().toLowerCase()));
            }
        }
    }

    @Override
    public BaseEntity saveEntity(BaseEntity entity, VBox contentVB) {
        Map<String, String> map = new LinkedHashMap<>();
        for (ColumnObject item : MatrixObjEntity.msgMXObject().getColumnList()) {
            if (item.getType().equalsIgnoreCase("Enum")) {
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                if (null == field.getSelectionModel().getSelectedItem()) {
                    map.put(item.getName().toLowerCase(), "");
                } else {
                    map.put(item.getName().toLowerCase(), field.getSelectionModel().getSelectedItem().toString());
                }
            } else {
                TextField field = (TextField) contentVB.lookup("#" + item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), field.getText());
            }
        }
        TextField field = (TextField) contentVB.lookup("#appid");
        map.put("appid", field.getText());

        try {
            Class<MsgEntity> clazz = MsgEntity.class;
            MsgEntity obj = clazz.newInstance();
            if (null != entity) {
                obj = (MsgEntity) entity;
            }
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, new SimpleStringProperty(map.get(f.getName())));
            }
            obj = this.entityDataManageService.addOrUpdateMsgEntity(obj);
            return obj;
        } catch (Exception e) {
        }
        return null;
    }

    @Override
    public Integer delEntity(BaseEntity entity) {
        return this.entityDataManageService.deleteMsgEntity(Integer.valueOf(entity.getGid()));
    }

    private void fillTextField(String field, String value, VBox contentVB) {
        TextField txtField = (TextField) contentVB.lookup("#" + field.toLowerCase());
        txtField.setText(value);
    }
}
