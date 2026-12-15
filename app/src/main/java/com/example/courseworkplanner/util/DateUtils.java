package com.example.courseworkplanner.util;

import java.time.*;
import java.time.format.*;

public final class DateUtils {
    private DateUtils() { }
    private static volatile DateProvider provider=DateProvider.SYSTEM;
    public static DateProvider provider() { return provider; }
    // Package-private injection for isolated tests; production always uses the system provider.
    static void setProviderForTests(DateProvider value) { provider=value; }
    public static long todayEpochDay() { return todayEpochDay(provider); }
    public static long todayEpochDay(DateProvider source) {
        return source.now().atZone(source.zone()).toLocalDate().toEpochDay();
    }
    public static String displayDate(long epochDay) {
        return LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
    }
    public static Instant nextLocalMidnight(Instant now,ZoneId zone) {
        return now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant();
    }
    public static long millisUntilNextMidnight(DateProvider source) {
        Instant now=source.now();
        return Math.max(1,Duration.between(now,nextLocalMidnight(now,source.zone())).toMillis());
    }
}
