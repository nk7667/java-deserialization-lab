package com.nk7.fundamentals;

import java.io.IOException;

/**
 * 实验 2：生成包含 {@link UnsafePerson} 的字节流 ser-unsafe.bin。
 */
public class UnsafeSerializationTest {

    public static void main(String[] args) throws IOException {
        UnsafePerson p = new UnsafePerson("attacker", 0);
        SerializationTest.serialize(p, "ser-unsafe.bin");
        System.out.println("已写入 ser-unsafe.bin，请运行 UnsafeUnserializeTest（会触发 readObject）");
    }
}
