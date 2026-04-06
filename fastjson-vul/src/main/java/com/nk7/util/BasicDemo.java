package com.nk7.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.annotation.JSONType;
import com.alibaba.fastjson.serializer.SerializerFeature;

/**
 * 瀵瑰簲鍗氬銆岀畝鍗曚娇鐢ㄣ€嶃€屽瓧娈垫槧灏勩€嶃€學riteClassName銆嶅熀纭€閮ㄥ垎銆?
 */
public class BasicDemo {

    public static void main(String[] args) {
        Person p = new Person("nk7", 20);
        String json1 = JSON.toJSONString(p);
        System.out.println("toJSONString: " + json1);

        String json2 = "{\"user_age\":20,\"user_name\":\"nk7\"}";
        Person p2 = JSON.parseObject(json2, Person.class);
        System.out.println("parseObject:  " + p2.getName() + ", " + p2.getAge());

        Person p3 = new Person("X", 1);
        p3.name = "ClassName";
        p3.age = 99;
        String withType = JSON.toJSONString(p3, SerializerFeature.WriteClassName);
        System.out.println("WriteClassName: " + withType);
    }

    @JSONType(orders = {"user_name", "user_age"})
    public static class Person {
        @JSONField(name = "user_name")
        private String name;
        @JSONField(name = "user_age")
        private int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }
}

