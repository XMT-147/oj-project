package com.oj.common.core.utils;




import com.oj.common.core.constants.JwtConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.HashMap;
import java.util.Map;

public class JwtUtils {

    /**
     * ⽣成令牌
     *
     * @param claims 数据
     * @param secret 密钥
     * @return 令牌
     */
    public static String createToken(Map<String, Object> claims, String secret)
    {
        String token =
                Jwts.builder().setClaims(claims).signWith(SignatureAlgorithm.HS512, secret).compact();
                                                 //签名算法
        return token;
    }
    /**
     * 从令牌中获取数据
     *
     * @param token 令牌
     * @param secret 密钥
     * @return 数据
     */
    public static Claims parseToken(String token, String secret) {
        return
                Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    public static String getUserKey(Claims claims) {
        return toStr(claims.get(JwtConstants.LOGIN_USER_KEY));
    }
    public static String getUserId(Claims claims) {
        return toStr(claims.get(JwtConstants.LOGIN_USER_ID));
    }

    private static String toStr(Object value) {
        if(value ==null){
            return "";
        }
        return value.toString();
    }

    public static void main(String[] args) {
        //测试生成Token方法
//        Map<String,Object> claims=new HashMap<>();
//        claims.put("userId",123456789L);
//        System.out.println(createToken(claims, "asdfgxcvhfdhg"));


        //测试从令牌中获取数据的方法
        String token="eyJhbGciOiJIUzUxMiJ9.eyJ1c2VySWQiOjEyMzQ1Njc4OX0.wwpGq0Y1hWSRBzZZJSH14ByCcquzSY0cMMTjXZNmOvXOF5u22YTO5pRyOGAIoKGOeY7IDmEXw575X_-LplSNFA";
        Claims claim = parseToken(token, "asdfgxcvhfdhg");
        System.out.println(claim);


        //做身份认证的步骤
        //1.用户登录成功之后,调用createToken生成令牌,并将这个令牌发送给客户端

        //2.后续所有请求,在调用具体的接口之前,都要先通过token进行身份认证

        //3.用户使用系统的过程中我们需要进行适时的延长jwt的过期时间


    }




}