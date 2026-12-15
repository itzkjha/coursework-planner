package com.example.courseworkplanner;
import com.example.courseworkplanner.util.*;
import java.time.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class DateUtilsTest {
    private DateProvider source(String now,String zone) {
        return new DateProvider() {public Instant now(){return Instant.parse(now);}public ZoneId zone(){return ZoneId.of(zone);}};
    }
    @Test public void localDayDependsOnZoneNotUtc() {
        assertEquals(LocalDate.of(2026,11,21).toEpochDay(),DateUtils.todayEpochDay(source("2026-11-22T01:00:00Z","America/Chicago")));
        assertEquals(LocalDate.of(2026,11,22).toEpochDay(),DateUtils.todayEpochDay(source("2026-11-22T01:00:00Z","Asia/Kathmandu")));
    }
    @Test public void nextMidnightHonorsDstShortAndLongDays() {
        DateProvider spring=source("2026-03-08T06:00:00Z","America/Chicago");
        DateProvider autumn=source("2026-11-01T05:00:00Z","America/Chicago");
        assertEquals(23*60*60*1000L,DateUtils.millisUntilNextMidnight(spring));
        assertEquals(25*60*60*1000L,DateUtils.millisUntilNextMidnight(autumn));
    }
    @Test public void midnightAtExactBoundarySchedulesNextDayAndHandlesYearRollover() {
        DateProvider p=source("2026-12-31T18:15:00Z","Asia/Kathmandu");
        assertEquals(LocalDate.of(2027,1,1).toEpochDay(),DateUtils.todayEpochDay(p));
        assertEquals(24*60*60*1000L,DateUtils.millisUntilNextMidnight(p));
        assertEquals(Instant.parse("2027-01-01T18:15:00Z"),DateUtils.nextLocalMidnight(p.now(),p.zone()));
    }
}
