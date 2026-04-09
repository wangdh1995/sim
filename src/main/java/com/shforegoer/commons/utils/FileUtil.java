package com.shforegoer.commons.utils;

import com.shforegoer.commons.exception.ProtocolNotSupport;
import com.shforegoer.commons.log.FXPlusLoggerFactory;
import com.shforegoer.commons.log.IFXPlusLogger;
import org.apache.commons.io.IOUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URL;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class FileUtil {
    private static IFXPlusLogger logger = FXPlusLoggerFactory.getLogger(FileUtil.class);

    /**
     * @param filePath
     * @return 返回URL
     * @throws ProtocolNotSupport
     * @decription 从resources文件夹中读取File
     * 输出如：    file:/Users/admin/workspace/Idea/JavaFX-Plus/target/classes/image/icon.png
     * @version 1.0
     */
    public URL getFilePathFromResources(String filePath) throws ProtocolNotSupport {
        return FileUtil.class.getClassLoader().getResource(filePath);
    }


    /**
     * @param filePath
     * @return
     * @description 读取resources文件夹下的file，相对于resources的文件路径，如 resources/config.conf 则只需 config.conf
     * @since 1.2.0 update: 使用getResourcesAsStream读取，屏蔽jar包读取障碍
     */
    public static String readFileFromResources(String filePath) throws UnsupportedEncodingException {
        InputStream is = FileUtil.class.getClassLoader().getResourceAsStream(filePath);
        if (is == null) {
            return "";
        }
        StringBuffer content = new StringBuffer();
        try (
                InputStreamReader inputStreamReader = new InputStreamReader(is);
                BufferedReader br = new BufferedReader(inputStreamReader)
        ) {
            String temp;
            while ((temp = br.readLine()) != null) {
                // 一次读入一行数据
                content.append(temp).append("\r\n");
            }
            return content.toString();
        } catch (IOException e) {
            logger.error("reading file error", e);
        } finally {
            IOUtils.closeQuietly(is);
        }
        return "";
    }

    /**
     * @param filePath 绝对路径或相对路径
     * @return 返回文件内容
     * @description 读取文件
     */
    public static String readFile(String filePath) {
        StringBuffer content = new StringBuffer();
        try (FileReader reader = new FileReader(filePath);
             BufferedReader br = new BufferedReader(reader) // 建立一个对象，它把文件内容转成计算机能读懂的语言
        ) {
            String temp;
            while ((temp = br.readLine()) != null) {
                // 一次读入一行数据
                content.append(temp).append("\r\n");
            }
        } catch (IOException e) {
            logger.error("reading file error", e);
        }
        return content.toString();
    }

    /**
     * @param filePath 写出文件的地址
     * @param content  文件内容
     * @description 写文件
     */
    public static void writeFile(String filePath, String content) {
        try {
            File writeName = new File(filePath); // 相对路径，如果没有则要建立一个新的output.txt文件
            writeName.createNewFile(); // 创建新文件,有同名的文件的话直接覆盖
            try (FileWriter writer = new FileWriter(writeName);
                 BufferedWriter out = new BufferedWriter(writer)
            ) {
                out.write(content);
                out.flush(); // 把缓存区内容压入文件
            }
        } catch (IOException e) {
            logger.error(e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取当前工作目录
     *
     * @return
     */
    public static String getCurrentPath() {
        return System.getProperty("user.dir");
    }
}
