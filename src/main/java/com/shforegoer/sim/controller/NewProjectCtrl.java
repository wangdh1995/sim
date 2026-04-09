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
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.file.Files;

@FXController(path = "fxml/NewProject.fxml")
@FXWindow(title = "New Project", icon = "AppIcon.png")
public class NewProjectCtrl extends FXBaseController {

    @FXML
    private TextField projectName;

    private SystemDaoImpl systemDao = new SystemDaoImpl();

    @Override
    public void initialize() throws Exception {
        super.initialize();
        this.setDragAndResize(false, false);
    }

    @Override
    public void onShow() throws Exception {
        super.onShow();
        this.projectName.clear();
    }

    /**
     * 创建新项目
     */
    public void clickBtn() {
        String name = projectName.getText();
        if (StringUtils.isNotEmpty(name)) {
            System.out.println("Project Name: " + name);
            try {
                TestProject tp = this.systemDao.selectWorkspaceByName(name);
                if (null != tp) {
                    BdkeJfxUtils.showWarningAlert(name + " already exists, please input another name.");
                    return;
                }
                String dbUrl = name + "&" + CommonToolUtil.getTimestamp() + ".db";
                TestProject pj = new TestProject(name, dbUrl);
                // 复制新项目的sqlite数据库文件
                Files.copy(new File(ConnectionProvider.databaseDir + "default.db").toPath(),
                        new File(ConnectionProvider.databaseDir + dbUrl).toPath());
                this.systemDao.insertWorkspaces(pj);

                // 更新当前项目的名称
                CustomParams param = new CustomParams("active_db_url", dbUrl, 1, null);
                this.systemDao.updateSystemByName(param);

                sendToNav(name, dbUrl);
            } catch (Exception e) {
                CommonToolUtil.println(e.getMessage());
            }
        }
        closeStage();
    }

    @FXSender
    public String sendToNav(String name, String dbUrl) {
        this.systemDao.switchProjectUrl(dbUrl);
        return name;
    }
}
