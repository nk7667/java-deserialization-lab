package com.nk7.util;

import com.alibaba.fastjson.JSON;

import java.io.File;
import java.net.URL;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * 杩愯锛歮vn -q exec:java
 * 鎴栨寚瀹氫富绫伙細mvn -q exec:java -Dexec.mainClass=com.wuya.demo.EnvCheck
 */
public class EnvCheck {
    public static void main(String[] args) {
        System.out.println("=== Fastjson 瀛︿範鐜鑷 ===");
        System.out.println("java.version = " + System.getProperty("java.version"));
        System.out.println("java.home    = " + System.getProperty("java.home"));
        System.out.println("fastjson     = " + resolveFastjsonVersion());
        System.out.println("fastjson jar = " + resolveFastjsonJar());
        if (!isJava8()) {
            System.out.println("提示: 博客与老漏洞链多在 JDK 8 验证；TemplatesImpl / JNDI 建议在 JDK8 下跑。");
        }
        System.out.println("============================");
    }

    private static String resolveFastjsonVersion() {
        Package pkg = JSON.class.getPackage();
        if (pkg != null && pkg.getImplementationVersion() != null) {
            return pkg.getImplementationVersion();
        }
        try {
            URL url = JSON.class.getProtectionDomain().getCodeSource().getLocation();
            if (url == null) {
                return "(unknown)";
            }
            File f = new File(url.toURI());
            if (!f.isFile() || !f.getName().endsWith(".jar")) {
                return "(unknown)";
            }
            try (JarFile jar = new JarFile(f)) {
                Manifest mf = jar.getManifest();
                if (mf != null) {
                    Attributes main = mf.getMainAttributes();
                    String v = main.getValue("Implementation-Version");
                    if (v != null) {
                        return v;
                    }
                }
            }
            String name = f.getName();
            if (name.startsWith("fastjson-") && name.endsWith(".jar")) {
                return name.substring("fastjson-".length(), name.length() - ".jar".length());
            }
            return "(unknown)";
        } catch (Exception e) {
            return "(unknown)";
        }
    }

    private static boolean isJava8() {
        String v = System.getProperty("java.version", "");
        return v.startsWith("1.8");
    }

    private static String resolveFastjsonJar() {
        try {
            URL url = JSON.class.getProtectionDomain().getCodeSource().getLocation();
            return url != null ? url.toString() : "(unknown)";
        } catch (Exception e) {
            return "(unknown)";
        }
    }
}

