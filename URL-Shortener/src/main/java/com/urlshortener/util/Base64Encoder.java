package com.urlshortener.util;

import java.util.Base64;
import java.util.Random;

public class Base64Encoder {

    public static final String BASE64 = "abcdefghijklmnopqrstuvwxyz$123456789&ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final int SHORT_CODE_LENGTH = 8;
    public static final Random random = new Random();

    public static String generateShortCode(){
        StringBuilder sb = new StringBuilder();
        for(int i = 0 ; i < SHORT_CODE_LENGTH ; i++){
            sb.append(BASE64.charAt(random.nextInt(BASE64.length())));
        }
        return sb.toString();
    }

    public static String encode(long id) {
        if (id == 0) return String.valueOf(BASE64.charAt(0));

        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(BASE64.charAt((int) (id % 62)));
            id /= 62;
        }
        return sb.reverse().toString();
    }

    /**
     * Convert Base62 short code back to ID
     */
    public static long decode(String shortCode) {
        long id = 0;
        for (int i = 0; i < shortCode.length(); i++) {
            id = id * 62 + BASE64.indexOf(shortCode.charAt(i));
        }
        return id;
    }
}
