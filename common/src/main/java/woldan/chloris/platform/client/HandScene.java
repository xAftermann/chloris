/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Draws own shapes and the arms of the player where the game draws the hand, in the words of every version.
 * In: the matrix, the light and the buffer the game has ready for the hand. Out: shapes of a Pen, an arm at any place.
 * INVARIANT: everything goes through the buffer of the hand, so shaders see it as a normal hand.
 * INVARIANT: clear() only while seeThrough() says so, shader packs draw the hand without blending.
 * INVARIANT: the arm is the one of the game with the skin and the sleeve of the player, only its place is another one.
 */
package woldan.chloris.platform.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.InputStream;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
//? if >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
//~ import net.minecraft.client.renderer.MultiBufferSource;
//? end
//? if >=1.21.11
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
//? else
//~ import net.minecraft.client.renderer.RenderType;
//~ import net.minecraft.resources.ResourceLocation;
//? end
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import woldan.chloris.Chloris;
import woldan.chloris.compat.Neighbors;

public final class HandScene {
    /** The way into the private method of the game that draws an arm. */
    public interface Arms {
        //? if >=1.21.9
        void chloris$arm(PoseStack matrix, SubmitNodeCollector out, int light, float equip, float swing, HumanoidArm arm);
        //? else
        //~ void chloris$arm(PoseStack matrix, MultiBufferSource out, int light, float equip, float swing, HumanoidArm arm);
        //? end
    }

    private final PoseStack matrix;
    private final int light;
    private final Arms arms;
    //? if >=1.21.9
    private final SubmitNodeCollector out;

    public HandScene(PoseStack matrix, SubmitNodeCollector out, int light, Arms arms) {
    //? else
    //~ private final MultiBufferSource out;
    //~
    //~ public HandScene(PoseStack matrix, MultiBufferSource out, int light, Arms arms) {
    //? end
        this.matrix = matrix;
        this.out = out;
        this.light = light;
        this.arms = arms;
    }

    //? if >=1.21.11
    private static final Identifier SHEET = Identifier.fromNamespaceAndPath(Chloris.ID, "textures/entity/" + "table" + ".png");

    private static RenderType sheet(boolean clear) {
        return clear ? RenderTypes.entityTranslucent(SHEET) : RenderTypes.entityCutout(SHEET);
    }
    //? else
    //~ private static final ResourceLocation SHEET = ResourceLocation.tryParse(Chloris.ID + ":textures/entity/" + "table" + ".png");
    //~
    //~ private static RenderType sheet(boolean clear) {
    //~     return clear ? RenderType.entityTranslucent(SHEET) : RenderType.entityCutout(SHEET);
    //~ }
    //? end

    /** Whether glass can be drawn as glass now. */
    public boolean seeThrough() {
        return !Neighbors.shaders();
    }

    /** Everything after this follows the hand when it changes its item (sink from 0 to 1) or hits (swing from 0 to 1). end() takes it back. */
    public void follow(double side, float sink, float swing) {
        matrix.pushPose();
        double root = Math.sqrt(swing) * Math.PI;
        matrix.translate(side * -0.30 * Math.sin(root), 0.15 * Math.sin(root * 2.0) - 0.70 * sink, -0.15 * Math.sin(swing * Math.PI));
    }

    public void end() {
        matrix.popPose();
    }

    public void draw(Consumer<Pen> drawing) {
        //? if >=1.21.9
        out.submitCustomGeometry(matrix, sheet(false), (at, consumer) -> drawing.accept(new Pen(at, consumer, light)));
        //? else
        //~ drawing.accept(new Pen(matrix.last(), out.getBuffer(sheet(false)), light));
        //? end
    }

    /** Glass that shows what was drawn before it, so it comes last. */
    public void clear(Consumer<Pen> drawing) {
        //? if >=1.21.9
        out.order(1).submitCustomGeometry(matrix, sheet(true), (at, consumer) -> drawing.accept(new Pen(at, consumer, light).front()));
        //? else
        //~ drawing.accept(new Pen(matrix.last(), out.getBuffer(sheet(true)), light).front());
        //? end
    }

    /** An arm that comes from shoulder and ends in hand, both in blocks from the eye. */
    public void arm(boolean right, Vector3f shoulder, Vector3f hand) {
        float side = right ? 1.0F : -1.0F;
        matrix.pushPose();
        matrix.translate(hand.x, hand.y, hand.z);
        matrix.mulPose(new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(hand).sub(shoulder).normalize()));
        // A little slimmer than the real arm, which would hide the plate from so near
        matrix.scale(0.62F, 0.85F, 0.62F);
        // The middle of the palm in the model of the arm, which hangs down along y and leans a little
        matrix.mulPose(Axis.YP.rotationDegrees(side * 200.0F));
        matrix.translate(side * 0.44F, -0.70F, 0.0F);
        // The game moves an empty hand to its corner first. These are the same steps backwards
        matrix.translate(side * -5.6F, 0.0F, 0.0F);
        matrix.mulPose(Axis.YP.rotationDegrees(side * 135.0F));
        matrix.mulPose(Axis.XP.rotationDegrees(-200.0F));
        matrix.mulPose(Axis.ZP.rotationDegrees(side * -120.0F));
        matrix.translate(side, -3.6F, -3.5F);
        matrix.mulPose(Axis.YP.rotationDegrees(side * -45.0F));
        matrix.translate(side * -0.64000005F, 0.6F, 0.71999997F);
        arms.chloris$arm(matrix, out, light, 0.0F, 0.0F, right ? HumanoidArm.RIGHT : HumanoidArm.LEFT);
        matrix.popPose();
    }

    /** The picture of an item as 16x16 colors with alpha in front, null when there is none under the usual name. */
    public static int[] picture(String namespace, String path) {
        //? if >=1.21.11
        var place = Identifier.tryParse(namespace + ":textures/item/" + path + ".png");
        //? else
        //~ var place = ResourceLocation.tryParse(namespace + ":textures/item/" + path + ".png");
        //? end
        var file = place == null ? null : Minecraft.getInstance().getResourceManager().getResource(place).orElse(null);
        if (file == null) {
            return null;
        }
        try (InputStream in = file.open(); NativeImage image = NativeImage.read(in)) {
            // Moving pictures have their frames below each other, the first one is enough
            int wide = Math.min(image.getWidth(), image.getHeight());
            int[] colors = new int[256];
            for (int i = 0; i < 256; i++) {
                int x = Math.min(wide - 1, (int) ((i % 16 + 0.5) * wide / 16));
                int y = Math.min(wide - 1, (int) ((i / 16 + 0.5) * wide / 16));
                //? if >=1.21.2
                colors[i] = image.getPixel(x, y);
                //? else
                //~ int c = image.getPixelRGBA(x, y);
                //~ colors[i] = c & 0xFF00FF00 | (c & 255) << 16 | c >> 16 & 255;
                //? end
            }
            return colors;
        } catch (java.io.IOException broken) {
            return null;
        }
    }
}
