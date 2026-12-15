package com.example.courseworkplanner.util;

import java.time.Instant;
import java.time.ZoneId;

/** Replaceable clock; zone is read afresh so device zone changes are respected. */
public interface DateProvider {
    Instant now();
    ZoneId zone();
    DateProvider SYSTEM = new DateProvider() {
        public Instant now() { return Instant.now(); }
        public ZoneId zone() { return ZoneId.systemDefault(); }
    };
}
