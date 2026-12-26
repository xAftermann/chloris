/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * How a number of the settings sits on a slider.
 * In: a number of ConfigFile and a place from 0 to 1. Out: a round value, the place of a value and its text.
 * INVARIANT: turning a slider to the place of a round value gives this value again.
 */
package woldan.chloris.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Dial {
    /** From this range on the lower half of a slider is stretched, short times matter more than long ones. */
    private static final double LONG = 200.0;

    private Dial() {
    }

    private static boolean stretched(ConfigFile.Number number) {
        return number.high() - number.low() >= LONG;
    }

    /** Shares and chances read best in percent, only what is counted or multiplied does not. */
    public static boolean percent(ConfigFile.Number number) {
        return !number.whole() && number.low() == 0.0 && number.high() <= 2.0;
    }

    private static double step(ConfigFile.Number number) {
        return number.whole() ? 1.0 : number.high() <= 1.0 ? 0.01 : 0.05;
    }

    public static double place(ConfigFile.Number number) {
        double part = (number.get() - number.low()) / (number.high() - number.low());
        return stretched(number) ? Math.sqrt(part) : part;
    }

    public static void turn(ConfigFile.Number number, double place) {
        double part = Math.min(1.0, Math.max(0.0, place));
        double raw = number.low() + (number.high() - number.low()) * (stretched(number) ? part * part : part);
        // Through a decimal, so that the file says 0.15 and not 0.15000000000000002
        number.set(BigDecimal.valueOf(Math.rint(raw / step(number)) * step(number)).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }

    /** The number as it is shown, without a percent sign. Every language puts that one somewhere else. */
    public static String text(ConfigFile.Number number) {
        double shown = percent(number) ? number.get() * 100.0 : number.get();
        return BigDecimal.valueOf(shown).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
