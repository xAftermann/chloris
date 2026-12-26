/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A solid drawing that is made once and stamped many times: plates, glasses, cutlery and food.
 * In: the calls of a Maker, all sizes in sixteenths of a block. Out: corners in one row of numbers, platform/client/Pen sends them to the game.
 * INVARIANT: knows nothing of the game, so every shape can be tested and looked at without it.
 * INVARIANT: corners run against the clock when seen from outside, the game leaves out the other side.
 * INVARIANT: the outline of a round shape (radius and height in turn) starts at the brim, wall() is seen from outside, hollow() from inside or above.
 */
package woldan.chloris.core;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.function.DoubleUnaryOperator;

public final class Mesh {
    /** x, y and z in blocks, u and v from 0 to 1, then the direction the surface looks to. */
    public static final int NUMBERS = 8;
    public static final Mesh NOTHING = new Mesh(new float[0], new int[0]);
    public final float[] at;
    /** One color for every corner, 0xAARRGGBB. */
    public final int[] color;

    private Mesh(float[] at, int[] color) {
        this.at = at;
        this.color = color;
    }

    public int faces() {
        return color.length / 4;
    }

    /** Puts shapes together. Moves, turns and sizes work like those of a Pen and hold until back(). */
    public static final class Maker {
        /** Pixels of a tile for one unit on boxes, beams and tubes. */
        private static final double FINE = 4.0;
        /** Keeps the picture beside a tile out, numbers are never quite exact. */
        private static final double INSET = 0.02;
        /** How far the inside of food looks up. */
        private static final double LIFT = 0.9;
        private float[] at = new float[256 * NUMBERS];
        private int[] color = new int[256];
        private int corners;
        /** Three rows of four, where a point of the current place ends up. */
        private double[] place = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        private final Deque<double[]> kept = new ArrayDeque<>();
        private int tint = 0xFFFFFFFF;
        private Dye dye;
        private DoubleUnaryOperator bend = angle -> 1.0;

        /** The color of a round shape at an angle and a height. */
        public interface Dye {
            int at(double angle, double high);
        }

        public Mesh done() {
            return new Mesh(Arrays.copyOf(at, corners * NUMBERS), Arrays.copyOf(color, corners));
        }

        // ------------------------------------------------------------ place and color

        public Maker keep() {
            kept.push(place.clone());
            return this;
        }

        public Maker back() {
            place = kept.pop();
            return this;
        }

        public Maker move(double x, double y, double z) {
            for (int row = 0; row < 12; row += 4) {
                place[row + 3] += place[row] * x + place[row + 1] * y + place[row + 2] * z;
            }
            return this;
        }

        public Maker scale(double x, double y, double z) {
            for (int row = 0; row < 12; row += 4) {
                place[row] *= x;
                place[row + 1] *= y;
                place[row + 2] *= z;
            }
            return this;
        }

        public Maker scale(double size) {
            return scale(size, size, size);
        }

        /** In degrees around one axis. */
        public Maker turn(char axis, double angle) {
            double s = Math.sin(Math.toRadians(angle));
            double c = Math.cos(Math.toRadians(angle));
            int one = axis == 'x' ? 1 : axis == 'y' ? 2 : 0;
            int two = axis == 'x' ? 2 : axis == 'y' ? 0 : 1;
            for (int row = 0; row < 12; row += 4) {
                double a = place[row + one];
                double b = place[row + two];
                place[row + one] = a * c + b * s;
                place[row + two] = b * c - a * s;
            }
            return this;
        }

        /** The color everything gets from here on, 0xRRGGBB. The picture of the tile is multiplied with it. */
        public Maker tint(int rgb) {
            tint = 0xFF000000 | rgb;
            dye = null;
            return this;
        }

        /** Round shapes take their color from here until the next tint. */
        public Maker dye(Dye dye) {
            this.dye = dye;
            return this;
        }

        /** How far round shapes stand out at an angle in degrees, 1 is their own radius. Holds until even(). */
        public Maker bend(DoubleUnaryOperator bend) {
            this.bend = bend;
            return this;
        }

        public Maker even() {
            return bend(angle -> 1.0);
        }

        // ------------------------------------------------------------ faces

        /** Four corners against the clock. p in units, uv in pixels of the tile, n a direction per corner or null, shade a brightness per corner or null. */
        public Maker quad(Tile tile, double[] p, double[] uv, double[] n, double[] shade) {
            return paint(tile, p, uv, n, colors(shade));
        }

        private int[] colors(double[] shade) {
            int[] four = new int[4];
            for (int i = 0; i < 4; i++) {
                four[i] = shade == null || shade[i] == 1.0 ? tint : Tone.shade(tint, shade[i]);
            }
            return four;
        }

        /** The same with an own color for every corner. */
        public Maker paint(Tile tile, double[] p, double[] uv, double[] n, int[] colors) {
            if (corners * NUMBERS + 4 * NUMBERS > at.length) {
                at = Arrays.copyOf(at, at.length * 2);
                color = Arrays.copyOf(color, color.length * 2);
            }
            double[] normal = n;
            if (n == null) {
                // From both diagonals, so a face with two corners in one place still has a direction
                double ax = p[6] - p[0];
                double ay = p[7] - p[1];
                double az = p[8] - p[2];
                double bx = p[9] - p[3];
                double by = p[10] - p[4];
                double bz = p[11] - p[5];
                normal = new double[] {ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx};
            }
            double a = place[0];
            double b = place[1];
            double c = place[2];
            double d = place[4];
            double e = place[5];
            double f = place[6];
            double g = place[8];
            double h = place[9];
            double i = place[10];
            // Directions turn with the cofactors, so they stay right in stretched shapes
            double[] turn = {e * i - f * h, f * g - d * i, d * h - e * g, c * h - b * i, a * i - c * g, b * g - a * h, b * f - c * e, c * d - a * f, a * e - b * d};
            boolean mirrored = a * turn[0] + b * turn[1] + c * turn[2] < 0.0;
            double midU = (uv[0] + uv[2] + uv[4] + uv[6]) / 4.0;
            double midV = (uv[1] + uv[3] + uv[5] + uv[7]) / 4.0;
            for (int k = 0; k < 4; k++) {
                int from = mirrored ? 3 - k : k;
                int to = corners * NUMBERS;
                double x = p[from * 3];
                double y = p[from * 3 + 1];
                double z = p[from * 3 + 2];
                at[to] = (float) ((a * x + b * y + c * z + place[3]) / 16.0);
                at[to + 1] = (float) ((d * x + e * y + f * z + place[7]) / 16.0);
                at[to + 2] = (float) ((g * x + h * y + i * z + place[11]) / 16.0);
                double u = uv[from * 2];
                double v = uv[from * 2 + 1];
                at[to + 3] = (float) ((tile.x + u + Math.signum(midU - u) * INSET) / Tile.SHEET);
                at[to + 4] = (float) ((tile.y + v + Math.signum(midV - v) * INSET) / Tile.SHEET);
                int own = normal.length == 3 ? 0 : from * 3;
                double nx = turn[0] * normal[own] + turn[1] * normal[own + 1] + turn[2] * normal[own + 2];
                double ny = turn[3] * normal[own] + turn[4] * normal[own + 1] + turn[5] * normal[own + 2];
                double nz = turn[6] * normal[own] + turn[7] * normal[own + 1] + turn[8] * normal[own + 2];
                double far = (mirrored ? -1.0 : 1.0) * Math.max(1e-12, Math.sqrt(nx * nx + ny * ny + nz * nz));
                at[to + 5] = (float) (nx / far);
                at[to + 6] = (float) (ny / far);
                at[to + 7] = (float) (nz / far);
                color[corners++] = colors[from];
            }
            return this;
        }

        /** Everything of another drawing, at the current place. */
        public Maker add(Mesh mesh) {
            for (int face = 0; face < mesh.faces(); face++) {
                double[] p = new double[12];
                double[] uv = new double[8];
                double[] n = new double[12];
                for (int k = 0; k < 4; k++) {
                    int from = (face * 4 + k) * NUMBERS;
                    for (int j = 0; j < 3; j++) {
                        p[k * 3 + j] = mesh.at[from + j] * 16.0;
                        n[k * 3 + j] = mesh.at[from + 5 + j];
                    }
                    uv[k * 2] = mesh.at[from + 3] * Tile.SHEET;
                    uv[k * 2 + 1] = mesh.at[from + 4] * Tile.SHEET;
                }
                paint(Tile.ALL, p, uv, n, Arrays.copyOfRange(mesh.color, face * 4, face * 4 + 4));
            }
            return this;
        }

        // ------------------------------------------------------------ round shapes, 0 degrees look to the south, 90 to the east

        /** The outside of a round shape. repeats says how often the tile fits around it, shades holds a brightness for every point of the outline or null. */
        public Maker wall(Tile tile, int sides, int repeats, double[] shades, double... outline) {
            return round(tile, false, sides, repeats, 0.0, 360.0, shades, outline);
        }

        /** The inside of a round shape, or its top. */
        public Maker hollow(Tile tile, int sides, int repeats, double[] shades, double... outline) {
            return round(tile, true, sides, repeats, 0.0, 360.0, shades, outline);
        }

        /** Only the part between two angles. sides and repeats still count for the whole circle, so the picture stays where it is. */
        public Maker round(Tile tile, boolean inside, int sides, int repeats, double from, double to, double[] shades, double... outline) {
            int points = outline.length / 2;
            double[] down = new double[points];
            double[] outR = new double[points - 1];
            double[] outY = new double[points - 1];
            for (int i = 1; i < points; i++) {
                double dr = outline[i * 2] - outline[i * 2 - 2];
                double dy = outline[i * 2 + 1] - outline[i * 2 - 1];
                double far = Math.max(1e-9, Math.hypot(dr, dy));
                down[i] = down[i - 1] + far;
                outR[i - 1] = (inside ? dy : -dy) / far;
                outY[i - 1] = (inside ? -dr : dr) / far;
            }
            double widest = 0.0;
            for (int i = 0; i < points; i++) {
                widest = Math.max(widest, outline[i * 2]);
            }
            double tall = tile.h / down[points - 1];
            double dense = tile.loose ? Math.min(tall, repeats * tile.w / (2.0 * Math.PI * widest)) : tall;
            double step = 360.0 / sides;
            for (double angle = from; angle < to - 1e-6; ) {
                double next = Math.min(to, (Math.floor(angle / step + 1e-6) + 1.0) * step);
                double wide = (double) repeats * tile.w / 360.0;
                double first = angle * wide;
                double u0 = first - Math.floor(first / tile.w + 1e-6) * tile.w;
                double u1 = u0 + (next - angle) * wide;
                double s0 = Math.sin(Math.toRadians(angle));
                double c0 = Math.cos(Math.toRadians(angle));
                double s1 = Math.sin(Math.toRadians(next));
                double c1 = Math.cos(Math.toRadians(next));
                double b0 = bend.applyAsDouble(angle);
                double b1 = bend.applyAsDouble(next);
                for (int i = 1; i < points; i++) {
                    double[] top = soft(outR, outY, i - 1, i - 2);
                    double[] low = soft(outR, outY, i - 1, i);
                    double r0 = outline[i * 2 - 2];
                    double y0 = outline[i * 2 - 1];
                    double r1 = outline[i * 2];
                    double y1 = outline[i * 2 + 1];
                    double v0 = down[i - 1] * dense;
                    double v1 = down[i] * dense;
                    double[] p = {r0 * b0 * s0, y0, r0 * b0 * c0, r1 * b0 * s0, y1, r1 * b0 * c0, r1 * b1 * s1, y1, r1 * b1 * c1, r0 * b1 * s1, y0, r0 * b1 * c1};
                    double[] uv = {u0, v0, u0, v1, u1, v1, u1, v0};
                    double[] n = {top[0] * s0, top[1], top[0] * c0, low[0] * s0, low[1], low[0] * c0, low[0] * s1, low[1], low[0] * c1, top[0] * s1, top[1], top[0] * c1};
                    int[] colors = colors(shades == null ? null : new double[] {shades[i - 1], shades[i], shades[i], shades[i - 1]});
                    if (dye != null) {
                        colors = new int[] {dye.at(angle, y0), dye.at(angle, y1), dye.at(next, y1), dye.at(next, y0)};
                    }
                    if (inside) {
                        swap(p, 3);
                        swap(uv, 2);
                        swap(n, 3);
                        int kept = colors[1];
                        colors[1] = colors[3];
                        colors[3] = kept;
                    }
                    paint(tile, p, uv, n, colors);
                }
                angle = next;
            }
            return this;
        }

        /** Changes the second and the last corner, the face then looks the other way. */
        private static void swap(double[] row, int size) {
            for (int i = 0; i < size; i++) {
                double kept = row[size + i];
                row[size + i] = row[3 * size + i];
                row[3 * size + i] = kept;
            }
        }

        /** The direction where two parts of an outline meet. Gentle bends are smooth, sharp ones stay an edge. */
        private static double[] soft(double[] outR, double[] outY, int own, int other) {
            if (other < 0 || other >= outR.length || outR[own] * outR[other] + outY[own] * outY[other] < 0.6) {
                return new double[] {outR[own], outY[own]};
            }
            double r = outR[own] + outR[other];
            double y = outY[own] + outY[other];
            double far = Math.hypot(r, y);
            return new double[] {r / far, y / far};
        }

        /** A flat circle with the tile seen from above. */
        public Maker disc(Tile tile, int sides, double radius, double y, boolean up) {
            return disc(tile, sides, 0.0, 360.0, radius, y, up);
        }

        /** A slice of it. */
        public Maker disc(Tile tile, int sides, double from, double to, double radius, double y, boolean up) {
            double step = 360.0 / sides;
            double share = tile.loose ? Math.min(1.0, 2.0 * radius * FINE / tile.w) : 1.0;
            for (double angle = from; angle < to - 1e-6; ) {
                double[] turn = new double[3];
                turn[0] = angle;
                turn[1] = Math.min(to, (Math.floor(angle / step + 1e-6) + 1.0) * step);
                turn[2] = Math.min(to, turn[1] + step);
                double[] p = new double[12];
                double[] uv = new double[8];
                p[1] = y;
                uv[0] = tile.w / 2.0;
                uv[1] = tile.h / 2.0;
                for (int i = 0; i < 3; i++) {
                    int slot = up ? i + 1 : 3 - i;
                    double r = bend.applyAsDouble(turn[i]);
                    double s = Math.sin(Math.toRadians(turn[i])) * r;
                    double c = Math.cos(Math.toRadians(turn[i])) * r;
                    p[slot * 3] = radius * s;
                    p[slot * 3 + 1] = y;
                    p[slot * 3 + 2] = radius * c;
                    uv[slot * 2] = (1.0 + share * Math.max(-1.0, Math.min(1.0, s))) * tile.w / 2.0;
                    uv[slot * 2 + 1] = (1.0 + share * Math.max(-1.0, Math.min(1.0, c))) * tile.h / 2.0;
                }
                quad(tile, p, uv, new double[] {0.0, up ? 1.0 : -1.0, 0.0}, null);
                angle = turn[2];
            }
            return this;
        }

        /** The flat side where a round shape was cut at an angle. first is the side where what is left begins, the other one where it ends. */
        public Maker cut(Tile tile, double angle, boolean first, double... outline) {
            double b = bend.applyAsDouble(angle);
            double s = Math.sin(Math.toRadians(angle)) * b;
            double c = Math.cos(Math.toRadians(angle)) * b;
            double widest = 0.0;
            for (int i = 0; i < outline.length; i += 2) {
                widest = Math.max(widest, outline[i]);
            }
            double above = outline[1];
            double high = Math.max(1e-6, above - outline[outline.length - 1]);
            double across = tile.loose ? Math.min(FINE, tile.w / widest) : tile.w / widest;
            double down = tile.loose ? Math.min(FINE, tile.h / high) : tile.h / high;
            for (int i = 2; i < outline.length; i += 2) {
                double r0 = outline[i - 2];
                double y0 = outline[i - 1];
                double r1 = outline[i];
                double y1 = outline[i + 1];
                if (y0 - y1 < 1e-6) {
                    continue;
                }
                double[] p = {0, y0, 0, 0, y1, 0, r1 * s, y1, r1 * c, r0 * s, y0, r0 * c};
                double[] uv = {0, (above - y0) * down, 0, (above - y1) * down, r1 * across, (above - y1) * down, r0 * across, (above - y0) * down};
                if (!first) {
                    swap(p, 3);
                    swap(uv, 2);
                }
                // The inside of food lets light through, so it is lit as if it looked a little to the sky
                double way = first ? -1.0 : 1.0;
                quad(tile, p, uv, new double[] {way * c, LIFT * b, -way * s}, null);
            }
            return this;
        }

        /** A ball around the current place, scale() makes an egg of it. */
        public Maker ball(Tile tile, int sides, int rows, double radius) {
            double[] outline = new double[rows * 2 + 2];
            for (int i = 0; i <= rows; i++) {
                double angle = Math.PI * i / rows;
                outline[i * 2] = i == 0 || i == rows ? 0.0 : radius * Math.sin(angle);
                outline[i * 2 + 1] = radius * Math.cos(angle);
            }
            return wall(tile, sides, 1, null, outline);
        }

        // ------------------------------------------------------------ soft surfaces

        /** Back and forth over a picture, so it never ends and has no seam. */
        private static double fold(double value, int size) {
            double part = Math.abs(value) % (2.0 * size);
            return part > size ? 2.0 * size - part : part;
        }

        /**
         * A soft surface over a net of wide by high cells. p holds x, y and z of all (wide + 1) * (high + 1) corners row by row. Cells that are
         * not there leave a cut face down to floor, which is seen where the ones beside them still stand. around joins the last column with the first one,
         * both swells the same shape to the other side of floor. colors and inner belong to the cells, inner may be null.
         */
        public Maker net(Tile top, Tile side, int wide, int high, boolean around, boolean both, double floor, double[] p, boolean[] there, int[] colors, int[] inner) {
            int row = wide + 1;
            double[] n = new double[p.length];
            for (int j = 0; j <= high; j++) {
                for (int i = 0; i <= wide; i++) {
                    int left = j * row + (i > 0 ? i - 1 : around ? wide - 1 : 0);
                    int right = j * row + (i < wide ? i + 1 : around ? 1 : wide);
                    int back = Math.max(0, j - 1) * row + i;
                    int front = Math.min(high, j + 1) * row + i;
                    double[] a = new double[3];
                    double[] b = new double[3];
                    for (int k = 0; k < 3; k++) {
                        a[k] = p[right * 3 + k] - p[left * 3 + k];
                        b[k] = p[front * 3 + k] - p[back * 3 + k];
                    }
                    double[] up = cross(b, a);
                    if (Math.abs(up[0]) + Math.abs(up[1]) + Math.abs(up[2]) < 1e-9) {
                        up = new double[] {0, 1, 0};
                    }
                    System.arraycopy(unit(up), 0, n, (j * row + i) * 3, 3);
                }
            }
            for (int j = 0; j < high; j++) {
                for (int i = 0; i < wide; i++) {
                    int cell = j * wide + i;
                    if (!there[cell]) {
                        continue;
                    }
                    int[] four = {j * row + i, (j + 1) * row + i, (j + 1) * row + i + 1, j * row + i + 1};
                    double[] q = new double[12];
                    double[] uv = new double[8];
                    double[] m = new double[12];
                    for (int k = 0; k < 4; k++) {
                        System.arraycopy(p, four[k] * 3, q, k * 3, 3);
                        System.arraycopy(n, four[k] * 3, m, k * 3, 3);
                        uv[k * 2] = fold(q[k * 3] * FINE + 0.5 * top.w, top.w);
                        // On a slope the picture runs down with it
                        uv[k * 2 + 1] = fold((q[k * 3 + 2] - (q[k * 3 + 1] - q[1]) * 0.8) * FINE + 0.5 * top.h, top.h);
                    }
                    int[] own = {colors[cell], colors[cell], colors[cell], colors[cell]};
                    paint(top, q, uv, m, own);
                    if (both) {
                        double[] low = q.clone();
                        double[] down = m.clone();
                        for (int k = 0; k < 4; k++) {
                            low[k * 3 + 1] = 2.0 * floor - q[k * 3 + 1];
                            down[k * 3 + 1] = -m[k * 3 + 1];
                        }
                        swap(low, 3);
                        swap(down, 3);
                        double[] turned = uv.clone();
                        swap(turned, 2);
                        paint(top, low, turned, down, own);
                    }
                    int flesh = inner == null ? colors[cell] : inner[cell];
                    for (int k = 0; k < 4; k++) {
                        // West, south, east and north in turn
                        int a = i + (k == 0 ? -1 : k == 2 ? 1 : 0);
                        int b = j + (k == 1 ? 1 : k == 3 ? -1 : 0);
                        a = around ? Math.floorMod(a, wide) : a;
                        if (a >= 0 && b >= 0 && a < wide && b < high && there[b * wide + a]) {
                            continue;
                        }
                        int c = k * 3;
                        int d = (k + 1) % 4 * 3;
                        double yc = q[c + 1];
                        double yd = q[d + 1];
                        if (Math.max(yc, yd) - floor < 1e-3) {
                            continue;
                        }
                        double lowC = both ? 2.0 * floor - yc : floor;
                        double lowD = both ? 2.0 * floor - yd : floor;
                        double start = k % 2 == 0 ? q[c + 2] : q[c];
                        double end = k % 2 == 0 ? q[d + 2] : q[d];
                        double u0 = fold(start * FINE, side.w);
                        double u1 = fold(end * FINE, side.w);
                        double tall = Math.min(FINE, side.h / Math.max(1e-6, Math.max(yc - lowC, yd - lowD)));
                        paint(side, new double[] {q[c], yc, q[c + 2], q[c], lowC, q[c + 2], q[d], lowD, q[d + 2], q[d], yd, q[d + 2]},
                                new double[] {u0, 0, u0, (yc - lowC) * tall, u1, (yd - lowD) * tall, u1, 0},
                                new double[] {(q[c + 2] - q[d + 2]), LIFT * 0.6 * Math.hypot(q[c] - q[d], q[c + 2] - q[d + 2]), q[d] - q[c]}, new int[] {flesh, flesh, flesh, flesh});
                    }
                }
            }
            return this;
        }

        // ------------------------------------------------------------ straight shapes

        private static double part(double length, int pixels) {
            return Math.min(pixels, length * FINE);
        }

        /** A block, every side shows the tile from its upper left corner on. */
        public Maker box(Tile tile, double x0, double y0, double z0, double x1, double y1, double z1) {
            return box(tile, tile, x0, y0, z0, x1, y1, z1);
        }

        public Maker box(Tile side, Tile top, double x0, double y0, double z0, double x1, double y1, double z1) {
            double w = x1 - x0;
            double h = y1 - y0;
            double d = z1 - z0;
            double[] front = {0, 0, 0, part(h, side.h), part(w, side.w), part(h, side.h), part(w, side.w), 0};
            double[] left = {0, 0, 0, part(h, side.h), part(d, side.w), part(h, side.h), part(d, side.w), 0};
            double[] above = {0, 0, 0, part(d, top.h), part(w, top.w), part(d, top.h), part(w, top.w), 0};
            quad(side, new double[] {x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, front, null, null);
            quad(side, new double[] {x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, front, null, null);
            quad(side, new double[] {x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, left, null, null);
            quad(side, new double[] {x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, left, null, null);
            quad(top, new double[] {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, above, null, null);
            return quad(top, new double[] {x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1}, above, null, null);
        }

        /** A flat piece with straight sides, x and z of its corners are given from above and against the clock. */
        public Maker slab(Tile face, Tile edge, double low, double high, double... corners) {
            int n = corners.length / 2;
            double x0 = 1e9;
            double x1 = -1e9;
            double z0 = 1e9;
            double z1 = -1e9;
            for (int i = 0; i < n; i++) {
                x0 = Math.min(x0, corners[i * 2]);
                x1 = Math.max(x1, corners[i * 2]);
                z0 = Math.min(z0, corners[i * 2 + 1]);
                z1 = Math.max(z1, corners[i * 2 + 1]);
            }
            for (int i = 1; i < n - 1; i += 2) {
                int[] four = {0, i, i + 1, Math.min(n - 1, i + 2)};
                for (boolean up : new boolean[] {true, false}) {
                    double[] p = new double[12];
                    double[] uv = new double[8];
                    for (int k = 0; k < 4; k++) {
                        int slot = up ? k : 3 - k;
                        double x = corners[four[k] * 2];
                        double z = corners[four[k] * 2 + 1];
                        p[slot * 3] = x;
                        p[slot * 3 + 1] = up ? high : low;
                        p[slot * 3 + 2] = z;
                        uv[slot * 2] = (x - x0) / (x1 - x0) * face.w;
                        uv[slot * 2 + 1] = (z - z0) / (z1 - z0) * face.h;
                    }
                    quad(face, p, uv, new double[] {0.0, up ? 1.0 : -1.0, 0.0}, null);
                }
            }
            for (int i = 0; i < n; i++) {
                int k = (i + 1) % n;
                double xa = corners[i * 2];
                double za = corners[i * 2 + 1];
                double xb = corners[k * 2];
                double zb = corners[k * 2 + 1];
                double wide = part(Math.hypot(xb - xa, zb - za), edge.w);
                quad(edge, new double[] {xa, high, za, xa, low, za, xb, low, zb, xb, high, zb}, new double[] {0, 0, 0, edge.h, wide, edge.h, wide, 0}, null, null);
            }
            return this;
        }

        /** A bar along z that may change its size: every station is x, y, z, half the width and half the height. */
        public Maker beam(Tile tile, double[]... stations) {
            for (int i = 0; i < stations.length; i++) {
                double[] b = stations[i];
                double[] ring = {b[0] - b[3], b[1] + b[4], b[2], b[0] - b[3], b[1] - b[4], b[2], b[0] + b[3], b[1] - b[4], b[2], b[0] + b[3], b[1] + b[4], b[2]};
                double across = part(2 * b[3], tile.w);
                double high = part(2 * b[4], tile.h);
                if (i == stations.length - 1) {
                    quad(tile, ring, new double[] {0, 0, 0, high, across, high, across, 0}, null, null);
                }
                if (i == 0) {
                    quad(tile, new double[] {ring[9], ring[10], ring[11], ring[6], ring[7], ring[8], ring[3], ring[4], ring[5], ring[0], ring[1], ring[2]},
                            new double[] {0, 0, 0, high, across, high, across, 0}, null, null);
                    continue;
                }
                double[] a = stations[i - 1];
                double[] old = {a[0] - a[3], a[1] + a[4], a[2], a[0] - a[3], a[1] - a[4], a[2], a[0] + a[3], a[1] - a[4], a[2], a[0] + a[3], a[1] + a[4], a[2]};
                double along = part(Math.hypot(b[2] - a[2], b[1] - a[1]), tile.h);
                for (int side = 0; side < 4; side++) {
                    int one = side * 3;
                    int two = (side + 1) % 4 * 3;
                    double wide = part(side % 2 == 0 ? 2 * b[4] : 2 * b[3], tile.w);
                    quad(tile, new double[] {old[one], old[one + 1], old[one + 2], old[two], old[two + 1], old[two + 2], ring[two], ring[two + 1], ring[two + 2],
                            ring[one], ring[one + 1], ring[one + 2]}, new double[] {0, 0, wide, 0, wide, along, 0, along}, null, null);
                }
            }
            return this;
        }

        /**
         * A round tube along points of x, y, z and radius. closed joins the last point with the first one, open ends stay open.
         * The tile runs along the tube, repeats says how often, its height goes once around it.
         */
        public Maker tube(Tile tile, int around, int repeats, boolean closed, double[]... points) {
            int n = points.length;
            int parts = closed ? n : n - 1;
            double[][] rings = new double[n][];
            double[][] looks = new double[n][];
            double[] up = {0, 1, 0};
            for (int i = 0; i < n; i++) {
                double[] a = points[closed ? (i + n - 1) % n : Math.max(0, i - 1)];
                double[] b = points[closed ? (i + 1) % n : Math.min(n - 1, i + 1)];
                double[] way = unit(new double[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]});
                double[] side = cross(way, up);
                if (Math.hypot(Math.hypot(side[0], side[1]), side[2]) < 1e-3) {
                    side = cross(way, new double[] {1, 0, 0});
                }
                side = unit(side);
                double[] high = cross(side, way);
                rings[i] = new double[(around + 1) * 3];
                looks[i] = new double[(around + 1) * 3];
                for (int k = 0; k <= around; k++) {
                    double s = Math.sin(2 * Math.PI * k / around);
                    double c = Math.cos(2 * Math.PI * k / around);
                    for (int j = 0; j < 3; j++) {
                        looks[i][k * 3 + j] = high[j] * c + side[j] * s;
                        rings[i][k * 3 + j] = points[i][j] + looks[i][k * 3 + j] * points[i][3];
                    }
                }
            }
            for (int i = 0; i < parts; i++) {
                double[] a = rings[i];
                double[] b = rings[(i + 1) % n];
                double[] na = looks[i];
                double[] nb = looks[(i + 1) % n];
                double wide = (double) repeats * tile.w / parts;
                // A part never runs over the edge of the tile
                double u0 = Math.min(tile.w - wide, i * wide - Math.floor(i * wide / tile.w + 1e-6) * tile.w);
                for (int k = 0; k < around; k++) {
                    int p = k * 3;
                    double v0 = (double) tile.h * k / around;
                    double v1 = (double) tile.h * (k + 1) / around;
                    quad(tile, new double[] {a[p], a[p + 1], a[p + 2], a[p + 3], a[p + 4], a[p + 5], b[p + 3], b[p + 4], b[p + 5], b[p], b[p + 1], b[p + 2]},
                            new double[] {u0, v0, u0, v1, u0 + wide, v1, u0 + wide, v0},
                            new double[] {na[p], na[p + 1], na[p + 2], na[p + 3], na[p + 4], na[p + 5], nb[p + 3], nb[p + 4], nb[p + 5], nb[p], nb[p + 1], nb[p + 2]}, null);
                }
            }
            return this;
        }

        private static double[] cross(double[] a, double[] b) {
            return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        }

        private static double[] unit(double[] a) {
            double far = Math.max(1e-9, Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]));
            return new double[] {a[0] / far, a[1] / far, a[2] / far};
        }
    }
}
