/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * How somebody seen from outside holds a dish, a fork, a glass or a piece of bread, and where the arms go for it.
 * In: the serving, a Move of core/MealCurve and where shoulders and head are. Out: a Stance, places in pixels of the player model.
 * INVARIANT: x runs to the right hand of the player, y up and z to the back. The neck is the origin, one block has 16 pixels.
 * INVARIANT: an arm of the game cannot bend, its hand is always REACH pixels from the shoulder.
 * INVARIANT: the pose of the model and the drawing use the same Stance, so no hand is empty and no plate floats.
 */
package woldan.chloris.core;

public final class TableArms {
    /** From the shoulder to the middle of the fist. */
    public static final double REACH = 10.0;
    /** Size of a fork or a spoon against the drawings of Tableware. */
    public static final double TOOL = 0.45;
    public static final double HELD = 0.50;
    /** From the tip of a fork and of a piece of bread to the hand. */
    private static final double FORK = 5.6;
    private static final double BREAD = 2.8;
    /** From the middle of a glass or a fruit to the hand beside it. */
    private static final double SIDE = 3.4;
    private static final double[] MOUTH = {0.0, 2.0, -4.6};

    /** Shoulders are the middle of an arm at its upper end. yaw and pitch turn the head around y and then x, in degrees. */
    public record Body(double[] right, double[] left, double[] head, double yaw, double pitch) {
        double[] at(double x, double y, double z, double more) {
            return add(head, turned(x, y, z, yaw, pitch + more));
        }
    }

    /**
     * eats and holds are the hands of the arm with the food and of the other one, with how much of the usual pose they replace.
     * dish is the ground of plate, bowl or saucer. thing is the tip of a fork, the ground of a glass or the middle of a fruit,
     * along the way from a tip to the end of its handle, and tip how far a glass leans to the face in degrees.
     */
    public record Stance(double[] eats, double eating, double[] holds, double holding, double[] dish, double[] thing, double[] along, double tip) {
    }

    private TableArms() {
    }

    /** Size of the dish against the drawings of Tableware. */
    public static double size(Serving serving) {
        return serving.drink() ? 0.42 : serving.deep() ? 0.40 : serving == Serving.PAN ? 0.42 : 0.46;
    }

    private static double brim(Serving serving) {
        return serving == Serving.GLASS ? 9.1 : serving == Serving.CUP ? 5.0 : 8.2;
    }

    // ---------------------------------------------------------------- numbers

    static double[] add(double[] a, double[] b) {
        return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    private static double[] add(double[] a, double[] b, double part) {
        return new double[] {a[0] + b[0] * part, a[1] + b[1] * part, a[2] + b[2] * part};
    }

    static double[] mix(double[] a, double[] b, double part) {
        return new double[] {a[0] + (b[0] - a[0]) * part, a[1] + (b[1] - a[1]) * part, a[2] + (b[2] - a[2]) * part};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] unit(double x, double y, double z) {
        double size = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        return new double[] {x / size, y / size, z / size};
    }

    private static double[] unit(double[] a) {
        return unit(a[0], a[1], a[2]);
    }

    /** Around x first and then around y, like the head of the game. */
    static double[] turned(double x, double y, double z, double yaw, double pitch) {
        double s = Math.sin(Math.toRadians(pitch));
        double c = Math.cos(Math.toRadians(pitch));
        double up = y * c - z * s;
        double back = y * s + z * c;
        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));
        return new double[] {x * cos + back * sin, up, back * cos - x * sin};
    }

    /** The direction from a thing to the hand that holds it, as near to wish as the straight arm allows. */
    static double[] grip(double[] shoulder, double[] thing, double length, double[] wish) {
        double[] way = {thing[0] - shoulder[0], thing[1] - shoulder[1], thing[2] - shoulder[2]};
        double far = Math.max(1.0E-6, Math.sqrt(dot(way, way)));
        double[] out = unit(way);
        double along = Math.max(-0.96, Math.min(0.96, (REACH * REACH - far * far - length * length) / (2.0 * far * length)));
        double[] beside = unit(add(wish, out, -dot(wish, out)));
        return add(new double[] {out[0] * along, out[1] * along, out[2] * along}, beside, Math.sqrt(1.0 - along * along));
    }

    // ---------------------------------------------------------------- poses

    /** A dish on the flat hand in front, the hand goes down and in while it hits something. swing runs from 0 to 1. */
    private static double[] carry(double[] shoulder, double side, double swing) {
        double hit = Math.sin(Math.PI * swing);
        return add(shoulder, unit(side * (-0.10 - 0.30 * hit), -0.46 - 0.35 * hit, -0.88), REACH);
    }

    /** What is only carried. */
    public static Stance carried(Serving serving, double side, Body body, double swing) {
        return meal(serving, new MealCurve.Move(0.0, 0.0, 0.0, 0, 0, 0.0), 0.0, true, side, body, swing, new double[3]);
    }

    /**
     * A meal. eaten runs from 0 to 1, side is 1 for those who eat with the right hand, carried is false when the dish was not in the hand before.
     * touch is where the next bite is taken, as Portion gives it. Bread and fruit need no dish and use fruit().
     */
    public static Stance meal(Serving serving, MealCurve.Move move, double eaten, boolean carried, double side, Body body, double swing, double[] touch) {
        double raise = Math.max(0.0, Math.min(1.0, move.raise()));
        double[] shoulder = side > 0 ? body.right : body.left;
        double[] other = side > 0 ? body.left : body.right;
        double size = size(serving);
        double[] carrying = carry(shoulder, side, swing);
        double[] holding = add(other, unit(side * 0.30, -0.56, -0.80), REACH);
        double[] from = add(carrying, new double[] {side * -0.5, 2.3, -1.2});
        double[] to = add(holding, new double[] {side * 1.6, 2.3, -0.9});
        double[] dish = carried ? mix(from, to, raise) : add(to, new double[] {0.0, -8.0 * (1.0 - raise), 0.0});
        double needs = serving == Serving.COPPER ? 0.0 : raise;
        double m = move.mouth();
        double t = move.tool();
        double weight = carried ? 1.0 : t;
        if (serving.drink()) {
            double lean = m * (18.0 + 26.0 * eaten) + 14.0 * Math.max(0.0, move.push());
            double[] lips = body.at(MOUTH[0], MOUTH[1], MOUTH[2], 0.0);
            double[] low = turned(0.0, brim(serving) * size, 1.1, body.yaw, body.pitch + lean);
            double[] stands = add(dish, new double[] {0.0, serving == Serving.COPPER ? 0.0 : Tableware.SAUCER_FLOOR * size, 0.0});
            double[] glass = mix(stands, add(lips, low, -1.0), m);
            glass[1] += Math.sin(Math.PI * m) * 1.0;
            double[] middle = add(glass, turned(0.0, brim(serving) * size * 0.5, 0.0, body.yaw * m, body.pitch * m + lean));
            double[] hand = add(middle, grip(shoulder, middle, SIDE, new double[] {side * 0.90, -0.10, -0.45}), SIDE);
            return new Stance(mix(carrying, hand, t), weight, holding, needs, dish, glass, new double[] {0.0, 1.0, 0.0}, lean);
        }
        double length = serving.bread() ? BREAD : FORK;
        double[] food = {dish[0] + touch[0] * size, dish[1] + touch[1] * size, dish[2] + touch[2] * size};
        double[] lips = body.at(MOUTH[0], MOUTH[1], MOUTH[2], 0.0);
        double[] tip = mix(food, lips, m);
        tip[1] += Math.sin(Math.PI * m) * 0.8 + 0.2 * move.push();
        tip[2] -= Math.sin(Math.PI * m) * 1.2;
        double[] wish = unit(mix(unit(side * 0.60, 0.75, -0.25), unit(side * 0.80, 0.05, -0.60), m));
        double[] along = grip(shoulder, tip, length, wish);
        double[] hand = add(tip, along, length);
        // Until the hand takes it, it lies on the rim or leans in the bowl
        double[] rest = serving.deep() ? new double[] {side * 2.6, 4.6, 2.0} : new double[] {side * 1.6, 2.2, 5.6};
        double[] lies = serving.deep() ? unit(side * 0.80, 0.52, 0.10) : unit(side * 0.97, 0.03, -0.16);
        return new Stance(mix(carrying, hand, t), weight, holding, needs, dish, mix(add(dish, rest, size), tip, t), unit(mix(lies, along, t)), 0.0);
    }

    /** Bread or fruit on its way from fist, where the hand is without a meal, to the mouth. It gets shorter from above. */
    public static Stance fruit(MealCurve.Move move, double eaten, double side, Body body, double[] fist) {
        double raise = Math.max(0.0, Math.min(1.0, move.raise()));
        double[] shoulder = side > 0 ? body.right : body.left;
        double[] middle = body.at(MOUTH[0], MOUTH[1] - 3.4 + 2.4 * eaten + 0.4 * move.push(), MOUTH[2] - 1.0 + 0.5 * move.push(), 0.0);
        double[] hand = add(middle, grip(shoulder, middle, SIDE, new double[] {side * 0.70, -0.60, -0.45}), SIDE);
        double[] near = add(fist, new double[] {0.0, 1.0, -2.2});
        return new Stance(hand, raise, fist, 0.0, fist, mix(near, middle, raise), new double[] {0.0, 1.0, 0.0}, 0.0);
    }

    /** The two angles that turn a hanging arm of the model to a hand, around x and around y in radians. */
    public static double[] angles(double[] shoulder, double[] hand) {
        double[] way = unit(hand[0] - shoulder[0], hand[1] - shoulder[1], hand[2] - shoulder[2]);
        // In the model x and y run the other way
        return new double[] {-Math.acos(Math.max(-1.0, Math.min(1.0, -way[1]))), Math.atan2(way[0], -way[2])};
    }

    /** The hand of an arm of the model with these angles, the way back of angles(). */
    public static double[] hand(double[] shoulder, double x, double y, double z) {
        double down = Math.cos(x);
        double front = -Math.sin(x) * Math.cos(y);
        double wide = Math.sin(x) * Math.sin(y);
        double turned = wide * Math.cos(z) - down * Math.sin(z);
        double low = wide * Math.sin(z) + down * Math.cos(z);
        return add(shoulder, new double[] {-turned, -low, -front}, REACH);
    }
}
