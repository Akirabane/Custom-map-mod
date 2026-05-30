package com.vikingmap.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vikingmap.map.MapDataHelper;
import com.vikingmap.registration.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

/**
 * Renders the Viking Map in hand like the vanilla filled map: two-handed (with both
 * arms) when held alone in the main hand, one-handed (on the proper arm) otherwise.
 * Reuses the live minimap texture, adds a parchment border and a center cursor.
 */
public class HandMapRenderer {

    private static final ResourceLocation FRAME =
        new ResourceLocation("vikingmap", "textures/gui/map_frame.png");
    private static final ResourceLocation CURSOR =
        new ResourceLocation("vikingmap", "textures/gui/player_arrow.png");
    private static final ResourceLocation MARKER =
        new ResourceLocation("vikingmap", "textures/gui/marker.png");

    // Rope-frame border thickness in map units (frame was 7px around a 102px map).
    private static final float FRAME_BORDER = 7F * 128F / MinimapRenderer.TEXTURE_SIZE;

    // Ephemeral markers are lost when the map leaves the hand.
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean holding = isMap(mc.player.getMainHandItem()) || isMap(mc.player.getOffhandItem());
        if (!holding && VikingMapClientData.currentMapId != null) {
            VikingMapClientData.clearMarkers();
        }
    }

    private static boolean isMap(ItemStack s) {
        // isPresent() guards against the registry being rolled back when connected to a
        // server that doesn't have this mod (avoids "Registry Object not present").
        return ModItems.VIKING_MAP.isPresent() && s.getItem() == ModItems.VIKING_MAP.get();
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ItemStack stack = event.getItemStack();
        if (!isMap(stack)) return;

        // Keep the map texture fresh every frame (no HUD overlay builds it anymore).
        String mapId = MapDataHelper.getMapId(stack);
        if (mapId != null) VikingMapClientData.checkMapChanged(mapId);
        MinimapRenderer.updateTexture(mc, player, stack);

        if (VikingMapClientData.minimapTextureLocation == null) return; // not built yet

        event.setCanceled(true);

        PoseStack pose = event.getPoseStack();
        MultiBufferSource buf = event.getMultiBufferSource();
        int light = event.getPackedLight();
        float partial = event.getPartialTick();
        float swing = event.getSwingProgress();
        float equip = event.getEquipProgress();
        float pitch = player.getViewXRot(partial);

        InteractionHand hand = event.getHand();
        HumanoidArm arm = (hand == InteractionHand.MAIN_HAND)
            ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean twoHanded = (hand == InteractionHand.MAIN_HAND) && player.getOffhandItem().isEmpty();

        pose.pushPose();
        if (twoHanded) {
            renderTwoHanded(mc, player, pose, buf, light, pitch, equip, swing);
        } else {
            renderOneHanded(mc, player, pose, buf, light, equip, arm, swing);
        }
        pose.popPose();
    }

    private void renderTwoHanded(Minecraft mc, LocalPlayer player, PoseStack pose,
                                 MultiBufferSource buf, int light,
                                 float pitch, float equip, float swing) {
        float f1 = -0.2F * Mth.sin(swing * (float) Math.PI);
        float fSqrt = Mth.sqrt(swing);
        float f2 = -0.4F * Mth.sin(fSqrt * (float) Math.PI);
        pose.translate(0.0F, -f1 / 2.0F, f2);

        float tilt = calculateMapTilt(pitch);
        pose.translate(0.0F, 0.04F + equip * -1.2F + tilt * -0.5F, -0.72F);
        pose.mulPose(Axis.XP.rotationDegrees(tilt * -85.0F));

        if (!player.isInvisible()) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            renderMapHand(mc, player, pose, buf, light, HumanoidArm.RIGHT);
            renderMapHand(mc, player, pose, buf, light, HumanoidArm.LEFT);
            pose.popPose();
        }

        // Two-handed map enlarged vs vanilla (0.38) to fill the view.
        drawMapContent(player, pose, buf, light, 0.60F);
    }

    private void renderOneHanded(Minecraft mc, LocalPlayer player, PoseStack pose,
                                 MultiBufferSource buf, int light,
                                 float equip, HumanoidArm arm, float swing) {
        float f = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.translate(f * 0.125F, -0.125F, 0.0F);

        if (!player.isInvisible()) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(f * 10.0F));
            renderPlayerArm(mc, player, pose, buf, light, equip, swing, arm);
            pose.popPose();
        }

        pose.pushPose();
        pose.translate(f * 0.51F, -0.08F + equip * -1.2F, -0.75F);
        float f1 = Mth.sqrt(swing);
        float f2 = Mth.sin(f1 * (float) Math.PI);
        float f3 = -0.5F * f2;
        float f4 = 0.4F * Mth.sin(f1 * ((float) Math.PI * 2F));
        float f5 = -0.3F * Mth.sin(swing * (float) Math.PI);
        pose.translate(f * f3, f4 - 0.3F * f2, f5);
        pose.mulPose(Axis.XP.rotationDegrees(f2 * -45.0F));
        pose.mulPose(Axis.YP.rotationDegrees(f * f2 * -30.0F));

        // One-handed (offhand) keeps exact vanilla scale.
        drawMapContent(player, pose, buf, light, 0.38F);
        pose.popPose();
    }

    private void renderMapHand(Minecraft mc, LocalPlayer player, PoseStack pose,
                               MultiBufferSource buf, int light, HumanoidArm side) {
        pose.pushPose();
        float f = side == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.mulPose(Axis.YP.rotationDegrees(92.0F));
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(f * -41.0F));
        pose.translate(f * 0.3F, -1.1F, 0.45F);
        PlayerRenderer pr = getPlayerRenderer(mc, player);
        if (side == HumanoidArm.RIGHT) pr.renderRightHand(pose, buf, light, player);
        else pr.renderLeftHand(pose, buf, light, player);
        pose.popPose();
    }

    private void renderPlayerArm(Minecraft mc, LocalPlayer player, PoseStack pose,
                                 MultiBufferSource buf, int light,
                                 float equip, float swing, HumanoidArm side) {
        boolean right = side != HumanoidArm.LEFT;
        float f = right ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swing);
        float f2 = -0.3F * Mth.sin(f1 * (float) Math.PI);
        float f3 = 0.4F * Mth.sin(f1 * ((float) Math.PI * 2F));
        float f4 = -0.4F * Mth.sin(swing * (float) Math.PI);
        pose.translate(f * (f2 + 0.64000005F), f3 + -0.6F + equip * -0.6F, f4 + -0.71999997F);
        pose.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        float f5 = Mth.sin(swing * swing * (float) Math.PI);
        float f6 = Mth.sin(f1 * (float) Math.PI);
        pose.mulPose(Axis.YP.rotationDegrees(f * f6 * 70.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(f * f5 * -20.0F));
        pose.translate(f * -1.0F, 3.6F, 3.5F);
        pose.scale(1.0F, 1.0F, 1.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        pose.mulPose(Axis.XP.rotationDegrees(200.0F));
        pose.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        pose.translate(f * 5.6F, 0.0F, 0.0F);
        PlayerRenderer pr = getPlayerRenderer(mc, player);
        if (right) pr.renderRightHand(pose, buf, light, player);
        else pr.renderLeftHand(pose, buf, light, player);
    }

    @SuppressWarnings("unchecked")
    private PlayerRenderer getPlayerRenderer(Minecraft mc, LocalPlayer player) {
        return (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer((AbstractClientPlayer) player);
    }

    // Full vanilla renderMap transform (incl. the Y-180 flip that faces it toward the
    // player), then draws parchment border + terrain + center cursor.
    private void drawMapContent(LocalPlayer player, PoseStack pose,
                                MultiBufferSource buf, int light, float scale) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5F, -0.5F, 0.0F);
        pose.scale(1.0F / 128.0F, 1.0F / 128.0F, 1.0F / 128.0F);

        ResourceLocation terrain = VikingMapClientData.minimapTextureLocation;
        Matrix4f mat = pose.last().pose();

        // Terrain behind (z further), rope frame in front (z nearer). The frame's
        // transparent center is discarded by the text shader, so terrain shows through.
        quad(mat, buf, terrain, 0F, 0F, 128F, 128F, light, 0.5F);

        // Ephemeral markers: map world offset → map units (player centered at 64,64)
        int pX = Mth.floor(player.getX());
        int pZ = Mth.floor(player.getZ());
        float texScale = 128.0F / MinimapRenderer.TEXTURE_SIZE;
        for (VikingMapClientData.MapMarker marker : VikingMapClientData.markers) {
            float mx = 64F + (marker.worldX - pX) * texScale;
            float mz = 64F + (marker.worldZ - pZ) * texScale;
            if (mx >= 4F && mx <= 124F && mz >= 4F && mz <= 124F) {
                quad(mat, buf, MARKER, mx - 3F, mz - 3F, mx + 3F, mz + 3F, light, 0.45F);
            }
        }

        // Center cursor, rotated to player facing (map is north-locked)
        pose.pushPose();
        pose.translate(64F, 64F, 0F);
        pose.mulPose(Axis.ZP.rotationDegrees(player.getYRot() + 180.0F));
        float s = 4.5F;
        quad(pose.last().pose(), buf, CURSOR, -s, -s, s, s, light, 0.40F);
        pose.popPose();

        // Rope frame on top (front-most), transparent center
        quad(mat, buf, FRAME, -FRAME_BORDER, -FRAME_BORDER,
            128F + FRAME_BORDER, 128F + FRAME_BORDER, light, 0.30F);

        pose.popPose();
    }

    private void quad(Matrix4f mat, MultiBufferSource buf, ResourceLocation tex,
                      float x1, float y1, float x2, float y2, int light, float z) {
        VertexConsumer vc = buf.getBuffer(RenderType.text(tex));
        vc.vertex(mat, x1, y2, z).color(255, 255, 255, 255).uv(0F, 1F).uv2(light).endVertex();
        vc.vertex(mat, x2, y2, z).color(255, 255, 255, 255).uv(1F, 1F).uv2(light).endVertex();
        vc.vertex(mat, x2, y1, z).color(255, 255, 255, 255).uv(1F, 0F).uv2(light).endVertex();
        vc.vertex(mat, x1, y1, z).color(255, 255, 255, 255).uv(0F, 0F).uv2(light).endVertex();
    }

    private float calculateMapTilt(float pitch) {
        float f = 1.0F - pitch / 45.0F + 0.1F;
        f = Mth.clamp(f, 0.0F, 1.0F);
        return -Mth.cos(f * (float) Math.PI) * 0.5F + 0.5F;
    }
}
