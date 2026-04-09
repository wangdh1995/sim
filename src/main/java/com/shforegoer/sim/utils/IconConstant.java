package com.shforegoer.sim.utils;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class IconConstant {

    public final static String IMG_REFRESH = "icons/refresh.png";
    public final static String IMG_RUN = "icons/execute.png";
    public final static String IMG_NEW = "icons/new.png";
    public final static String IMG_MENU = "icons/drawer.png";
    public final static String IMG_EDIT = "icons/edit.png";
    public final static String IMG_FAIL = "icons/fail.png";
    public final static String IMG_GROUP = "icons/group.png";
    public final static String IMG_PASS = "icons/pass.png";
    public final static String IMG_RESET = "icons/reset.png";
    public final static String IMG_RESOURCE = "icons/resource.png";
    public final static String IMG_SEARCH = "icons/search.png";
    public final static String IMG_SETTING = "icons/setting.png";
    public final static String IMG_START = "icons/start.png";
    public final static String IMG_STOP = "icons/stop.png";
    public final static String IMG_VIEW = "icons/view.png";
    public final static String IMG_DETAILS = "icons/details.png";
    public final static String IMG_EXPORT = "icons/export.png";
    public final static String IMG_IMPORT = "icons/import.png";
    public final static String IMG_FILE = "icons/file.png";
    public final static String IMG_PROMPT = "icons/prompt.png";
    public final static String IMG_ABOUT = "icons/about.png";
    public final static String IMG_CLEAR = "icons/clear.png";
    public final static String IMG_BACK = "icons/back.png";
    public final static String IMG_SCRIPT = "icons/script.png";

    public static ImageView getIconImageView(String iconUrl) {
        return getIconImageView(new Image(iconUrl), 20, 20);
    }

    public static ImageView getIconImageView(Image img, double width, double height) {
        ImageView view = new ImageView(img);
        view.setFitHeight(height);
        view.setFitWidth(width);
        return view;
    }
}
