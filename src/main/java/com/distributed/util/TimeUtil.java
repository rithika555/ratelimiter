package com.distributed.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;


public final class TimeUtil {

    
    private static final DateTimeFormatter ISO_FORMATTER =
            DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC);

    private TimeUtil() {
        
    }

    
    public static Instant nowPlusSeconds(long seconds) {
        return Instant.now().plusSeconds(seconds);
    }

    
    public static long currentEpochMs() {
        return Instant.now().toEpochMilli();
    }

    
    public static String epochMsToIso(long epochMs) {
        return ISO_FORMATTER.format(Instant.ofEpochMilli(epochMs));
    }

    
    public static long remainingSeconds(long futureEpochMs) {
        return (futureEpochMs - Instant.now().toEpochMilli()) / 1_000;
    }

    
    public static String formatDuration(long totalSeconds) {
        if (totalSeconds < 0) return "0s";
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }
}