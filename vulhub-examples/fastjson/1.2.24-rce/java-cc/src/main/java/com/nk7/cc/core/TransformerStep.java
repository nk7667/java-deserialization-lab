package com.nk7.cc.core;

/**
 * 底层抽象：输入一个对象，输出一个对象。
 * 这个接口和 commons-collections 的 Transformer 思想一致。
 */
public interface TransformerStep {
    Object transform(Object input);
}
