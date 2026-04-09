package com.shforegoer.commons.factory;

import com.shforegoer.commons.log.FXPlusLoggerFactory;
import com.shforegoer.commons.log.IFXPlusLogger;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class FXBuilder implements BeanBuilder {
    private IFXPlusLogger logger = FXPlusLoggerFactory.getLogger(FXBuilder.class);

    @Override
    public Object getBean(Class<?> type) {
        Object object = null;
        try {
            object = type.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            logger.error(e.getMessage());
            e.printStackTrace();
        }
        return object;
    }
}
