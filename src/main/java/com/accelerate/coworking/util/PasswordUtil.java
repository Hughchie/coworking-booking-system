package com.accelerate.coworking.util;

// TODO: wrap jBCrypt calls once the dependency is added to pom.xml
public class PasswordUtil {

    public static String hash(String plainPassword) {
        // TODO: return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        return null;
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        // TODO: return BCrypt.checkpw(plainPassword, hashedPassword);
        return false;
    }
}
