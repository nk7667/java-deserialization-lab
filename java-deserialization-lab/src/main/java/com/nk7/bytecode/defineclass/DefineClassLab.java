package com.nk7.bytecode.defineclass;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DefineClassLab {

    public static void main(String[] args) throws Exception {
        String className = "com.nk7.bytecode.defineclass.DefineClassLab$Payload";
        byte[] bytes = readClassBytes(className);
        System.out.println("原始字节码: len=" + bytes.length + ", head=" + hex(bytes, 0, Math.min(16, bytes.length)));

        System.out.println("\n=== defineDirect() vs loadByName() 对比 ===");
        System.out.println("-".repeat(80));
        
        // defineDirect 演示
        System.out.println("1. defineDirect() - 直接定义类:");
        System.out.println("   " + "-".repeat(40));
        BytecodeLoader loader1 = new BytecodeLoader(null, className, bytes);
        Class<?> c1 = loader1.defineDirect();
        System.out.println("   ✓ 直接调用defineClass()定义类");
        System.out.println("   ✓ 类加载器: " + c1.getClassLoader().getClass().getSimpleName());
        System.out.println("   ✓ 与应用类相同: " + (c1 == Payload.class));
        
        if (hasArg(args, "init")) {
            Object o1 = c1.getDeclaredConstructor().newInstance();
            System.out.println("   ✓ 实例化成功: " + o1.getClass().getName());
        }

        System.out.println();
        
        // loadByName 演示
        System.out.println("2. loadByName() - 通过名称加载:");
        System.out.println("   " + "-".repeat(40));
        ClassLoader parent = hasArg(args, "parent=app") ? DefineClassLab.class.getClassLoader() : null;
        BytecodeLoader loader2 = new BytecodeLoader(parent, className, bytes);
        Class<?> c2 = loader2.loadByName();
        System.out.println("   ✓ 调用loadClass()按名称加载");
        System.out.println("   ✓ 使用父加载器: " + (parent != null ? "AppClassLoader" : "null"));
        System.out.println("   ✓ 类加载器: " + c2.getClassLoader().getClass().getSimpleName());
        System.out.println("   ✓ 与应用类相同: " + (c2 == Payload.class));
        
        if (hasArg(args, "init")) {
            Object o2 = c2.getDeclaredConstructor().newInstance();
            System.out.println("   ✓ 实例化成功: " + o2.getClass().getName());
        }

        System.out.println();
        System.out.println("=== 对比结果 ===");
        System.out.println("✓ defineDirect() 直接定义，不经过双亲委派");
        System.out.println("✓ loadByName()  通过loadClass()，受双亲委派影响");
        System.out.println("✓ 两者加载的类相同: " + (c1 == c2));
        System.out.println("✓ 两者类名相同: " + c1.getName().equals(c2.getName()));

        System.out.println();
        System.out.println("=== parent delegation breaking demonstration ===");
        parentDelegationBreakingDemo(className, bytes);

        System.out.println();
        System.out.println("=== class loader type isolation verification ===");
        classLoaderTypeIsolationDemo(className, bytes);
    }

    private static void parentDelegationBreakingDemo(String className, byte[] bytes) throws Exception {
        // 使用AppClassLoader作为父加载器
        BytecodeLoader loaderWithParent = new BytecodeLoader(className, bytes);
        
        try {
            Class<?> c = loaderWithParent.loadByName();
            System.out.println("With AppClassLoader parent - loaded: " + c.getName());
            System.out.println("loader: " + c.getClassLoader());
            System.out.println("same as app Payload class: " + (c == Payload.class));
            
            // 尝试实例化
            Object o = c.getDeclaredConstructor().newInstance();
            System.out.println("instance created successfully");
        } catch (Exception e) {
            System.out.println("Failed to load with parent delegation: " + e.getMessage());
        }
    }

    private static void classLoaderTypeIsolationDemo(String className, byte[] bytes) throws Exception {
        // 使用不同的类加载器加载相同的类
        BytecodeLoader loader1 = new BytecodeLoader(null, className, bytes);
        BytecodeLoader loader2 = new BytecodeLoader(null, className, bytes);
        
        Class<?> c1 = loader1.defineDirect();
        Class<?> c2 = loader2.defineDirect();
        
        System.out.println("Loader1 class: " + c1.getName() + " @ " + c1.getClassLoader());
        System.out.println("Loader2 class: " + c2.getName() + " @ " + c2.getClassLoader());
        System.out.println("c1 == c2: " + (c1 == c2));
        System.out.println("c1.equals(c2): " + c1.equals(c2));
        
        try {
            System.out.println("c1.isAssignableFrom(c2): " + c1.isAssignableFrom(c2));
        } catch (Exception e) {
            System.out.println("c1.isAssignableFrom(c2) failed: " + e.getClass().getSimpleName());
        }
        
        try {
            System.out.println("c2.isAssignableFrom(c1): " + c2.isAssignableFrom(c1));
        } catch (Exception e) {
            System.out.println("c2.isAssignableFrom(c1) failed: " + e.getClass().getSimpleName());
        }
        
        // 验证实例化
        Object o1 = c1.getDeclaredConstructor().newInstance();
        Object o2 = c2.getDeclaredConstructor().newInstance();
        System.out.println("o1.getClass() == o2.getClass(): " + (o1.getClass() == o2.getClass()));
        System.out.println("o1 instanceof Payload: " + (o1 instanceof com.nk7.bytecode.defineclass.DefineClassLab.Payload));
        System.out.println("o2 instanceof Payload: " + (o2 instanceof com.nk7.bytecode.defineclass.DefineClassLab.Payload));
    }

    private static void printClassInfo(Class<?> c) {
        System.out.println("loaded=" + c.getName());
        System.out.println("loader=" + c.getClassLoader());
        System.out.println("sameAsAppPayloadClass=" + (c == Payload.class));
        System.out.println("appPayloadClassLoader=" + Payload.class.getClassLoader());
        if (c.getProtectionDomain() != null && c.getProtectionDomain().getCodeSource() != null) {
            System.out.println("codeSource=" + c.getProtectionDomain().getCodeSource().getLocation());
        } else {
            System.out.println("codeSource=null");
        }
    }

    private static boolean hasArg(String[] args, String token) {
        if (args == null || token == null) {
            return false;
        }
        for (String a : args) {
            if (token.equals(a)) {
                return true;
            }
        }
        return false;
    }

    private static byte[] readClassBytes(String className) throws Exception {
        String resourcePath = className.replace('.', '/') + ".class";
        try (InputStream in = DefineClassLab.class.getClassLoader().getResourceAsStream(resourcePath)) {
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

    private static class BytecodeLoader extends ClassLoader {
        private final String name;
        private final byte[] bytes;

        BytecodeLoader(ClassLoader parent, String name, byte[] bytes) {
            super(parent);
            this.name = name;
            this.bytes = bytes;
        }

        // 使用AppClassLoader作为父加载器的构造函数
        BytecodeLoader(String name, byte[] bytes) {
            super(DefineClassLab.class.getClassLoader());  // 使用AppClassLoader作为父加载器
            this.name = name;
            this.bytes = bytes;
        }

        Class<?> defineDirect() {
            return defineClass(name, bytes, 0, bytes.length);
        }

        Class<?> loadByName() throws ClassNotFoundException {
            return loadClass(name);
        }

        @Override
        protected Class<?> findClass(String n) throws ClassNotFoundException {
            if (!name.equals(n)) {
                throw new ClassNotFoundException(n);
            }
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}
