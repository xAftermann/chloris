/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The way of a fork, a spoon, a glass or a hand between the table and the mouth.
 * In: the serving, the style and the progress from 0 to 1. Out: a Move of small numbers, independent of the game.
 * INVARIANT: at the moment of a mouthful the tool is at the mouth, and it has touched the food before.
 * INVARIANT: smooth in position. Every value stays within the bounds of the unit test, also outside of 0 to 1.
 */
package woldan.chloris.core;

public final class MealCurve {
    /** From here on the tool goes away again. */
    private static final double DONE = 0.93;
    /** How long the tool rests at the mouth. */
    private static final double REST = 0.025;

    /**
     * raise: 0 below the view, 1 in place. mouth: 0 at the food, 1 at the mouth. tool: 0 out of sight, 1 in use.
     * bites: how many pieces have left the dish. taken: how many have been swallowed. push: a short nudge at a bite.
     */
    public record Move(double raise, double mouth, double tool, int bites, int taken, double push) {
        /** Whether a piece is on the way to the mouth. */
        public boolean loaded() {
            return bites > taken;
        }
    }

    private MealCurve() {
    }

    public static Move move(Serving serving, BiteStyle style, double progress) {
        double p = Double.isNaN(progress) ? 0.0 : Math.min(1.0, Math.max(0.0, progress));
        int all = serving.bites(style);
        double raise = EatingCurve.lift(p) * (1.0 - EatingCurve.smooth((p - 0.95) / 0.05));
        double push = 0.0;
        int taken = 0;
        int picked = 0;
        double mouth = 0.0;
        for (int i = 0; i < all; i++) {
            double at = serving.moment(style, i);
            push += EatingCurve.push(p - at);
            taken += p >= at ? 1 : 0;
            double from = i == 0 ? 0.10 : serving.moment(style, i - 1) + REST;
            double touch = from + (at - from) * 0.48;
            picked += p >= touch ? 1 : 0;
            if (p >= from && p < at + REST) {
                // Down to the food, a short stay in it, up to the mouth
                double down = i == 0 ? 0.0 : 1.0 - EatingCurve.smooth((p - from) / (touch - from));
                mouth = p < touch ? down : EatingCurve.smooth((p - touch - (at - touch) * 0.12) / ((at - touch) * 0.88));
            } else if (i == all - 1 && p >= at + REST) {
                mouth = 1.0 - EatingCurve.smooth((p - at - REST) / 0.06);
            }
        }
        double tool = EatingCurve.smooth((p - 0.03) / 0.13) * (1.0 - EatingCurve.smooth((p - DONE) / 0.05));
        if (serving.drink()) {
            // A glass goes up once, tips at every sip and comes back to its saucer
            double first = serving.moment(style, 0);
            double last = serving.moment(style, all - 1);
            mouth = EatingCurve.smooth((p - 0.12) / (first - 0.14)) * (1.0 - EatingCurve.smooth((p - last - 0.05) / 0.09));
            picked = taken;
        } else if (serving == Serving.HAND) {
            mouth = raise;
            picked = taken;
        }
        return new Move(raise, mouth, tool, picked, taken, push);
    }
}
