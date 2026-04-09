package com.shforegoer.commons.utils;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class ClassUtil {
    private ClassLoader classLoader;


    /**
     * Suffix for array class names: {@code "[]"}.
     */
    public static final String ARRAY_SUFFIX = "[]";

    /**
     * Prefix for internal array class names: {@code "["}.
     */
    private static final String INTERNAL_ARRAY_PREFIX = "[";

    /**
     * Prefix for internal non-primitive array class names: {@code "[L"}.
     */
    private static final String NON_PRIMITIVE_ARRAY_PREFIX = "[L";

    /**
     * A reusable empty class array constant.
     */
    private static final Class<?>[] EMPTY_CLASS_ARRAY = {};

    /**
     * The package separator character: {@code '.'}.
     */
    private static final char PACKAGE_SEPARATOR = '.';

    /**
     * The path separator character: {@code '/'}.
     */
    private static final char PATH_SEPARATOR = '/';

    /**
     * The nested class separator character: {@code '$'}.
     */
    private static final char NESTED_CLASS_SEPARATOR = '$';

    /**
     * The CGLIB class separator: {@code "$$"}.
     */
    public static final String CGLIB_CLASS_SEPARATOR = "$$";

    /**
     * The ".class" file suffix.
     */
    public static final String CLASS_FILE_SUFFIX = ".class";

    public ClassUtil() {
        classLoader = getClass().getClassLoader();
    }

    /**
     * 获取所有FxController的类名
     *
     * @param base     基础目录路径
     * @param nameList 类名列表
     * @return 所有FXController的类名列表
     */
    private List<String> getAllFXControllerClassName(String base, List<String> nameList) throws UnsupportedEncodingException {
        String splashPath = StringUtil.dotToSplash(base);
        URL url = classLoader.getResource(splashPath);
        String filePath = StringUtil.getRootPath(url);
        List<String> names;
        if (filePath.endsWith("jar")) {
            nameList = readFromJarDirectory(filePath, base);
        } else {
            names = readFromDirectory(filePath);
            for (String name : names) {
                if (isClassFile(name)) {
                    nameList.add(toFullyQualifiedName(name, base));
                } else if (isDirectory(name)) {
                    nameList = getAllFXControllerClassName(base + "." + name, nameList);
                }
            }
        }
        return nameList;
    }

    public List<String> scanAllClassName(String base) throws UnsupportedEncodingException {
        return getAllFXControllerClassName(base, new LinkedList<>());
    }

    private static String toFullyQualifiedName(String shortName, String basePackage) {
        StringBuilder sb = new StringBuilder(basePackage);
        sb.append('.');
        sb.append(StringUtil.trimExtension(shortName));
        return sb.toString();
    }

    private static boolean isClassFile(String name) {
        return name.endsWith(".class");
    }

    private static boolean isDirectory(String name) {
        return !name.contains(".");
    }

    private static List<String> readFromDirectory(String path) {
        if (path == null) {
            return null;
        }
        return readFromFileDirectory(path);
    }

    private static List<String> readFromJarDirectory(String path, String packageName) {
        JarFile jarFile = null;
        try {
            jarFile = new JarFile(path);
        } catch (IOException e) {
            e.printStackTrace();
        }
        Enumeration<JarEntry> entrys = jarFile.entries();
        List<String> classNames = new ArrayList<>();
        while (entrys.hasMoreElements()) {
            JarEntry jarEntry = entrys.nextElement();
            if (!jarEntry.getName().endsWith(".class")) continue;
            if ("".equals(packageName)) {
                classNames.add(jarEntry.getName());
            } else {
                int packageNameIndex = jarEntry.getName().lastIndexOf("/");
                if (packageNameIndex == -1) continue;
                String baseName = jarEntry.getName().substring(0, packageNameIndex);
                packageName = packageName.replaceAll("\\.", "/");
                if (baseName.startsWith(packageName)) {
                    classNames.add(StringUtil.trimExtension(jarEntry.getName()).replaceAll("/", "."));
                }
            }
        }
        return classNames;
    }

    private static List<String> readFromFileDirectory(String path) {
        File file = new File(path);
        String[] names = file.list();
        if (null == names) {
            return null;
        } else {
            return Arrays.asList(names);
        }
    }


    public static boolean hasDeclaredAnnotation(Class<?> clazz, Class<?> annotation) {
        if (annotation == null) {
            return false;
        }
        return hasAnnotationInList(annotation, clazz.getDeclaredAnnotations());
    }

    public static boolean hasAnnotation(Class<?> clazz, Class<?> annotation) {
        if (annotation == null) {
            return false;
        }
        return hasAnnotationInList(annotation, clazz.getAnnotations());
    }

    public static boolean hasAnnotationInList(Class<?> annotation, Annotation[] annotations2) {
        return getAnnotationInList(annotation, annotations2) != null;
    }

    public static Annotation getAnnotationInList(Class<?> annotation, Annotation[] annotations) {
        if (annotations == null || annotation == null) {
            return null;
        }
        for (Annotation annotation1 : annotations) {
            if (annotation1.annotationType().equals(annotation)) {
                return annotation1;
            }
        }
        return null;
    }

    public static void copyField(Object target, Object base) {
        Class<?> clazz = base.getClass();
        Class<?> targetClass = target.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
        }
    }
}
