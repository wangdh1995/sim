package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXSender;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.PO.CustomParams;
import com.shforegoer.sim.model.TestProject;
import com.shforegoer.sim.repo.ConnectionProvider;
import com.shforegoer.sim.repo.SystemDaoImpl;
import com.shforegoer.sim.utils.BdkeJfxUtils;
import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.FileUtils;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.List;

@FXController(path = "fxml/ProjectManage.fxml")
@FXWindow(title = "Manage Projects", icon = "AppIcon.png")
public class ProjectManageCtrl extends FXBaseController {

    @FXML
    private TableView<TestProject> projectTBV;

    @FXML
    private MenuItem openProject, removeProject;

    private SystemDaoImpl systemDao = new SystemDaoImpl();

    private String curProjUrl;     // 当前打开的项目Url

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(true, false);
        this.projectTBV.getColumns().get(0)
                .setCellValueFactory(new PropertyValueFactory<>("projectName"));
        this.projectTBV.getColumns().get(1)
                .setCellValueFactory(new PropertyValueFactory<>("dbUrl"));

        openProject.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openProjectSpace();
            }
        });

        removeProject.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                removeProjectSpace();
            }
        });
    }

    @Override
    public void onShow() throws Exception {
        super.onShow();
        /**
         * 加载项目列表
         */
        this.projectTBV.getItems().clear();
        try {
            List<TestProject> list = this.systemDao.selectAllWorkspace();
            if (CollectionUtils.isNotEmpty(list)) {
                this.projectTBV.getItems().addAll(list);
                String current = this.systemDao.getCurrentProjectUrl();
                if (StringUtils.isNotEmpty(current)) {
                    this.curProjUrl = current;
                    for (int i = 0, size = list.size(); i < size; i++) {
                        if (list.get(i).getDbUrl().equals(current)) {
                            this.projectTBV.getSelectionModel().clearAndSelect(i);
                        }
                    }
                }
            }
        } catch (Exception se) {
            se.printStackTrace();
        }
    }

    /**
     * 打开项目空间
     */
    protected void openProjectSpace() {
        TestProject selected = this.projectTBV.getSelectionModel().getSelectedItem();
        if (null == selected || selected.getDbUrl().equals(this.curProjUrl)) {
            return;
        }
        this.curProjUrl = selected.getDbUrl();
        // 切换项目的数据库URL
        this.systemDao.switchProjectUrl(curProjUrl);
        try {
            CustomParams param = new CustomParams();
            param.setName("active_db_url");
            param.setValue(curProjUrl);
            this.systemDao.updateSystemByName(param);
        } catch (Exception e) {

        }
        sendToNav(selected.getProjectName());
        closeStage();
    }

    /**
     * 清空项目空间
     */
    protected void removeProjectSpace() {
        TestProject selected = this.projectTBV.getSelectionModel().getSelectedItem();
        if (null == selected) {
            return;
        }
        if (selected.getDbUrl().equals(this.systemDao.getCurrentProjectUrl())) {
            BdkeJfxUtils.showWarningAlert("Can not remove project " + selected.getProjectName() + " currently in use.");
            return;
        }
        try {
            this.systemDao.removeWorkspaceByName(selected.getProjectName());
            ObservableList<TestProject> list = this.projectTBV.getItems();
            Iterator<TestProject> it = list.iterator();
            while (it.hasNext()) {
                TestProject tmp = it.next();
                if (tmp.getProjectName().equals(selected.getProjectName())) {
                    it.remove();
                    break;
                }
            }
            FileUtils.deleteFile(new File(ConnectionProvider.databaseDir + selected.getDbUrl() + "-wal"));
            FileUtils.deleteFile(new File(ConnectionProvider.databaseDir + selected.getDbUrl() + "-shm"));
            FileUtils.deleteFile(new File(ConnectionProvider.databaseDir + selected.getDbUrl()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXSender
    public String sendToNav(String name) {
        return name;
    }
}
