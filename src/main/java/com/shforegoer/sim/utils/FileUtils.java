package com.shforegoer.sim.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * description: 文件操作相关工具类
 */
public class FileUtils {
    private static final Logger Log = LoggerFactory.getLogger(FileUtils.class);

    /**
     * 读取txt文件
     *
     * @param file
     * @return
     */
    public static String readTxt(File file) {
        if (!file.exists()) {
            Log.debug("file not exist, read fail");
            return null;
        }
        try (FileInputStream fileInputStream = new FileInputStream(file);
             InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, "UTF-8");
             BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
            String line = null;
            StringBuilder stringBuilder = new StringBuilder();
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line);
                stringBuilder.append(System.lineSeparator());
            }
            return stringBuilder.toString().trim();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 写入 txt 内容到文件
     *
     * @param filePath
     * @return
     */
    public static void writeTxt(String content, String filePath) {
        try (
            //打开文件
            FileOutputStream fos = new FileOutputStream(filePath);
            //设置编码集
            OutputStreamWriter osw = new OutputStreamWriter(fos, "UTF-8");
            PrintWriter printWriter = new PrintWriter(osw);
        ) {
            // 将修改后的文件内容写入文件中
            printWriter.write(content.toCharArray());
            printWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getParentAbsolutePath(File file) {
        if (null == file) {
            return "";
        }
        String fullPath = file.getAbsolutePath();
        fullPath = fullPath.replaceAll("\\\\", "/");
        return fullPath.substring(0, fullPath.lastIndexOf("/") + 1);
    }

    public static File getStaticFile(String staticFileSaveFolder, String fileName) {
        String tempFilePath = staticFileSaveFolder + fileName;
        File tempFile = new File(tempFilePath);
        if (!tempFile.getParentFile().exists()) {
            tempFile.getParentFile().mkdirs();
        }
        return tempFile;
    }

    public static void downloadFile(byte[] content, String downloadPath) {
        File destFile = new File(downloadPath);
        try (OutputStream outputStream = new FileOutputStream(destFile)) {
            outputStream.write(content);
            outputStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void copyFile(String srcFilePath, String destFilePath) {
        File srcFile = new File(srcFilePath);
        File destFile = new File(destFilePath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }
        // 缓存区，一次性读取1024字节
        byte[] buffer = new byte[1024];
        try (InputStream inputStream = new FileInputStream(srcFile);
             OutputStream outputStream = new FileOutputStream(destFile);) {
            while (true) {
                // 实际读取的长度是 actuallyReaded,有可能小于1024
                int actualRead = inputStream.read(buffer);
                // -1表示没有可读的内容了
                if (-1 == actualRead)
                    break;
                outputStream.write(buffer, 0, actualRead);
                outputStream.flush();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除单个文件
     * @param file
     */
    public static boolean deleteFile(File file) throws IOException {
        Path path = Paths.get(file.getAbsolutePath());
        return Files.deleteIfExists(path);
    }

    /**
     * 删除单个文件
     * @param filePath
     */
    public static void deleteFile(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                Files.delete(file.toPath());
            }
        } catch (IOException ioe) {
        }
    }

    /**
     * 删除文件集合
     * @param files
     */
    public static void deleteFiles(File[] files) throws IOException {
        for (File file : files) {
            Path path = Paths.get(file.getAbsolutePath());
            Files.deleteIfExists(path);
        }
    }

    /**
     * 移动文件集合至指定目录
     *
     * @param files
     * @param destDir
     * @throws IOException
     */
    public static void moveFiles(File[] files, String destDir) throws IOException {
        if (null == files || 0 == files.length) {
            return;
        }
        File dir = new File(destDir);
        if (!dir.exists()) {
            dir.mkdir();
        }
        for (File file : files) {
            Path srcPath = Paths.get(file.getAbsolutePath());
            Path destPath = Paths.get(destDir, srcPath.getFileName().toString());
            Files.move(srcPath, destPath);
        }
    }

    public static void main(String[] args) {
//        String srcFilePath = staticFileSaveFolder + "default.docx";
//        String dstFilePath = staticFileSaveFolder + "export.docx";
//        copyFile(srcFilePath, dstFilePath);

    }

}