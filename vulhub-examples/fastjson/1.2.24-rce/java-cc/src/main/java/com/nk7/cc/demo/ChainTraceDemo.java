package com.nk7.cc.demo;

import org.apache.commons.collections.Transformer;
import org.apache.commons.collections.functors.ChainedTransformer;
import org.apache.commons.collections.functors.ConstantTransformer;
import org.apache.commons.collections.functors.InvokerTransformer;

/**
 * 调试版：展示 CC 常见 Transformer 组合是如何逐步传递数据的。
 * 这个示例只做反射读信息，不执行系统命令。
 */
public class ChainTraceDemo {
    public static void main(String[] args) {
        Transformer[] chain = new Transformer[] {
            new LoggingTransformer(
                "step1-constant",
                new ConstantTransformer(Class.class)
            ),
            new LoggingTransformer(
                "step2-getMethod",
                new InvokerTransformer(
                    "getMethod",
                    new Class[] {String.class, Class[].class},
                    new Object[] {"getName", new Class[0]}
                )
            ),
            new LoggingTransformer(
                "step3-invoke",
                new InvokerTransformer(
                    "invoke",
                    new Class[] {Object.class, Object[].class},
                    new Object[] {String.class, new Object[0]}
                )
            )
        };

        ChainedTransformer chained = new ChainedTransformer(chain);
        Object result = chained.transform("ignored-input");
        System.out.println("[final] " + result);
    }

    private static class LoggingTransformer implements Transformer {
        private final String name;
        private final Transformer delegate;

        private LoggingTransformer(String name, Transformer delegate) {
            this.name = name;
            this.delegate = delegate;
        }

        @Override
        public Object transform(Object input) {
            System.out.println("[" + name + "] input  = " + format(input));
            Object output = delegate.transform(input);
            System.out.println("[" + name + "] output = " + format(output));
            return output;
        }

        private String format(Object o) {
            if (o == null) {
                return "null";
            }
            return o + " (" + o.getClass().getName() + ")";
        }
    }
}
