package com.shforegoer.commons.annotation;

import javafx.stage.StageStyle;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
public @interface FXWindow {
    double preWidth() default 0.0;

    double preHeight() default 0.0;

    double minWidth() default 0.0;

    double minHeight() default 0.0;

    boolean resizable() default false;

    boolean draggable() default false;

    boolean mainStage() default false;

    StageStyle style() default StageStyle.DECORATED;

    String title();

    /**
     * @description 图标URL
     * @version 1.2
     */
    String icon() default "";

}
