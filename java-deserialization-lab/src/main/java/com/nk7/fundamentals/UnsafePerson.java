package com.nk7.fundamentals;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/**
 * 演示不安全反序列化：readObject 在反序列化时由 JVM 自动调用。
 * <p>
 * 实验：先运行 {@link UnsafeSerializationTest} 生成 ser-unsafe.bin，
 * 再运行 {@link UnsafeUnserializeTest}（会尝试打开计算器，仅在自己环境执行）。
 */
public class UnsafePerson implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int age;

    /**
     * 反序列化时由 {@link java.io.ObjectInputStream} 通过反射调用，源码里不出现 {@code new UnsafePerson()} 也会用到。
     */
    @SuppressWarnings("unused")
    public UnsafePerson() {
    }

    public UnsafePerson(String name, int age) {
        this.name = name;
        this.age = age;
    }

    @Override
    public String toString() {
        return "UnsafePerson [name=" + name + ", age=" + age + "]";
    }

    @SuppressWarnings("unused")
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        openCalculatorForDemo();
    }

    private static void openCalculatorForDemo() throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            new ProcessBuilder("cmd", "/c", "calc").start();
        } else if (os.contains("mac")) {
            Runtime.getRuntime().exec(new String[]{"open", "-a", "Calculator"});
        } else {
            new ProcessBuilder("xdg-open", "calculator:").start();
        }
    }
}
