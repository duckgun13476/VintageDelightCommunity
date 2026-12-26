package net.ribs.vintagedelight.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.ribs.vintagedelight.block.entity.FermentingJarBlockEntity;

import net.neoforged.neoforge.items.IItemHandler;

public class FermentingJarBlockEntityRenderer implements BlockEntityRenderer<FermentingJarBlockEntity> {
    public FermentingJarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }
    @Override
    public void render(FermentingJarBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack,
                       MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        IItemHandler inventory = pBlockEntity.getItemHandler(null);
        int seed = Long.hashCode(Mth.getSeed(pBlockEntity.getBlockPos()));
        float baseHeight = 0.15f;
        float heightIncrement = 0.06f;

        for (int slot = 0; slot <= FermentingJarBlockEntity.FIRST_OUTPUT_SLOT; slot++) {
            if (slot == FermentingJarBlockEntity.CONTAINER_SLOT) continue;
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            int hash = Mth.murmurHash3Mixer(seed + slot);
            float rotationAngle = (hash >>> 8) * (360.0f / (1 << 24));

            pPoseStack.pushPose();
            pPoseStack.translate(0.5f, baseHeight, 0.5f);
            pPoseStack.scale(0.4f, 0.4f, 0.4f);
            pPoseStack.mulPose(Axis.XP.rotationDegrees(270));
            pPoseStack.mulPose(Axis.ZP.rotationDegrees(rotationAngle));
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, getLightLevel(pBlockEntity.getLevel(), pBlockEntity.getBlockPos()),
                    OverlayTexture.NO_OVERLAY, pPoseStack, pBuffer, pBlockEntity.getLevel(), 1);
            pPoseStack.popPose();

            baseHeight += heightIncrement;
        }
    }

    private int getLightLevel(Level level, BlockPos pos) {
        int bLight = level.getBrightness(LightLayer.BLOCK, pos);
        int sLight = level.getBrightness(LightLayer.SKY, pos);
        return LightTexture.pack(bLight, sLight);
    }
}

