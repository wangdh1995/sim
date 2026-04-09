package com.shforegoer.sim.utils;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.enums.SwitchModelEnum;
import javafx.beans.property.StringProperty;
import javafx.scene.control.TextArea;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommonToolUtil {

    private static TextArea logConsole;

    public static void setLogConsole(TextArea console) {
        CommonToolUtil.logConsole = console;
    }

    public static String getDatetime() {
        LocalDateTime dateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss SSS");
        return dateTime.format(formatter);
    }

    public static String getDatetimeByFormat(String format) {
        LocalDateTime dateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return dateTime.format(formatter);
    }

    public static String getTimestamp() {
        LocalDateTime dateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return dateTime.format(formatter);
    }

    public static String attachDatetimePrefix(String msg) {
        return "[" + getDatetime() + "] " + msg;
    }

    public static void println(String msg) {
        if (null != logConsole) {
            logConsole.appendText(attachDatetimePrefix(msg) + "\n");
        } else {
            System.out.println(attachDatetimePrefix(msg));
        }
    }

    /**
     * 生成随机 UUID
     * @return
     */
    public static String generateUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    /**
     * 生成随机 MAC 地址
     * @return
     */
    public static String generateMAC() {
        // 使用Random生成六个随机字节
        byte[] macBytes = new byte[6];
        Random random = new Random();
        random.nextBytes(macBytes);

        // 设置组织唯一标识符（organizationally unique identifier, OUI）为非商业化使用
        macBytes[0] = (byte) 0x02;

        // 转换字节到十六进制字符串
        StringBuilder sb = new StringBuilder(18);
        for (byte b : macBytes) {
            if (sb.length() > 0) {
                sb.append(":");
            }
            sb.append(String.format("%02x", b));
        }

        return sb.toString().toUpperCase();
    }

    public static boolean isValidIP(String ip) {
        String regex = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
        return Pattern.matches(regex, ip);
    }

    public static String calculateSubnetMask(String ip) {
        if (StringUtils.isEmpty(ip)) {
            return "";
        }
        String[] ipParts = ip.split("\\.");
        Integer ipInt = Integer.parseInt(ipParts[0]);
        if (ipInt <= 127) {
            return "255.0.0.0";
        } else if (ipInt <= 191) {
            return "255.255.0.0";
        } else if (ipInt <= 223) {
            return "255.255.255.0";
        }
        return "";
    }

    /**
     * 正则表达式校验字符串为数字、字母、下划线，[A-Za-z0-9_]
     * @param str
     * @return
     */
    public static boolean isText(String str) {
        Pattern pattern = Pattern.compile("\\w+");
        Matcher matcher = pattern.matcher(str);
        return matcher.matches();
    }

    /**
     * 正则表达式校验字符串为数字，[0-9]+
     * @param str
     * @return
     */
    public static boolean isDigit(String str) {
        Pattern pattern = Pattern.compile("^\\d+$");
        Matcher matcher = pattern.matcher(str);
        return matcher.matches();
    }

    /**
     * 计算延迟
     * @param time1
     * @param time2
     * @return
     */
    public static Double calculateDelay(Double time1, Double time2) {
        if (null == time1 || null == time2) {
            return null;
        }
        Double res = (time2 - time1) * 1000000;
        BigDecimal bd = BigDecimal.valueOf(res);
        bd = bd.setScale(3, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * @param number
     * @return is number odd
     */
    public static boolean isOdd(int number) {
        return (number & 1) == 1;
    }

    /**
     * 格式化数值，保留小数点后9位
     * @param bound
     * @return
     */
    public static String formatBound(double bound) {
        if (bound - 0.0 < 0.000000001) {
            return "0";
        }
        DecimalFormat df = new DecimalFormat("0.000000000");
        return df.format(bound);
    }

    /**
     * 格式化数值，保留小数点后2位
     * @param bound
     * @return
     */
    public static String formatBound2(double bound) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(bound);
    }

    /**
     * 格式化数值，保留小数点后指定位数
     * @param bound
     * @param digit
     * @return
     */
    public static String formatBound(Double bound, int digit) {
        if (bound - 0.0 < 0.000000001) {
            return "0";
        }
        StringBuilder format = new StringBuilder("0.");
        for (int i = 0; i < digit; i++) {
            format.append("0");
        }
        if (null == bound) {
            return format.toString();
        }
        DecimalFormat df = new DecimalFormat(format.toString());
        return df.format(bound);
    }

    /**
     * 转换状态字符串为数值，Enable/ON=1
     * @param status
     * @return
     */
    public static Integer transformBinary(String status) {
        if ("Enable".equalsIgnoreCase(status) || "ON".equalsIgnoreCase(status)) {
            return 1;
        }
        return 0;
    }

    /**
     * 转换状态数值为字符串，1=ON,0=OFF
     * @param status
     * @return
     */
    public static String transformString(String status) {
        if ("1".equals(status)) {
            return "ON";
        }
        return "OFF";
    }

    /**
     * 二进制字符串转 Int 值，如：0110 -> 6
     * @param binStr
     * @return
     */
    public static Integer binStr2Int(String binStr) {
        int result = 0, a = 0;
        char[] bitArr = binStr.toCharArray();
        for (int i = bitArr.length-1; i>=0; i--) {
            a = 1 << (bitArr.length - 1 - i);
            result += (bitArr[i]-'0') * a;
        }
        return result;
    }

    /**
     * Int 值转 4 位二进制字符串，如：6 -> 0110
     * @param pfc
     * @return
     */
    public static String int2BinStr(Integer pfc) {
        String str = Integer.toBinaryString(pfc);
        if (str.length() < 4) {
            for (int i=0, size=4-str.length(); i<size; i++) {
                str = "0" + str;
            }
        }
        return str;
    }

    /**
     * 对象深度拷贝
     * @param src
     * @param <T>
     * @return
     * @throws NotSerializableException
     */
    public static <T> T deepCopy(T src) throws NotSerializableException {
        T obj = null;
        try {
            // Write the object out to a byte array
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos);
            out.writeObject(src);
            out.flush();
            out.close();

            // Make an input stream from the byte array and read
            // a copy of the object back in.
            ObjectInputStream in = new ObjectInputStream(
                    new ByteArrayInputStream(bos.toByteArray()));
            obj = (T) in.readObject();
        } catch (NotSerializableException e) {
            throw e;
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException cnfe) {
            cnfe.printStackTrace();
        }
        return obj;

    }

    /**
     * 集合深度拷贝
     * @param src
     * @param <T>
     * @return
     * @throws IOException
     * @throws ClassNotFoundException
     */
    public static <T> List<T> deepCopy(List<T> src) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(byteOut);
        out.writeObject(src);

        ByteArrayInputStream byteIn = new ByteArrayInputStream(byteOut.toByteArray());
        ObjectInputStream in = new ObjectInputStream(byteIn);
        @SuppressWarnings("unchecked")
        List<T> dest = (List<T>) in.readObject();
        return dest;
    }

    /**
     * 返回对象的指定属性和属性值映射表
     * @param clazz     对象class类
     * @param obj       对象
     * @param fieldList 属性列表
     * @return
     */
    public static Map<String, String> getDeclaredFields(Class<?> clazz, Object obj, List<String> fieldList) {
        Map<String, String> attrMap = new LinkedHashMap<>();
        if (null == obj) {
            return attrMap;
        }
        try {
            for (String f : fieldList) {
                Field tmp = clazz.getDeclaredField(f);
                tmp.setAccessible(true);
                attrMap.put(f, ((StringProperty) tmp.get(obj)).getValue());
            }
        } catch (Exception e) {
        }
        return attrMap;
    }

    public static String hdTypeToModel(String hwType) {
        if (Constants.HWTYPE_GPM.equalsIgnoreCase(hwType) || Constants.HWTYPE_LRU.equalsIgnoreCase(hwType)) {
            return "minecraft_rebuild_2";
        } else if (SwitchModelEnum.SK.getType().equalsIgnoreCase(hwType)) {
            return "minecraft_ethernet48_switch_with_layer3_adv";
        } else if (SwitchModelEnum.DT.getType().equalsIgnoreCase(hwType)) {
            return "dongtu_ethernet48_switch_with_layer3_adv";
        }
        return "";
    }

    public static String speedToModel(Integer speed) {
        if (speed == 100) {
            return "100BaseT";
        } else if (speed == 1000) {
            return "1000BaseX";
        } else if (speed == 10000) {
            return "10Gbps_ethernet";
        } else if (speed == 25000) {
            return "25Gbps_ethernet_adv";
        } else if (speed == 40000) {
            return "40Gbps_ethernet_adv";
        } else if (speed == 100000) {
            return "100Gbps_ethernet_adv";
        } else {
            return "1000BaseX";
        }
    }

    public static String listToString(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String tmp : list) {
            sb.append(",").append(tmp);
        }
        return sb.substring(1);
    }
}
