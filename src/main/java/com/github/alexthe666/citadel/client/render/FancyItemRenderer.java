package com.github.alexthe666.citadel.client.render;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.item.component.CustomRenderDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Random;
import java.util.function.Consumer;

/**
 * 26.4 replacement for the 1.21 BEWLR fancy-item branch: renders the stack carried by
 * {@link Citadel#CUSTOM_RENDER_DISPLAY} with the 1.21 shake/bob/spin/zoom/scale transforms.
 */
public class FancyItemRenderer implements SpecialModelRenderer<FancyItemRenderer.Args> {

    public record Args(ItemStack stack, ItemDisplayContext context, Level level, int seed) {
    }

    @Override
    public Args extractArgument(ItemStack stack) {
        return new Args(stack, ItemDisplayContext.NONE, Minecraft.getInstance().level, 0);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (float x : new float[]{-1.0F, 2.0F}) {
            for (float y : new float[]{-1.0F, 2.0F}) {
                for (float z : new float[]{-1.0F, 2.0F}) {
                    output.accept(new Vector3f(x, y, z));
                }
            }
        }
    }

    private static void renderSubItem(SubmitNodeCollector collector, PoseStack poseStack, ItemStack stack,
            ItemDisplayContext context, int light, int overlay, Level level, int seed) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
        state.submit(poseStack, collector, light, overlay, 0);
    }

    @Override
    public void submit(Args arg, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
            int overlayCoords, boolean hasFoil, int outlineColor) {
        if (arg == null || arg.stack() == null || arg.stack().isEmpty()) {
            return;
        }
        ItemStack stack = arg.stack();
        if (stack.getItem() != Citadel.FANCY_ITEM.get()) {
            return;
        }
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
        float ticksExisted = Util.getMillis() / 50F + partialTicks;
        Random random = new Random();
        boolean animateAnyways = false;
        CustomRenderDisplay display = stack.getOrDefault(Citadel.CUSTOM_RENDER_DISPLAY, CustomRenderDisplay.DEFAULT);
        if (!stack.has(Citadel.CUSTOM_RENDER_DISPLAY)) {
            animateAnyways = true;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5f, 0.5f);
        if (display.shake()) {
            poseStack.translate((random.nextFloat() - 0.5F) * 0.1F, (random.nextFloat() - 0.5F) * 0.1F, (random.nextFloat() - 0.5F) * 0.1F);
        }
        if (animateAnyways || display.bob()) {
            poseStack.translate(0, 0.05F + 0.1F * Mth.sin(0.3F * ticksExisted), 0);
        }
        if (display.spin()) {
            poseStack.rotate(Axis.YP.rotationDegrees(6 * ticksExisted));
        }
        if (animateAnyways || display.zoom()) {
            float scale = (float) (1F + 0.15F * (Math.sin(ticksExisted * 0.3F) + 1F));
            poseStack.scale(scale, scale, scale);
        }
        if (display.scale() != 1.0F) {
            float scale = display.scale();
            poseStack.scale(scale, scale, scale);
        }
        ItemStack inner = display.item().create();
        if (inner.getItem() == Citadel.FANCY_ITEM.get()) {
            // Rendering the fancy stack itself would re-enter this renderer; use the plain fallback stack.
            inner = CustomRenderDisplay.DEFAULT.item().create();
        }
        renderSubItem(collector, poseStack, inner, arg.context(), lightCoords, overlayCoords, arg.level(), arg.seed());
        poseStack.popPose();
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<FancyItemRenderer.Args> {
        public static final MapCodec<FancyItemRenderer.Unbaked> MAP_CODEC = MapCodec.unit(FancyItemRenderer.Unbaked::new);

        @Override
        public MapCodec<FancyItemRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public FancyItemRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new FancyItemRenderer();
        }
    }
}
