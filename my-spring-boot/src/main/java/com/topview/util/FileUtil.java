package com.topview.util;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class FileUtil {
    /**
     * 扫描指定类所在包的所有class文件并封装成Class对象返回
     * @param clazz 目标类
     * @return 该包下所有类的Class对象列表
     */
    public static List<Class<?>> getAllClass(Class<?> clazz){
        if(clazz == null) {
            return new ArrayList<>();
        }
        
        Package pkg = clazz.getPackage();
        if(pkg == null) {
            return new ArrayList<>();
        }
        
        String packageName = pkg.getName();
        String packagePath = packageName.replace(".", "/");
        ClassLoader classLoader = clazz.getClassLoader();
        if(classLoader == null) {
            return new ArrayList<>();
        }
        
        List<Class<?>> classList = new ArrayList<>();
        try {
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            while(resources.hasMoreElements()){
                URL url = resources.nextElement();
                if(url != null && "file".equals(url.getProtocol())){
                    File directory = new File(url.getPath());
                    scanDirectory(directory, packageName, classList);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return classList;
    }

    /**
     * 递归扫描目录下的所有class文件
     * @param directory 当前目录
     * @param packageName 包名
     * @param classList 收集到的类列表
     */
    public static void scanDirectory(File directory, String packageName, List<Class<?>> classList) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            if(file.isDirectory()){
                // 递归处理子目录，拼接子包名
                String subPackageName = packageName.isEmpty() ? file.getName() : packageName + "." + file.getName();
                scanDirectory(file, subPackageName, classList);
            } else {
                String fileName = file.getName();
                if(fileName.endsWith(".class")){
                    String className = fileName.substring(0, fileName.length() - 6);
                    String fullClassName = packageName.isEmpty() ? className : packageName + "." + className;
                    
                    try {
                        Class<?> clazz = Class.forName(fullClassName);
                        classList.add(clazz);
                    } catch (ClassNotFoundException e) {
                        System.err.println("无法加载类: " + fullClassName);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        List<Class<?>> classes = getAllClass(FileUtil.class);
        System.out.println("扫描到的类数量: " + classes.size());
        for (Class<?> clazz : classes) {
            System.out.println(clazz.getName());
        }
    }

}
