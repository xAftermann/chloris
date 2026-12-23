/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Where the hand is while something is eaten or drunk.
 * In: a style and the progress from 0 to 1. Out: a Pose of small numbers, independent of the game.
 * INVARIANT: every value is finite and within the bounds of the unit test for any progress, also outside of 0 to 1.
 * INVARIANT: smooth in position and speed. The arm is a damped spring, a bite is a quick push that dies away. No plain sine.
 * INVARIANT: intensity changes how hard the bites are, never where the food is held, so 0 is calm and not broken.
 */
package woldan.chloris.core;

public final class EatingCurve {
    /** Share of the time after which the arm has arrived. */
    private static final double LIFT = 0.17;
    /** How long the push of a bite lasts and how long the hand draws back before. */
    private static final double PUSH = 0.022;
    private static final double AIM = 0.07;

    /**
     * raise: 0 at the side, 1 at the mouth. x, y, z: blocks away from there, x to the outside, y up, z towards the face.
     * pitch, yaw, roll: degrees. scale: what is left of the food. nudge: degrees the view nods.
     */
    public record Pose(double raise, double x, double y, double z, double pitch, double yaw, double roll, double scale, double nudge) {
        public static final Pose REST = new Pose(0, 0, 0, 0, 0, 0, 0, 1, 0);
    }

    private EatingCurve() {
    }

    /** A spring that swings a few percent too far and settles. Starts without a jerk. */
    static double lift(double progress) {
        double t = Math.max(0.0, progress) / LIFT;
        return 1.0 - Math.exp(-5.0 * t) * (Math.cos(6.0 * t) + 5.0 / 6.0 * Math.sin(6.0 * t));
    }

    static double smooth(double t) {
        double c = Math.min(1.0, Math.max(0.0, t));
        return c * c * c * (c * (c * 6.0 - 15.0) + 10.0);
    }

    /** One bite: a short breath back, a fast push with a peak of 1 and a slow release. t is the time since the bite. */
    static double push(double t) {
        if (t <= -AIM) {
            return 0.0;
        } else if (t < 0.0) {
            double u = Math.sin(Math.PI * (t + AIM) / AIM);
            return -0.28 * u * u;
        }
        double a = t / PUSH;
        return a * a * Math.exp(2.0 * (1.0 - a));
    }

    /** What is gone after the bites so far, 0 to 1. */
    public static double eaten(BiteStyle style, double progress) {
        double gone = 0.0;
        for (int i = 0; i < style.bites(); i++) {
            gone += smooth((progress - style.moment(i)) / 0.05);
        }
        return gone / style.bites();
    }

    public static Pose pose(BiteStyle style, double progress, double intensity) {
        double p = Double.isNaN(progress) ? 0.0 : Math.min(1.0, Math.max(0.0, progress));
        double force = Double.isNaN(intensity) ? 0.0 : Math.min(1.5, Math.max(0.0, intensity));
        double raise = lift(p);
        double push = 0.0;
        double twist = 0.0;
        for (int i = 0; i < style.bites(); i++) {
            double one = push(p - style.moment(i));
            push += one;
            // The wrist turns to the other side with every bite, a little less each time
            twist += one * (i % 2 == 0 ? 1.0 : -0.8) * (1.0 - 0.1 * i);
        }
        push *= force;
        twist *= force;
        double gone = eaten(style, p);
        return switch (style) {
            case CRUNCHY_SOLID -> new Pose(raise, 0.012 * twist, 0.035 * push - 0.03 * gone, 0.055 * push, 13.0 * push, 5.0 * twist,
                    7.0 * twist, 1.0 - 0.42 * gone, 0.9 * push);
            case SOFT_PASTRY -> new Pose(raise, 0.008 * twist, 0.022 * push - 0.03 * gone, 0.040 * push, 8.0 * push, 3.0 * twist,
                    4.0 * twist, 1.0 - 0.40 * gone, 0.5 * push);
            case JUICY_FRUIT -> new Pose(raise, 0.018 * twist, 0.040 * push - 0.02 * gone, 0.045 * push, 10.0 * push, 9.0 * twist,
                    12.0 * twist, 1.0 - 0.50 * gone, 0.7 * push);
            // The cup tips further with every sip, so the last drop comes out as well
            case HOT_DRINK_TEA -> new Pose(raise, 0.0, 0.030 * smooth(p / 0.4) + 0.018 * push, 0.030 * push,
                    raise * (10.0 + 26.0 * smooth((p - 0.16) / 0.2) + 14.0 * gone) + 7.0 * push, 0.0, 2.0 * twist, 1.0, -0.6 * push);
            case SOUP_BOWL -> new Pose(raise, 0.010 * twist, 0.045 * push, 0.020 * push,
                    raise * (8.0 + 16.0 * smooth((p - 0.16) / 0.25) + 12.0 * gone) + 9.0 * push, 0.0, 5.0 * twist, 1.0, 0.5 * push);
        };
    }
}
