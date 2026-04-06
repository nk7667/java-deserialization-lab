package com.nk7.fundamentals;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

/**
 * 实验 1（续）：从 ser.bin 反序列化 {@link Person}。需先运行 {@link SerializationTest}。
 */
public class UnserializeTest {

    public static Object unserialize(String fileName) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return ois.readObject();
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Person person = (Person) unserialize("ser.bin");
        System.out.println(person);
    }
}
