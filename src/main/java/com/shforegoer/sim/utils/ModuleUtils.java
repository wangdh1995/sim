package com.shforegoer.sim.utils;

import com.shforegoer.sim.model.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ModuleUtils {

    private static final DataFormat SERIALIZED_MIME_TYPE = new DataFormat("application/x-java-serialized-object");

    /**
     * 方法描述：根据columnList(表头集合)、dataList(数据集合)初始化tableView
     * 注意：设置TableView的宽高去适应界面的大小行不通，只能设置父元素的大小，让TableView自适应
     *
     * @param tableView  tableView对象
     * @param columnList 表格字段集合
     * @param dataList   表格数据集合
     */
    public static void createDynamicTable(TableView tableView, List<TableColumn> columnList, List dataList) {
        // 设置表格可编辑
        tableView.setEditable(false);
        // 设置多选
        tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        // 去掉空白多余列
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        // 设置表头选项按钮可见
        tableView.setTableMenuButtonVisible(true);

        tableView.setRowFactory(tv1->{
            TableRow<BaseEntity> row = new TableRow<>();

            row.setOnDragDetected(event -> {
                if (! row.isEmpty()) {
                    Integer index = row.getIndex();
                    Dragboard db = row.startDragAndDrop(TransferMode.MOVE);
                    db.setDragView(row.snapshot(null, null));
                    ClipboardContent cc = new ClipboardContent();
                    cc.put(SERIALIZED_MIME_TYPE, index);
                    db.setContent(cc);
                    event.consume();
                }
            });

            row.setOnDragOver(event -> {
                Dragboard db = event.getDragboard();
                if (db.hasContent(SERIALIZED_MIME_TYPE)) {
                    if (row.getIndex() != ((Integer)db.getContent(SERIALIZED_MIME_TYPE)).intValue()) {
                        event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
                        event.consume();
                    }
                }
            });

            row.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                if (db.hasContent(SERIALIZED_MIME_TYPE)) {
                    int draggedIndex = (Integer) db.getContent(SERIALIZED_MIME_TYPE);
                    Object t = tableView.getItems().remove(draggedIndex);
                    int dropIndex ;
                    if (row.isEmpty()) {
                        dropIndex = tableView.getItems().size() ;
                    } else {
                        dropIndex = row.getIndex();
                    }
                    tableView.getItems().add(dropIndex, t);
                    event.setDropCompleted(true);
                    tableView.getSelectionModel().select(dropIndex);
                    event.consume();
                }
            });
            return row;
        });

        // 设置表头
        tableView.getColumns().addAll(columnList);
    }

    /**
     * 根据isCheckBox、columns创建表格表头
     *
     * @param isCheckBox 是否创建多选列
     * @param columns    bean字段对应中文集合
     * @return
     */
    public static List<TableColumn> createColumn(boolean isCheckBox, LinkedHashMap<String, String> columns, List<String> delList, List<String> updList) {
        List<TableColumn> columnList = new ArrayList<>();
        // 多选框
        if (isCheckBox) {
            TableColumn<BaseEntity, CheckBox> checkCol = new TableColumn("单选框");
            checkCol.setMinWidth(30);
            checkCol.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<BaseEntity, CheckBox>, ObservableValue<CheckBox>>() {
                @Override
                public ObservableValue<CheckBox> call(TableColumn.CellDataFeatures<BaseEntity, CheckBox> param) {
                    CheckBox checkBox = new CheckBox();
                    // 设置checkBox居中，貌似没用
                    checkBox.setAlignment(Pos.CENTER);
                    checkBox.setOnAction(event -> {
                        boolean selected = checkBox.isSelected();
                        String gid = param.getValue().getGid();
                        if (selected) {
                            delList.add(gid);
                            updList.removeAll(updList);
                            updList.add(gid);
                            System.out.println("Selected: " + gid);
                        } else {
                            delList.remove(gid);
                            updList.remove(gid);
                            System.out.println("Unselected: " + gid);
                        }
                    });
                    return new ReadOnlyObjectWrapper<CheckBox>(checkBox);
                }
            });
            columnList.add(checkCol);
        }

        // 序号列
//        TableColumn seqCol = new TableColumn("gid");
//        seqCol.setMinWidth(20);
//        seqCol.setCellValueFactory(new PropertyValueFactory<AppEntity, String>("gid"));
//        columnList.add(seqCol);

//        Map<String, Double> defaultWidthMap = getDefaultWidthMap();

        // 创建其他表头
        columns.forEach((k, v) -> {
            TableColumn<BaseEntity, String> column = new TableColumn(v);
            if (getDateColSet().contains(k)) {
                formatDateTimeCol(column);
            }
//            if (Objects.isNull(defaultWidthMap.get(k))) {
//                // 没有默认长度，设置100宽度
//                column.setMinWidth(100);
//            } else {
//                column.setMinWidth(defaultWidthMap.get(k));
//            }
            column.setCellValueFactory(new PropertyValueFactory<BaseEntity, String>(k));
//            if (k.equals("gid")) {
//                column.setCellFactory(tableColumn -> new EditingCell<>(BaseEntity::setGid));
//            } else {
                column.setCellFactory(TextFieldTableCell.forTableColumn());
//            column.setOnEditCommit(event -> {
//                String newvalue = event.getNewValue();
//                BaseEntity rowValue = event.getRowValue();
//                BaseEntity rowValue2 = event.getTableView().getItems().get(event.getTablePosition().getRow());
//
//                System.out.println(k+"  " + v + " " + newvalue + " "+rowValue.getGid());
//            });
            columnList.add(column);
        });
        return FXCollections.observableArrayList(columnList);
    }

    /**
     * 获取时间字段集合
     *
     * @return
     */
    public static Set<String> getDateColSet() {
        Set<String> colSet = new HashSet<>();
        colSet.add("createTime");
        colSet.add("editTime");
        return colSet;
    }

    /**
     * 获取默认字段对应长度集合
     *
     * @return
     */
    public static Map<String, Double> getDefaultWidthMap() {
        Map<String, Double> map = new HashMap<>();
        map.put("gid", 200.00);
        return map;
    }

    /**
     * 格式化时间字段(Java8)
     *
     * @param column
     */
    public static void formatDateTimeCol(TableColumn column) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        column.setCellFactory(data -> {
            TableCell<Object, LocalDateTime> cell = new TableCell<Object, LocalDateTime>() {
                @Override
                protected void updateItem(LocalDateTime item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setText(null);
                    } else {
                        if (item != null)
                            this.setText(format.format(item));
                    }
                }
            };
            return cell;
        });
    }

    /**
     * 刷新tableView
     *
     * @param tableView
     * @param dataList
     */
    public static void refresh(TableView tableView, List dataList) {
        ObservableList items = tableView.getItems();
        items.removeAll(items);
        items.addAll(dataList);
        tableView.refresh();
    }
}
