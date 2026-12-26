/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The renderer below all small creatures, with everything that changes between versions of the game.
 * In: picture, which looks at the entity and says what to draw. Out: that drawing on the screen.
 * INVARIANT: picture must copy what it needs, since 1.21.9 the drawing happens after the entity has moved on.
 * INVARIANT: client only, the loaders register the classes of client/ through ChlorisClient.renderers.
 */
package woldan.chloris.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import woldan.chloris.Chloris;
//? if >=1.21.2
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//? end
//? if >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.CameraRenderState;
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

//? if >=1.21.2
public abstract class SmallRenderer<T extends Entity> extends EntityRenderer<T, SmallRenderer.Look> {
//? else
//~ public abstract class SmallRenderer<T extends Entity> extends EntityRenderer<T> {
//? end
    private static final int FULL_LIGHT = 0xF000F0;

    protected SmallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    /** A texture below textures/entity, whether it shines in the dark, how to draw, and the glass that comes after it or null. */
    public record Picture(String texture, boolean shines, Consumer<Pen> drawing, Consumer<Pen> glass) {
        public Picture(String texture, boolean shines, Consumer<Pen> drawing) {
            this(texture, shines, drawing, null);
        }
    }

    /** What to draw now, null for nothing. partial is the time since the last tick, 0 to 1. */
    protected abstract Picture picture(T entity, float partial);

    //? if >=1.21.11
    private static RenderType sheet(String texture, boolean clear) {
        Identifier place = Identifier.fromNamespaceAndPath(Chloris.ID, "textures/entity/" + texture + ".png");
        return clear ? RenderTypes.entityTranslucent(place) : RenderTypes.entityCutout(place);
    }
    //? else
    //~ private static RenderType sheet(String texture, boolean clear) {
    //~     ResourceLocation place = ResourceLocation.tryParse(Chloris.ID + ":textures/entity/" + texture + ".png");
    //~     return clear ? RenderType.entityTranslucent(place) : RenderType.entityCutout(place);
    //~ }
    //? end

    //? if >=1.21.2
    /** The picture on its way from the entity to the screen. */
    public static final class Look extends EntityRenderState {
        private Picture picture;
    }

    @Override
    public Look createRenderState() {
        return new Look();
    }

    @Override
    public void extractRenderState(T entity, Look look, float partial) {
        super.extractRenderState(entity, look, partial);
        look.picture = picture(entity, partial);
    }
    //? end

    //? if >=1.21.9
    @Override
    public void submit(Look look, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        super.submit(look, pose, out, camera);
        Picture picture = look.picture;
        if (picture != null) {
            int light = picture.shines() ? FULL_LIGHT : look.lightCoords;
            out.submitCustomGeometry(pose, sheet(picture.texture(), false), (at, consumer) -> picture.drawing().accept(new Pen(at, consumer, light)));
            if (picture.glass() != null) {
                out.order(1).submitCustomGeometry(pose, sheet(picture.texture(), true), (at, consumer) -> picture.glass().accept(new Pen(at, consumer, light).front()));
            }
        }
    }
    //? elif >=1.21.2
    //~ @Override
    //~ public void render(Look look, PoseStack pose, MultiBufferSource out, int light) {
    //~     super.render(look, pose, out, light);
    //~     draw(look.picture, pose, out, light);
    //~ }
    //? else
    //~ @Override
    //~ public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource out, int light) {
    //~     super.render(entity, yaw, partial, pose, out, light);
    //~     draw(picture(entity, partial), pose, out, light);
    //~ }
    //~
    //~ @Override
    //~ public ResourceLocation getTextureLocation(T entity) {
    //~     return ResourceLocation.tryParse(Chloris.ID + ":textures/entity/fly.png");
    //~ }
    //? end

    //? if <1.21.9
    //~ private static void draw(Picture picture, PoseStack pose, MultiBufferSource out, int light) {
    //~     if (picture != null) {
    //~         int bright = picture.shines() ? FULL_LIGHT : light;
    //~         picture.drawing().accept(new Pen(pose.last(), out.getBuffer(sheet(picture.texture(), false)), bright));
    //~         if (picture.glass() != null) {
    //~             picture.glass().accept(new Pen(pose.last(), out.getBuffer(sheet(picture.texture(), true)), bright).front());
    //~         }
    //~     }
    //~ }
    //? end
}
