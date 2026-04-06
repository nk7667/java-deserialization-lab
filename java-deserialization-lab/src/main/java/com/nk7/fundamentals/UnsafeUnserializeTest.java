package com.nk7.fundamentals;

import java.io.IOException;

/**
 * 实验 2（续）：读取 ser-unsafe.bin，触发 {@link UnsafePerson} 的 readObject。仅在自己环境运行。
 */
public class UnsafeUnserializeTest {

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        UnsafePerson p = (UnsafePerson) UnserializeTest.unserialize("ser-unsafe.bin");
        System.out.println("反序列化结果: " + p);
    }
}
