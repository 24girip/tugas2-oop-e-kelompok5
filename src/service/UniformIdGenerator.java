package service;
import java.security.SecureRandom;

public class UniformIdGenerator {
    private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int GENERATED_ID_LENGTH = 10; 
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Membangun sebuah id unik, dan mudah dibaca.
     * @param prefix sebuah string yang ditambahkan di awal (e.g., "USR-", "VNU-")
     * @return sebuah string yang terdiri dari perefix dan id alfanumerik.
     */

    //Author: Ager
    public static String generateId(String prefix) {
        StringBuilder idBuilder = new StringBuilder(GENERATED_ID_LENGTH);
        
        for (int i = 0; i < GENERATED_ID_LENGTH; i++) {
            int randomIndex = RANDOM.nextInt(ALPHABET.length());
            idBuilder.append(ALPHABET.charAt(randomIndex));
        }
        
        idBuilder.insert(GENERATED_ID_LENGTH / 2, '-');

        String safePrefix = (prefix != null) ? prefix : "";
        return safePrefix + idBuilder.toString();
    }
}