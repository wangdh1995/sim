package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.controller.EditPopWindowCtrl;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.HardwarePO;
import com.shforegoer.sim.model.PO.HardwarePortPO;
import com.shforegoer.sim.service.EntityDataManageService;
import com.shforegoer.sim.service.HardwareService;
import com.shforegoer.sim.service.ModelRetrieverService;
import com.shforegoer.sim.utils.CommonToolUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class SwitchDataHandler implements PopWindowHandler {

    private static String parent_key = "hardwareId";

    private EntityDataManageService entityDataManageService = new EntityDataManageService();

    private HardwareService hardwareService = new HardwareService();

    private ModelRetrieverService retriever = new ModelRetrieverService();

    private final List<Node> vlanNodes = new ArrayList<>();

    private EditPopWindowCtrl editWindowCtrl;

    private String linkedHwName = "";

    private String linkedPortName = "";

    private TextField vlansField;

    @Override
    public List<Node> initWindowContent(EditPopWindowCtrl editWindowCtrl, SimDataHier parent, VBox contentVB) {
        this.editWindowCtrl = editWindowCtrl;
        final List<Node> list = new ArrayList<>();
        HBox linkedHwName = null;
        HBox trunkModesHB = null;
        final List<String> portColumn = new ArrayList<>();
        for (ColumnObject item : MatrixObjEntity.swportMXObject().getColumnList()) {
            Node hbox;
            if (item.getName().equalsIgnoreCase("LINKEDHWNAME")) {
                List<HardwarePO> hd = hardwareService.findAllActiveHardwares();
                List<String> hdNames = hd.stream().map(HardwarePO::getName).collect(Collectors.toList());
                hdNames.add(0, "");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", null, hdNames, true);
                linkedHwName = (HBox) hbox;
            }
            else if (item.getName().equalsIgnoreCase("LINKEDHWPORT")) {
                portColumn.add(item.getDesc());
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", null, Arrays.asList("1"), true);
            }
            else if (item.getName().equalsIgnoreCase("STATE")) {
                List<String> states = Arrays.asList("ON", "OFF");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "ON", states, true);
            }
            else if (item.getName().equalsIgnoreCase("PVID")) {
                List<SwVlanEntity> vlanList = retriever.findVlanByHardware(parent.getId());
                List<String> vlans = vlanList.stream().map(SwVlanEntity::getVid).collect(Collectors.toList());
                vlans.add(0, "");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "", vlans, true);
                Node tmp = createMultiVlanRow("VLANS", item.getDesc() + "S:", null, parent.getId());
                tmp.setVisible(false);
                ((TextField)((HBox) tmp).getChildren().get(1)).setPromptText("多个VLAN用,号隔开");
                vlanNodes.clear();
                vlanNodes.add(tmp);
                vlanNodes.add(hbox);
                list.add(tmp);
            }
            else if (item.getName().equalsIgnoreCase("TRUNKMODE")) {
                list.add(createSeprator("VLAN Config"));
                List<String> trunkModes = Arrays.asList("ON", "OFF");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "OFF", trunkModes, true);
                trunkModesHB = (HBox) hbox;
            }
            else if (item.getName().equalsIgnoreCase("LFC")) {
                list.add(createSeprator("Flow Control Config"));
                List<String> lfcStates = Arrays.asList("ON", "OFF");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "OFF", lfcStates, true);
            }
            else if (item.getName().equalsIgnoreCase("ECN")) {
                List<String> lfcStates = Arrays.asList("ON", "OFF");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "OFF", lfcStates, true);
            }
            else if (item.getName().equalsIgnoreCase("PFCTYPE")) {
                List<String> pfcTypes = Arrays.asList("VLAN-Based", "DSCP-Based");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "VLAN-Based", pfcTypes, true);
            }
            else if (item.getName().equalsIgnoreCase("PTPMODE")) {
                list.add(createSeprator("PTP Config"));
                List<String> ptpModes = Arrays.asList("", "Master", "Slave");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "", ptpModes, true);
            }
            else {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", null, true);
            }
            list.add(hbox);
        }
        ((ComboBox)(linkedHwName.getChildren().get(1))).valueProperty()
                .addListener((obs, oldValue, newValue) -> {
                    List<HardwarePortPO> portList = hardwareService.findPortsByHwName(newValue.toString());
                    List<String> portNames = portList.stream().map(HardwarePortPO::getName).collect(Collectors.toList());
                    for (Node tmp : list) {
                        ObservableList list1 = ((HBox)tmp).getChildren();
                        if (((Label)list1.get(0)).getText().equals(portColumn.get(0)+":")) {
                            ((ComboBox)list1.get(1)).setItems(FXCollections.observableArrayList(portNames));
                            break;
                        }
                    }
                });
        ((ComboBox)(trunkModesHB.getChildren().get(1))).valueProperty()
                .addListener((obs, oldValue, newValue) -> {
                    if (newValue.equals("ON")) {
                        vlanNodes.get(0).setVisible(true);
                        vlanNodes.get(1).setVisible(false);
                    }
                    else {
                        vlanNodes.get(0).setVisible(false);
                        vlanNodes.get(1).setVisible(true);
                    }
                });

        Node hbox = createRow(parent_key, parent_key + ":", "" + parent.getId(), false);
        hbox.setVisible(false);
        list.add(hbox);
        return list;
    }

    @Override
    public void loadEntityData(BaseEntity entity, VBox contentVB) {
        List<String> fieldList = MatrixObjEntity.swportMXObject().getColumns().stream().map(e->e.toLowerCase()).collect(Collectors.toList());
        Map<String, String> map = CommonToolUtil.getDeclaredFields(SwPortEntity.class, entity, fieldList);
        for (ColumnObject item : MatrixObjEntity.swportMXObject().getColumnList()) {
            if (item.getType().equalsIgnoreCase("Enum")) {
                if (item.getName().equals("PVID")) {
                    if (map.get("trunkmode").equals("ON")) {
                        TextField field = (TextField) contentVB.lookup("#VLANS");
                        field.setText(map.get(item.getName().toLowerCase()));
                        vlanNodes.get(0).setVisible(true);
                        vlanNodes.get(1).setVisible(false);
                        continue;
                    } else {
                        vlanNodes.get(0).setVisible(false);
                        vlanNodes.get(1).setVisible(true);
                    }
                }
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                String value = map.get(item.getName().toLowerCase());
                if (item.getName().equals("LFC") || item.getName().equals("ECN")) {
                    field.setValue(CommonToolUtil.transformString(value));
                } else {
                    field.setValue(value);
                }
            }  else {
                TextField field = (TextField) contentVB.lookup("#" + item.getName().toLowerCase());
                field.setText(map.get(item.getName().toLowerCase()));
            }
            if (item.getName().equalsIgnoreCase("LINKEDHWNAME")) {
                linkedHwName = map.get(item.getName().toLowerCase());
            }
            else if (item.getName().equalsIgnoreCase("LINKEDHWPORT")) {
                linkedPortName = map.get(item.getName().toLowerCase());
            }
        }
    }

    @Override
    public BaseEntity saveEntity(BaseEntity entity, VBox contentVB) {
        Map<String, String> map = new LinkedHashMap<>();
        boolean changedPortLink = false;
        for (ColumnObject item : MatrixObjEntity.swportMXObject().getColumnList()) {
            if (item.getType().equalsIgnoreCase("Enum")) {
                if (item.getName().equals("PVID")) {
                    if (map.get("trunkmode").equals("ON")) {
                        TextField field = (TextField) contentVB.lookup("#VLANS");
                        map.put(item.getName().toLowerCase(), field.getText());
                        continue;
                    }
                }
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                Object selected = field.getSelectionModel().getSelectedItem();
                if (item.getName().equals("LFC") || item.getName().equals("ECN")) {
                    map.put(item.getName().toLowerCase(), null == selected ? "" : ""+CommonToolUtil.transformBinary(selected.toString()));
                } else {
                    map.put(item.getName().toLowerCase(), null == selected ? "" : selected.toString());
                }

                if (item.getName().equalsIgnoreCase("LINKEDHWNAME")) {
                    if (!map.get(item.getName().toLowerCase()).equalsIgnoreCase(linkedHwName)) {
                        changedPortLink = true;
                    }
                }
                else if (item.getName().equalsIgnoreCase("LINKEDHWPORT")) {
                    if (!map.get(item.getName().toLowerCase()).equalsIgnoreCase(linkedPortName)) {
                        changedPortLink = true;
                    }
                }
            } else {
                TextField field = (TextField) contentVB.lookup("#" + item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), field.getText());
            }
        }
        TextField field = (TextField) contentVB.lookup("#" + parent_key);
        map.put(parent_key, field.getText());

        try {
            Class<SwPortEntity> clazz = SwPortEntity.class;
            SwPortEntity obj = clazz.newInstance();
            if (null != entity) {
                obj = (SwPortEntity) entity;
            }
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, new SimpleStringProperty(map.get(f.getName())));
            }
            obj = this.entityDataManageService.addOrUpdateSwPortEntity(obj, Integer.valueOf(map.get(parent_key)), changedPortLink);
            return obj;
        } catch (IOException ioe) {
            SwPortEntity errObj = new SwPortEntity();
            errObj.setGid("-1");
            errObj.setMsg(ioe.getMessage());
            return errObj;
        } catch (Exception e) {
        }
        return null;
    }

    @Override
    public Integer delEntity(BaseEntity entity) {
        return this.entityDataManageService.deleteSwPortEntity(Integer.valueOf(entity.getGid()));
    }

    private Node createMultiVlanRow(String name, String text, String defaultVal, Integer hardwareId) {
        HBox hbox = new HBox();
        hbox.setSpacing(10);
        VBox.setMargin(hbox, new Insets(10,0,0,0));

        Label label = new Label(text);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPrefWidth(120);
        label.setPrefHeight(30);
        hbox.getChildren().add(label);
        TextField field = new TextField();
        field.setId(name);
        field.setPrefWidth(220);
        field.setPrefHeight(30);
        field.setText(defaultVal);
        field.setDisable(true);
        hbox.getChildren().add(field);
        vlansField = field;
        Button btn = new Button("···");
        btn.setPrefWidth(40);
        btn.setPrefHeight(30);
        btn.setOnAction(event -> {
            this.editWindowCtrl.selection(MatrixObjEntity.TYPE_SWPORT, hardwareId, null == field.getText() ? "" : field.getText());
        });
        hbox.getChildren().add(btn);
        return hbox;
    }

    @Override
    public void popWindowCallback(List<String> list) {
        vlansField.setText(CommonToolUtil.listToString(list));
    }
}
