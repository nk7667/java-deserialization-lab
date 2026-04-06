package com.nk7.fundamentals;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * 实验 1：序列化 {@link Person} 到 ser.bin（默认写在当前工作目录）。
 */
public class SerializationTest {

    public static void serialize(Object obj, String fileName) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(obj);
        }
    }

    public static void main(String[] args) throws IOException {
        Person person = new Person("bb", 22);
        serialize(person, "ser.bin");
        System.out.println("已写入 ser.bin: " + person);
    }
}
