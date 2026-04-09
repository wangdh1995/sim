package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.controller.EditPopWindowCtrl;
import com.shforegoer.sim.model.*;
import com.shforegoer.sim.service.EntityDataManageService;
import com.shforegoer.sim.service.ModelRetrieverService;
import com.shforegoer.sim.utils.CommonToolUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

public class AclDataHandler implements PopWindowHandler {

    private static String parent_key = "hardwareId";

    private EntityDataManageService entityDataManageService = new EntityDataManageService();

    private ModelRetrieverService retriever = new ModelRetrieverService();

    @Override
    public List<Node> initWindowContent(EditPopWindowCtrl editWindowCtrl, SimDataHier parent, VBox contentVB) {
        List<Node> list = new ArrayList<>();
        for (ColumnObject item : MatrixObjEntity.swaclMXObject().getColumnList()) {
            Node hbox;
            if (item.getName().equalsIgnoreCase("ACTION")) {
//                List<String> actions = Arrays.asList("Deny", "Permit", "Redirect", "Mirror");
                List<String> actions = Arrays.asList("Deny", "Permit");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "Deny", actions, true);
            } else if (item.getName().equalsIgnoreCase("PROTOCOLTYPE")) {
                List<String> protocols = Arrays.asList("all", "icmp", "tcp", "udp", "rdma", "gre", "igmp", "ospf");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "all", protocols, true);
            } else if (item.getName().equalsIgnoreCase("SRCANY")
                    || item.getName().equalsIgnoreCase("DSTANY")) {
                List<String> states = Arrays.asList("0", "1");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "0", states, true);
            } else if (item.getName().equalsIgnoreCase("VLANID")) {
                List<SwVlanEntity> vlanList = retriever.findVlanByHardware(parent.getId());
                List<String> vlans = vlanList.stream().map(SwVlanEntity::getVid).collect(Collectors.toList());
                vlans.add(0, "");
                hbox = createChoice(item.getName().toLowerCase(), item.getDesc() + ":", "", vlans, true);
            } else {
                hbox = createRow(item.getName().toLowerCase(), item.getDesc() + ":", null, true);
            }
            list.add(hbox);
        }
        Node hbox = createRow(parent_key, parent_key + ":", "" + parent.getId(), false);
        hbox.setVisible(false);
        list.add(hbox);
        return list;
    }

    @Override
    public void loadEntityData(BaseEntity entity, VBox contentVB) {
        List<String> fieldList = MatrixObjEntity.swaclMXObject().getColumns().stream().map(e->e.toLowerCase()).collect(Collectors.toList());
        Map<String, String> map = CommonToolUtil.getDeclaredFields(SwAclEntity.class, entity, fieldList);
        for (ColumnObject item : MatrixObjEntity.swaclMXObject().getColumnList()) {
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
        for (ColumnObject item : MatrixObjEntity.swaclMXObject().getColumnList()) {
            if (item.getType().equalsIgnoreCase("Enum")) {
                ComboBox field = (ComboBox) contentVB.lookup("#" + item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), field.getSelectionModel().getSelectedItem().toString());
            } else {
                TextField field = (TextField) contentVB.lookup("#" + item.getName().toLowerCase());
                map.put(item.getName().toLowerCase(), null == field.getText() ? "" : field.getText());
            }
        }
        TextField field = (TextField) contentVB.lookup("#" + parent_key);
        map.put(parent_key, field.getText());

        try {
            Class<SwAclEntity> clazz = SwAclEntity.class;
            SwAclEntity obj = clazz.newInstance();
            if (null != entity) {
                obj = (SwAclEntity) entity;
            }
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, new SimpleStringProperty(map.get(f.getName())));
            }
            obj = this.entityDataManageService.addOrUpdateSwAclEntity(obj, "Advance", Integer.valueOf(map.get(parent_key)));
            return obj;
        } catch (Exception e) {
        }
        return null;
    }

    @Override
    public Integer delEntity(BaseEntity entity) {
        return this.entityDataManageService.deleteSwAclEntity(Integer.valueOf(entity.getGid()));
    }
}
