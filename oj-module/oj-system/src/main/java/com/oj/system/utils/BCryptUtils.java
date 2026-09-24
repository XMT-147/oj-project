package com.oj.system.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/19 22:50
 */
/**
 * 加密算法⼯具类
 */
public class BCryptUtils {

        /**
         * ⽣成加密后密⽂
         *
         * @param password 密码
         * @return 加密字符串
         */
        public static String encryptPassword(String password) {
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            return passwordEncoder.encode(password);
        }
        /**
         * 判断密码是否相同
         *
         * @param rawPassword 真实密码        用户输入的密码
         * @param encodedPassword 加密后密⽂  从数据库中查出来的加密后的密码
         * @return 结果                      通过matches方法,可分离出从数据库中查出来的加密后的密码的盐值 ,用这个盐值再次加密用户输入的密码,接着比较二者
         */
        public static boolean matchesPassword(String rawPassword, String encodedPassword) {
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            return passwordEncoder.matches(rawPassword, encodedPassword);
        }

//    public static void main(String[] args) {
//       System.out.println(encryptPassword("123456"));
////        System.out.println(matchesPassword("123456","$2a$10$LWWyE8Gp/p7nIf99YBURB.fM..zcQc.mDw1NAhc/zSqx6ByYwkxne"));
//    }
}


