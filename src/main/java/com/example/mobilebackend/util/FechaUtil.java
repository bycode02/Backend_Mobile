package com.example.mobilebackend.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/** Fechas en el mismo formato que la app (ver FormatoFecha.kt). */
public final class FechaUtil {

    public static final long DIA_MS = 24L * 60 * 60 * 1000;

    private static final ZoneId CHILE = ZoneId.of("America/Santiago");

    /**
     * "Hora de reloj" de este momento: la fecha y hora que marca un reloj en Chile, guardada como
     * si fuera UTC (medianoche UTC del día + minutos). Igual que FormatoFecha.ahoraReloj().
     */
    public static long ahoraReloj() {
        return LocalDateTime.now(CHILE).truncatedTo(ChronoUnit.MINUTES)
                .toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    /** Medianoche UTC del día de una "hora de reloj". */
    public static long dia(long relojUtc) {
        return relojUtc - Math.floorMod(relojUtc, DIA_MS);
    }

    private FechaUtil() {
    }
}
