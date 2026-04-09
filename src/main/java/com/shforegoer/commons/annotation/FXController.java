package com.shforegoer.commons.annotation;

import com.shforegoer.commons.entity.FXPlusLocale;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This is use for marking A controller as FX-Plus Controller
 *
 *
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
public @interface FXController {
    String path();

    double preWidth() default 0.0;

    double preHeight() default 0.0;

    /**
     * @return
     * @description 程序语言，默认不设置
     * @version 1.2
     */
    FXPlusLocale locale() default FXPlusLocale.NONE;
}
