package com.shforegoer.sim.model.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 终端端口绑定模式枚举类
 */
public enum PortBondEnum {
    M0("0", "Active-backup"),

    M1("1", "Balance");

    private String code;  //类型
    private String name;  //名称

    protected static final HashMap<String, PortBondEnum> PORT_BOND_MAP = new HashMap<>();

    static {
        for (PortBondEnum item : PortBondEnum.values()) {
            PORT_BOND_MAP.put(item.getCode(), item);
        }
    }

    PortBondEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static PortBondEnum findByCode(String code) {
        PortBondEnum typeEnum = PORT_BOND_MAP.get(code);
        if (null != typeEnum) {
            return typeEnum;
        }
        return null;
    }

    public static List<String> getAllModels() {
        List<String> list = new ArrayList<>();
        for (PortBondEnum item : PortBondEnum.values()) {
            list.add(item.getCode());
        }
        return list;
    }

    public static String getNameByCode(String code) {
        PortBondEnum tmp = findByCode(code);
        return null == tmp ? "" : tmp.getName();
    }

    public static String getCodeByName(String name) {
        for (PortBondEnum item : PortBondEnum.values()) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item.getCode();
            }
        }
        return "";
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
