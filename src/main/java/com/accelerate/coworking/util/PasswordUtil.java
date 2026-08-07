package com.accelerate.coworking.util;

import org.mindrot.jbcrypt.BCrypt;
// TODO: wrap jBCrypt calls once the dependency is added to pom.xml
public class PasswordUtil {

    public static String hashPassword(String plainPassword) {
        // TODO: return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        // TODO: return BCrypt.checkpw(plainPassword, hashedPassword);
        return false;
    }
}
