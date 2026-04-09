package com.shforegoer.commons.utils;

import com.shforegoer.commons.entity.FXPlusContext;
import com.shforegoer.commons.proxy.FXEntityProxy;
import javafx.beans.property.Property;

/**
 *
 * @version 1.0
 * @Description:
 * @since JavaFX2.0 JDK1.8
 */
public class BeanUtil {
    public static Property getPropertyByName(Object entity, String fieldName) {
        FXEntityProxy<?> fxEntityProxy = FXPlusContext.getProxyByBeanObject(entity);
        if (fxEntityProxy == null) {
            return null;
        }
        return fxEntityProxy.getFXFieldWrapperMap().get(fieldName).getProperty();
    }
}
