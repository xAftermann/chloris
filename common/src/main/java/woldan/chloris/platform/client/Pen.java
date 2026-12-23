/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Draws small boxes and planes with a 16x16 picture, for bodies too tiny for a model of the game.
 * In: a pose and a vertex consumer of the game, then sizes in sixteenths of a block. Out: vertices.
 * INVARIANT: keeps its own matrices. Since 1.21.9 the game draws later and only hands over a copy of the pose.
 * INVARIANT: corners run against the clock when seen from outside, the game leaves out the other side.
 * INVARIANT: client only.
 */
package woldan.chloris.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class Pen {
    private final VertexConsumer out;
    private final Deque<Matrix4f> kept = new ArrayDeque<>();
    private Matrix4f at;
    private int light;
    private int color = -1;

    Pen(PoseStack.Pose pose, VertexConsumer out, int light) {
        this.out = out;
        this.light = light;
        this.at = new Matrix4f(pose.pose());
    }

    public Pen light(int light) {
        this.light = light;
        return this;
    }

    /** Tints everything from here on, 0xRRGGBB. */
    public Pen color(int rgb) {
        this.color = rgb;
        return this;
    }

    /** Adds a movement that was put together elsewhere. */
    public Pen apply(Matrix4f movement) {
        at.mul(movement);
        return this;
    }

    public Pen keep() {
        kept.push(new Matrix4f(at));
        return this;
    }

    public Pen back() {
        at = kept.pop();
        return this;
    }

    /** In blocks. */
    public Pen move(double x, double y, double z) {
        at.translate((float) x, (float) y, (float) z);
        return this;
    }

    public Pen scale(double size) {
        at.scale((float) size);
        return this;
    }

    /** In degrees around one axis. */
    public Pen turn(char axis, double angle) {
        float turn = (float) Math.toRadians(angle);
        switch (axis) {
            case 'x' -> at.rotateX(turn);
            case 'y' -> at.rotateY(turn);
            default -> at.rotateZ(turn);
        }
        return this;
    }

    /** A flat sheet seen from above and below. u and v are pixels, the first pair lies at x0 and z0. */
    public Pen sheet(double x0, double z0, double x1, double z1, double y, double u0, double v0, double u1, double v1) {
        double[] places = {x0, y, z0, x0, y, z1, x1, y, z1, x1, y, z0};
        double[] uv = {u0, v0, u0, v1, u1, v1, u1, v0};
        return quad(places, uv, 0, 1, 0, true).quad(places, uv, 0, -1, 0, true);
    }

    /** A sheet whose picture is turned by quarters. */
    public Pen turned(double x0, double z0, double x1, double z1, double y, int quarter) {
        double[] uv = {0, 0, 0, 16, 16, 16, 16, 0};
        double[] turned = new double[8];
        for (int i = 0; i < 8; i++) {
            turned[i] = uv[(i + quarter * 2) % 8];
        }
        return quad(new double[] {x0, y, z0, x0, y, z1, x1, y, z1, x1, y, z0}, turned, 0, 1, 0, true);
    }

    /** A box whose sides all start at the same pixel, x and z along u and y along v. */
    public Pen box(double x0, double y0, double z0, double x1, double y1, double z1, double u, double v) {
        double w = x1 - x0;
        double h = y1 - y0;
        double d = z1 - z0;
        double[] side = {u, v + h, u + d, v + h, u + d, v, u, v};
        double[] end = {u, v + h, u + w, v + h, u + w, v, u, v};
        double[] top = {u, v, u + d, v, u + d, v + w, u, v + w};
        quad(new double[] {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, side, -1, 0, 0, false);
        quad(new double[] {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, side, 1, 0, 0, false);
        quad(new double[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, end, 0, 0, -1, false);
        quad(new double[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, end, 0, 0, 1, false);
        quad(new double[] {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, top, 0, 1, 0, false);
        return quad(new double[] {x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0}, top, 0, -1, 0, false);
    }

    /** One face in the color of the pen: d, u, n, s, w or e for down, up, north, south, west and east. */
    public Pen face(char side, double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] uv = {4, 12, 12, 12, 12, 4, 4, 4};
        return switch (side) {
            case 'u' -> quad(new double[] {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, uv, 0, 1, 0, false);
            case 'd' -> quad(new double[] {x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0}, uv, 0, -1, 0, false);
            case 'n' -> quad(new double[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, uv, 0, 0, -1, false);
            case 's' -> quad(new double[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, uv, 0, 0, 1, false);
            case 'w' -> quad(new double[] {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, uv, -1, 0, 0, false);
            default -> quad(new double[] {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, uv, 1, 0, 0, false);
        };
    }

    /** A box in the color of the pen. */
    public Pen block(double x0, double y0, double z0, double x1, double y1, double z1) {
        for (char side : new char[] {'u', 'd', 'n', 's', 'w', 'e'}) {
            face(side, x0, y0, z0, x1, y1, z1);
        }
        return this;
    }

    /** Seen from the side of the normal only. A sheet takes its light from the sky however it is turned, wings would flicker otherwise. */
    private Pen quad(double[] places, double[] uv, float nx, float ny, float nz, boolean sheet) {
        Vector3f normal = sheet ? new Vector3f(0.0F, 1.0F, 0.0F) : at.transformDirection(nx, ny, nz, new Vector3f()).normalize();
        Vector3f one = new Vector3f((float) (places[3] - places[0]), (float) (places[4] - places[1]), (float) (places[5] - places[2]));
        Vector3f two = new Vector3f((float) (places[6] - places[3]), (float) (places[7] - places[4]), (float) (places[8] - places[5]));
        boolean around = one.cross(two).dot(nx, ny, nz) < 0.0F;
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        for (int corner = 0; corner < 4; corner++) {
            int i = around ? 3 - corner : corner;
            Vector3f p = at.transformPosition((float) (places[i * 3] / 16.0), (float) (places[i * 3 + 1] / 16.0),
                    (float) (places[i * 3 + 2] / 16.0), new Vector3f());
            float u = (float) (uv[i * 2] / 16.0);
            float v = (float) (uv[i * 2 + 1] / 16.0);
            //? if >=1.21
            out.addVertex(p.x, p.y, p.z).setColor(r, g, b, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(normal.x, normal.y, normal.z);
            //? else
            //~ out.vertex(p.x, p.y, p.z).color(r, g, b, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
            //~         .uv2(light).normal(normal.x, normal.y, normal.z).endVertex();
            //? end
        }
        return this;
    }
}
