package com.shforegoer.sim.model.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 交换机模型枚举类
 */
public enum SwitchModelEnum {
    SK("SK", "盛科"),

    DT("DT", "东土");

    private String type;  //类型
    private String name;  //中文名称

    protected static final HashMap<String, SwitchModelEnum> SW_MODEL_MAP = new HashMap<>();

    static {
        for (SwitchModelEnum item : SwitchModelEnum.values()) {
            SW_MODEL_MAP.put(item.getType(), item);
        }
    }

    SwitchModelEnum(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public static SwitchModelEnum findByType(String type) {
        SwitchModelEnum typeEnum = SW_MODEL_MAP.get(type);
        if (null != typeEnum) {
            return typeEnum;
        }
        return null;
    }

    public static List<String> getAllModels() {
        List<String> list = new ArrayList<>();
        for (SwitchModelEnum item : SwitchModelEnum.values()) {
            list.add(item.getType());
        }
        return list;
    }

    public static String getNameByType(String type) {
        SwitchModelEnum tmp = findByType(type);
        return null == tmp ? "" : tmp.getName();
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}
