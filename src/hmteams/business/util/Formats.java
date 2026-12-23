package hmteams.business.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Screens show dates as DD/MM/YYYY and times as HH:MM; the database stores real DATE and DATETIME values.
public final class Formats {
    private Formats() {}
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static String date(LocalDate d) { return d == null ? "" : D.format(d); }
    public static String dateTime(LocalDateTime d) { return d == null ? "" : DT.format(d); }
}
