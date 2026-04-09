package com.shforegoer.commons.entity;

import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXWindow;
import com.shforegoer.commons.config.FXMLLoaderPlus;
import com.shforegoer.commons.config.FXPlusApplication;
import com.shforegoer.commons.exception.ProtocolNotSupport;
import com.shforegoer.commons.function.DragWindowHandlerImpl;
import com.shforegoer.commons.function.FXWindowParser;
import com.shforegoer.commons.log.FXPlusLoggerFactory;
import com.shforegoer.commons.log.IFXPlusLogger;
import com.shforegoer.commons.utils.FileUtil;
import com.shforegoer.commons.utils.IFxPlusConstants;
import com.shforegoer.commons.utils.ResourceBundleUtil;
import com.shforegoer.commons.utils.StringUtil;
import javafx.event.EventHandler;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;


/*
 * In JavaFX-Plus Framework Controller
 * We use MVC model
 * V means view which stand for fxml
 * C means controller which stand for FXBaseController instance
 * M means model  which is base com.shforegoer.commons.entity in your program
 * Every BaseController has a name which is used for identifying different  <strong>instance</strong>
 */

/**
 *
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class FXBaseController extends Pane {
    private static final IFXPlusLogger logger = FXPlusLoggerFactory.getLogger(FXBaseController.class);

    private FXMLLoaderPlus fxmlLoader;
    protected String name = "";
    private Stage stage;
    private boolean isController = false;
    private boolean isWindow = false;
    private boolean isMainStage = false;

    /**
     * <p>description 用于携带信息数据</p>
     *
     * @since 1.2
     */
    private Map<String, Object> query = new HashMap<>();
    private Map<String, Object> param = new HashMap<>();

    public FXBaseController(String name) {
        this.name = name;
    }

    public FXBaseController() {
        FXController fxController = getClass().getAnnotation(FXController.class);
        FXWindow fxWindow = getClass().getAnnotation(FXWindow.class);
        this.isController = (fxController != null);
        this.isWindow = (fxWindow != null);
        this.name = this.getId();

        if (this.isController && FXPlusApplication.IS_SCENE_BUILDER) {
            loadFXBaseController();
        }
        if (this.isWindow) {
            logger.info("creating window.....");
            FXWindowParser.parse(this, fxWindow);
            // 此处设置生命周期中的onShow,onHide,onClose
            initLifeCycle();
        }
    }

    /**
     * load fxml file to show panel in scene builder
     */
    public void loadFXBaseController() {
        FXController fxController = getClass().getAnnotation(FXController.class);
        if (Objects.nonNull(fxController)) {
            logger.info("loading the FXML file of " + getControllerName());

            URL location = getClass().getClassLoader().getResource(fxController.path());
            String fxmlBaseName = StringUtil.getFilePathInResources(fxController.path());
            ResourceBundle resources = ResourceBundleUtil.getResourceBundle(fxmlBaseName, fxController.locale());
            this.fxmlLoader = new FXMLLoaderPlus(location, resources);
            fxmlLoader.setRoot(this);
            fxmlLoader.setController(this);
            fxmlLoader.setBaseController(this);
            try {
                // 加载前钩子
                this.onLoad();
                fxmlLoader.load();
            } catch (Exception e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
        }
    }


    /**
     * @description 相当于onReady, 页面渲染完后的操作
     * @version 1.2
     */
    public void initialize() throws Exception {
    }

    /**
     * @description 初始化onShow, onHide, onClose的生命周期
     * @version 1.2
     */
    public final void initLifeCycle() {
        logger.info("init the life cycle of " + this.getControllerName());
        this.stage.setOnShowing(event -> {
            try {
                onShow();
            } catch (Exception e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
        });
        this.stage.setOnCloseRequest(event -> {
            try {
                onClose();
            } catch (Exception e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
        });
        // 监听最小化窗口
        this.stage.iconifiedProperty().addListener((observable, oldValue, newValue) -> {
            try {
                if (newValue) { //最小化
                    onHide();
                } else {
                    onShow(); //取消最小化
                }
            } catch (Exception e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * @description 在加载页面之前的操作
     * @version 1.2
     */
    public void onLoad() throws Exception {
    }

    /**
     * @description 在显示页面之前的操作
     * @version 1.2
     */
    public void onShow() throws Exception {
    }

    /**
     * @description 在关闭窗口之前的操作
     * @version 1.2
     */
    public void onClose() throws Exception {
    }

    /**
     * @description 在隐藏窗口之前的操作
     * @version 1.2
     */
    public void onHide() throws Exception {
    }

    /**
     * 唤起舞台
     */
    public void showStage() {
        if (this.isWindow) {
            this.stage.show();
        }
    }

    /**
     * 显示并等待
     */
    public void showAndWait() {
        if (this.isWindow) {
            this.stage.showAndWait();
        }
    }

    /**
     * 关闭舞台
     */
    public void closeStage() {
        if (this.isWindow) {
            this.stage.close();
        }
    }

    /**
     * @description 最小化
     * @version 1.2
     */
    public void hideStage() {
        if (this.isWindow) {
            this.stage.setIconified(true);
        }
    }

    /**
     * <p>description:  开放设置窗口标题 </p>
     *
     * @param title 标题
     * @return true--修改标题成功 false--修改失败
     * @version 1.3
     */
    public final void setWindowTitle(String title) {
        if (this.isWindow) {
            this.stage.setTitle(title);
            logger.info("setting title[" + title + "] of window");
        } else {
            logger.warn("the controller is not window");
        }
    }

    /**
     * <p>description: 开放设置窗口图标</p>
     *
     * @param icon String 图标URL地址，需要放在resources文件下或项目根目录下
     */
    public final void setIcon(String icon) {
        if (this.isWindow) {
            if (!"".equals(icon)) {
                try {
                    URL iconUrl = new FileUtil().getFilePathFromResources(icon);
                    if (iconUrl != null) {
                        if (new File(StringUtil.getRootPath(iconUrl)).exists()) {
                            this.stage.getIcons().clear();
                            this.stage.getIcons().add(new Image(icon));
                        } else {
                            logger.warn("the icon file has not existed");
                        }
                    } else {
                        logger.warn("the icon file has not existed");
                    }
                } catch (ProtocolNotSupport | UnsupportedEncodingException exception) {
                    logger.error(exception.getMessage(), exception);
                }
            }
        }
    }

    /**
     * <p>Description 开放是否允许窗口可拖拽和缩放的接口</p>
     *
     * @param draggable 可拖拽
     * @param resizable 可缩放
     */
    public final void setDragAndResize(boolean draggable, boolean resizable) {
        this.stage.setResizable(resizable);
        EventHandler<MouseEvent> dragWindowHandler = new DragWindowHandlerImpl(stage, this, draggable, resizable);
        this.setOnMousePressed(dragWindowHandler);
        this.setOnMouseDragged(dragWindowHandler);
        this.setOnMouseMoved(dragWindowHandler);
    }

    /**
     * 获取Controller名字
     *
     * @return Controller名字
     * @since 1.3.0 方法名原为getName，现改为getControllerName
     */
    public String getControllerName() {
        if (StringUtil.isBlank(name)) { // 原本无“name == null”判断条件，会出错
            return StringUtil.getBaseClassName(getClass().getSimpleName());
        } else {
            return StringUtil.getBaseClassName(getClass().getSimpleName()) + IFxPlusConstants.CONTROLLER_NAME_SEPARATOR + name;
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isController() {
        return isController;
    }


    public boolean isWindow() {
        return this.isWindow;
    }


    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public boolean isMainStage() {
        return isMainStage;
    }

    public void setMainStage(boolean mainStage) {
        isMainStage = mainStage;
    }

    public Map<String, Object> getQuery() {
        return query;
    }

    public Map<String, Object> getParam() {
        return param;
    }

    public void setQuery(Map<String, Object> query) {
        this.query = query;
    }

    public void setParam(Map<String, Object> param) {
        this.param = param;
    }

    public FXMLLoaderPlus getFxmlLoader() {
        return fxmlLoader;
    }

    public void setFxmlLoader(FXMLLoaderPlus fxmlLoader) {
        this.fxmlLoader = fxmlLoader;
    }
}
