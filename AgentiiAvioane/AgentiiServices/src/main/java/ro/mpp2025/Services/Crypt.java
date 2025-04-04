package ro.mpp2025.Services;


import org.mindrot.jbcrypt.BCrypt;

public class Crypt {
    public static String encrypt(String plainText) {
        return BCrypt.hashpw(plainText, BCrypt.gensalt(12));
    }

    public static boolean checkPassword(String plainText, String hashedPassword) {
        return BCrypt.checkpw(plainText, hashedPassword);
    }
}
