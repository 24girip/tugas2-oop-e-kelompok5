package service;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

//Author: Ager
//Koleksi method helper global untuk layer service

public class GlobalUtility{

    private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int GENERATED_ID_LENGTH = 10; 
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Membangun sebuah id unik, dan mudah dibaca.
     * @param prefix sebuah string yang ditambahkan di awal (e.g., "USR-", "VNU-")
     * @return sebuah string yang terdiri dari perefix dan id alfanumerik.
     */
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

    /**
     * Mengecek jika sebuah String yang mewakili kolom berada dalam sebuah list.
     * Biasanya list yang menentukan jika sebuah kolom data itu valid atau tidak.
     * @param column sebuah String yang mewakili kolom data.
     * @param list sebuah List yang berisi kumpulan kolom data.
     * @return true jika kolom berada di list, false sebaliknya.
     */
    public static boolean isInList(String column, List<String> list){
        column = column.trim();
        if (column == null || column.isEmpty()) {
            return false;
        }
        return list.contains(column);
    }

    /**
     * Mengambil value String secara aman dari map.
     * @param map sebuah Map<String, Object> yang akan diekstrak value dari key.
     * @param key sebuah String yang mewakili value yang akan diekstrak.
     * @return sebuah String yang berhasil diesktrak atau null jika kosong
     */

    public static String extractString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        String strValue = String.valueOf(value).trim();
        return strValue.isEmpty() ? null : strValue;
    }
}