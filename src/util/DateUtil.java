package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public class DateUtil {

    private static final DateTimeFormatter OUT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // 2025-12-20T20:32:53.587518600
    // 2025-12-20 20:32:53
    // 2025-12-20T20:32:53
    private static final DateTimeFormatter FLEX = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd")
            .optionalStart().appendLiteral('T').optionalEnd()
            .optionalStart().appendLiteral(' ').optionalEnd()
            .appendPattern("HH:mm:ss")
            .optionalStart().appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true).optionalEnd()
            .toFormatter();

    private DateUtil() {}

    public static String nowForDb() {
        // DB'ye ISO gibi kaydet
        return LocalDateTime.now().toString();
    }

    public static String formatForUI(Object value) {
        if (value == null) return "";
        try {
            if (value instanceof LocalDateTime ldt) {
                return ldt.format(OUT);
            }
            String s = value.toString().trim();

            // Eğer sadece dakika var gibi gelirse (nadir), saniye ekle
            if (s.matches("^\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}$")) {
                s = s + ":00";
            }

            LocalDateTime t = LocalDateTime.parse(s.replace(' ', 'T'), FLEX);
            return t.format(OUT);

        } catch (Exception e) {
            // parse edemezsek aynen bas
            return value.toString();
        }
    }
}
