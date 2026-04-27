package com.nk7.cc.core;

import java.util.Arrays;
import java.util.List;

/**
 * 底层版链式调用器：把上一步输出作为下一步输入。
 */
public class SimpleChainedTransformer implements TransformerStep {
    private final List<TransformerStep> steps;

    public SimpleChainedTransformer(TransformerStep... steps) {
        this.steps = Arrays.asList(steps);
    }

    @Override
    public Object transform(Object input) {
        Object current = input;
        for (TransformerStep step : steps) {
            current = step.transform(current);
        }
        return current;
    }
}
