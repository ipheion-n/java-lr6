package simple;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Перекладач з англійської на українську: словник у вигляді HashMap&lt;String, String&gt;. */
public class Translator {
    private final Map<String, String> dictionary = new HashMap<>();

    /** Додає пару «англійське слово – український переклад». */
    public void addWord(String english, String ukrainian) {
        if (english == null || english.isBlank() || ukrainian == null || ukrainian.isBlank()) {
            throw new IllegalArgumentException("Слово та переклад не можуть бути порожніми.");
        }
        if (!english.trim().matches("[A-Za-z]+([-'][A-Za-z]+)*")) {
            throw new IllegalArgumentException("Англійське слово має містити лише латинські літери: " + english);
        }
        if (!ukrainian.trim().matches("[А-ЩЬЮЯҐЄІЇа-щьюяґєії'’ -]+")) {
            throw new IllegalArgumentException("Переклад має містити лише українські літери: " + ukrainian);
        }
        dictionary.put(english.trim().toLowerCase(), ukrainian.trim().toLowerCase());
    }

    public int size() {
        return dictionary.size();
    }

    /** Словник, відсортований за англійським словом (для показу). */
    public Map<String, String> sortedView() {
        return new TreeMap<>(dictionary);
    }

    /** Перекладає фразу слово за словом; невідомі слова лишаються в квадратних дужках. */
    public String translate(String phrase) {
        if (phrase == null || phrase.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String token : phrase.trim().split("\\s+")) {
            int start = 0;
            int end = token.length();
            while (start < end && !Character.isLetter(token.charAt(start))) {
                start++;
            }
            while (end > start && !Character.isLetter(token.charAt(end - 1))) {
                end--;
            }
            String core = token.substring(start, end);
            String translated = dictionary.get(core.toLowerCase());
            String word = core.isEmpty() ? "" : (translated != null ? translated : "[" + core + "]");
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(token, 0, start).append(word).append(token.substring(end));
        }
        return sb.toString();
    }
}
