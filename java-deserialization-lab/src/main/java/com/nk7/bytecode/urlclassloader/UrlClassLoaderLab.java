package com.nk7.bytecode.urlclassloader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;

public class UrlClassLoaderLab {

    public static void main(String[] args) throws Exception {
        String className = "com.nk7.bytecode.urlclassloader.UrlClassLoaderLab$Payload";

        System.out.println("=== URLClassLoader(file://) ===");
        byte[] bytes = readClassBytes(className);
        System.out.println("classBytes.len=" + bytes.length + ", head=" + hex(bytes, 0, Math.min(16, bytes.length)));

        File root = new File(System.getProperty("java.io.tmpdir"), "bytecode-urlclassloader-" + System.nanoTime());
        File outFile = new File(root, className.replace('.', '/') + ".class");
        if (!outFile.getParentFile().exists() && !outFile.getParentFile().mkdirs()) {
            throw new IllegalStateException("mkdirs failed: " + outFile.getParent());
        }
        try (FileOutputStream out = new FileOutputStream(outFile)) {
            out.write(bytes);
        }

        System.out.println("tempRoot=" + root.getAbsolutePath());
        System.out.println("outFile=" + outFile.getAbsolutePath() + ", len=" + outFile.length());

        URL[] urls = new URL[]{root.toURI().toURL()};
        try (URLClassLoader loader = new URLClassLoader(urls, null)) {
            Class<?> c = loader.loadClass(className);
            System.out.println("loaded=" + c.getName());
            System.out.println("loader=" + c.getClassLoader());
            if (c.getProtectionDomain() != null && c.getProtectionDomain().getCodeSource() != null) {
                System.out.println("codeSource=" + c.getProtectionDomain().getCodeSource().getLocation());
            } else {
                System.out.println("codeSource=null");
            }
            Object o = c.getDeclaredConstructor().newInstance();
            System.out.println("instance=" + o.getClass().getName());
        }
    }

    private static byte[] readClassBytes(String className) throws Exception {
        String resourcePath = className.replace('.', '/') + ".class";
        try (InputStream in = UrlClassLoaderLab.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalArgumentException("class not found: " + resourcePath);
            }
            return readAllBytes(in);
        }
    }

    private static byte[] readAllBytes(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static String hex(byte[] bytes, int off, int len) {
        if (bytes == null) {
            return "null";
        }
        if (off < 0) {
            off = 0;
        }
        if (len < 0) {
            len = 0;
        }
        int end = Math.min(bytes.length, off + len);
        StringBuilder sb = new StringBuilder();
        for (int i = off; i < end; i++) {
            int v = bytes[i] & 0xFF;
            if (i > off) {
                sb.append(' ');
            }
            char hi = Character.toUpperCase(Character.forDigit((v >>> 4) & 0xF, 16));
            char lo = Character.toUpperCase(Character.forDigit(v & 0xF, 16));
            sb.append(hi).append(lo);
        }
        return sb.toString();
    }

    public static class Payload {
        static {
            try {
                Runtime.getRuntime().exec("calc.exe");
                System.out.println("Payload.<clinit> executed calc.exe");
            } catch (Exception e) {
                System.out.println("Payload.<clinit> failed to execute calc.exe: " + e.getMessage());
            }
        }

        public Payload() {
            System.out.println("Payload.<init> invoked");
        }
    }
}
