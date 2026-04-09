package com.shforegoer.commons.entity;

import com.shforegoer.commons.proxy.FXEntityProxy;
import javafx.beans.property.Property;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Context is use for storing Controller
 * In addition,you can store an instance into Session to use it everywhere
 *
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class FXPlusContext {

    private FXPlusContext() {
    }

    private static Map<String, List<FXBaseController>> controllerContext = new ConcurrentHashMap<>(); //FXController控制器注册表

    private static Map<Object, FXEntityProxy<?>> beanMap = new ConcurrentHashMap<>(); // Object注册为FXEntityObject


    public static void registerController(FXBaseController fxBaseController) {
        List<FXBaseController> controllers = controllerContext.get(fxBaseController.getControllerName());
        if (controllers == null) {
            controllers = new LinkedList<>();
        }
        controllers.add(fxBaseController);
        // @since 1.2.1 fix: 没有将controller真正注册到context的异常
        controllerContext.put(fxBaseController.getControllerName(), controllers);
    }


    public static FXEntityProxy getProxyByBeanObject(Object object) {
        return beanMap.get(object);
    }

    public static void setProxyByBeanObject(Object object, FXEntityProxy fxEntityProxy) {
        beanMap.put(object, fxEntityProxy);
    }

    public static List<FXBaseController> getControllers(String key) {
        return controllerContext.get(key);
    }

    public static Property getEntityPropertyByName(Object object, String fieldName) {
        return getProxyByBeanObject(object).getPropertyByFieldName(fieldName);
    }
}
