package com.nk7.cc.demo;

import com.nk7.cc.core.SimpleChainedTransformer;
import com.nk7.cc.core.TransformerStep;

/**
 * 第一阶段：不依赖第三方库，先理解“链式执行”的底层机制。
 */
public class LowLevelChainDemo {
    public static void main(String[] args) {
        TransformerStep trim = input -> ((String) input).trim();
        TransformerStep upper = input -> ((String) input).toUpperCase();
        TransformerStep addPrefix = input -> "[CC-CHAIN] " + input;
        TransformerStep addSuffix = input -> input + " <- done";

        SimpleChainedTransformer chain =
            new SimpleChainedTransformer(trim, upper, addPrefix, addSuffix);

        Object result = chain.transform("   hello cc   ");
        System.out.println("LowLevelChainDemo result: " + result);
    }
}
