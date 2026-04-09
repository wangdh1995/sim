package com.shforegoer.commons.stage;

import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXPlusContext;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.commons.exception.InvalidURLException;
import com.shforegoer.commons.log.FXPlusLoggerFactory;
import com.shforegoer.commons.log.IFXPlusLogger;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @version 1.1
 * @description 舞台管理器
 * @since JavaFX2.0 JDK1.8
 */
public class StageManager {
    private static IFXPlusLogger logger = FXPlusLoggerFactory.getLogger(StageManager.class);

    private static StageManager stageManager = null;
    private static Map<String, FXBaseController> initWindows = new ConcurrentHashMap<>();
    //private static Map<String, Class> windowClazz = new ConcurrentHashMap<>();
    /**
     *
     * @description 1.2新增属性
     */
    private static ArrayDeque<FXBaseController> windowsStack = new ArrayDeque<>();

    private StageManager() {

    }

    /**
     * 单例
     *
     * @return
     */
    public static synchronized StageManager getInstance() {
        if (stageManager == null) {
            stageManager = new StageManager();
        }
        return stageManager;
    }

    /**
     * 注册FXWindow注解的Controller
     *
     * @param clazz
     * @param fxBaseControllerProxy
     */
    public void registerWindow(/*Class<?> clazz, delete in 1.3.0 not need*/ FXBaseController fxBaseControllerProxy) {
        //fxBaseControllerProxy.getClass().getDeclaredAnnotations();
        initWindows.put(fxBaseControllerProxy.getControllerName(), fxBaseControllerProxy);
        //windowClazz.put(fxBaseControllerProxy.getControllerName(), clazz);
    }

    /**
     * 关闭窗口
     *
     * @param controllerName
     */
    public void closeStage(String controllerName) {
        if (initWindows.get(controllerName) != null) {
            initWindows.get(controllerName).closeStage();
        }
    }

    /**
     * @param redirectParams
     * @Description 跳转
     */
    public void redirectTo(Object redirectParams) {
        FXRedirectParam fxRedirectParam = null;
        if (redirectParams instanceof String) {
            if (((String) redirectParams).contains("?")) { //有参数，query return "SuccessController?name=ss&psw=111"
                try {
                    fxRedirectParam = getQueryParamsFromURL((String) redirectParams);
                } catch (InvalidURLException e) {
                    logger.error(e.getMessage());
                    e.printStackTrace();
                }
            } else { //无参数  return  "SuccessController"
                fxRedirectParam = new FXRedirectParam((String) redirectParams);
            }
        } else if (redirectParams instanceof FXRedirectParam) { // return FXRedirectParam
            fxRedirectParam = (FXRedirectParam) redirectParams;
        }
        redirectWithParams(fxRedirectParam);
    }

    /**
     * @param fxRedirectParam
     * @Description 携带参数跳转
     */
    private void redirectWithParams(FXRedirectParam fxRedirectParam) {
        if (fxRedirectParam != null) {
            String toControllerStr = fxRedirectParam.getToController();
            FXBaseController toController = initWindows.get(toControllerStr);
            if (toController != null) {
                List<FXBaseController> controllers = FXPlusContext.getControllers(toController.getControllerName());
//                if (controllers.size() > 0) {
//                    FXBaseController newController = controllers.get(controllers.size() - 1);
//                    toController = FXControllerFactory.getFXController(newController.getClass(), toControllerStr);
////                    registerWindow(, toController);
//                }
                logger.debug("redirecting to " + toController.getControllerName());
                toController.setParam(fxRedirectParam.getParams());
                toController.setQuery(fxRedirectParam.getQueryMap());
                toController.showStage();
            }
        }
    }

    /**
     * RedirectController?num=10&name=admin -> Map:{"num","10"},{"name","admin"}
     *
     * @param url
     * @return
     */
    private FXRedirectParam getQueryParamsFromURL(String url) throws InvalidURLException {
        String[] items = url.split("\\?");
        if (items.length != 2) {
            throw new InvalidURLException();
        }
        String leftBase = items[0];
        String paramsStr = items[1];
        String[] paramsKV = paramsStr.split("&");

        FXRedirectParam fxRedirectParam = new FXRedirectParam(leftBase);
        for (String s : paramsKV) {
            String[] params = s.split("=");
            if (params.length != 2) {
                throw new InvalidURLException();
            } else {
                fxRedirectParam.addQuery(params[0], params[1]);
            }
        }
        return fxRedirectParam;
    }
}
