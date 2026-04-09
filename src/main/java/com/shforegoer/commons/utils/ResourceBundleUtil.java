package com.shforegoer.commons.utils;

import com.shforegoer.commons.entity.FXPlusLocale;
import com.shforegoer.commons.log.FXPlusLoggerFactory;
import com.shforegoer.commons.log.IFXPlusLogger;

import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 *
 * @version 1.2
 * @description 语言国际化工具类
 *
 * @since JavaFX2.0 JDK1.8
 */
public class ResourceBundleUtil {
    private static final IFXPlusLogger logger = FXPlusLoggerFactory.getLogger(ResourceBundleUtil.class);

    /**
     * @param baseName
     * @param fxPlusLocale
     * @return
     * @description 获取Java的ResourceBundle
     */
    public static ResourceBundle getResourceBundle(String baseName, FXPlusLocale fxPlusLocale) {
        if (Objects.nonNull(fxPlusLocale.getLocale())) {
            baseName = StringUtil.trimExtension(baseName);
            baseName = StringUtil.splashToDot(baseName);
            return ResourceBundle.getBundle(baseName, fxPlusLocale.getLocale());
        }
        return null;
    }

    /**
     * @param key
     * @return
     * @description 通过key获取String类型的value值，失败或不存在返回空字符串
     */
    public static String getStringValue(ResourceBundle resource, String key) {
        if ("".equals(key) || null == key) {
            return "";
        }
        try {
            return resource.getString(key);
        } catch (MissingResourceException | ClassCastException e) {
            logger.error(e.getMessage());
//            e.printStackTrace();
            return "";
        }
    }

    /**
     * @param key
     * @return
     * @description 通过key获取Integer类型的value值，失败或不存在返回-1
     */
    public static Integer getIntegerValue(ResourceBundle resource, String key) {
        if ("".equals(key) || null == key) {
            return -1;
        }
        try {
            return Integer.valueOf(resource.getString(key));
        } catch (MissingResourceException | NumberFormatException e) {
            logger.error(e.getMessage());
//            e.printStackTrace();
            return -1;
        }
    }
}
