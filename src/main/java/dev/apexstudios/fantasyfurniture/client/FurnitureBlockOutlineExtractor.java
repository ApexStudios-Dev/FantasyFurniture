package dev.apexstudios.fantasyfurniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockEntity;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.data.FurnitureShapeDeriver;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

interface FurnitureBlockOutlineExtractor {
    static void extract(ExtractBlockOutlineRenderStateEvent event) {
        var blockState = event.getBlockState();

        if(!(blockState.getBlock() instanceof BaseFurnitureBlock)) {
            return;
        }

        var level = event.getLevel();
        var pos = event.getBlockPos();
        var masterPos = pos;
        var masterBlockState = blockState;

        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            masterPos = blockEntity.getMasterPos();
            masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        }

        var outline = FurnitureDataMaps.getOutline(masterBlockState.getBlock());

        if(outline == null || outline.rotatedBoxes().isEmpty()) {
            return;
        }

        var facing = FurnitureBlockHelper.getFacing(level, masterPos);
        var unrotatedShape = outline.unrotatedShapes().getOrDefault(facing, Shapes.empty());

        event.addCustomRenderer(new Renderer(masterPos, facing, unrotatedShape, outline.rotatedBoxes()));
    }

    record Renderer(
            BlockPos masterPos,
            Direction facing,
            VoxelShape unrotatedShape,
            List<FurnitureShapeDeriver.VoxelBox> rotatedBoxes
    ) implements CustomBlockOutlineRenderer {
        @Override
        public boolean render(BlockOutlineRenderState renderState, SubmitNodeCollector submitNodeCollector, PoseStack poseStack, LevelRenderState levelRenderState) {
            var camPos = levelRenderState.cameraRenderState.pos;
            var highContrast = renderState.highContrast();
            var isTranslucent = renderState.isTranslucent();
            var lineWidth = Minecraft.getInstance().getWindow().getAppropriateLineWidth();

            var baseX = masterPos.getX() - camPos.x();
            var baseY = masterPos.getY() - camPos.y();
            var baseZ = masterPos.getZ() - camPos.z();

            if(!unrotatedShape.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(baseX, baseY, baseZ);
                submitOutline(submitNodeCollector, poseStack, unrotatedShape, highContrast, isTranslucent, lineWidth);
                poseStack.popPose();
            }

            poseStack.pushPose();
            poseStack.translate(baseX + .5D, baseY + .5D, baseZ + .5D);
            poseStack.rotateDegrees(Axis.YP, 180F - Direction.getYRot(facing));
            poseStack.translate(-.5D, -.5D, -.5D);

            for(var box : rotatedBoxes) {
                poseStack.pushPose();

                var rotation = box.rotation();

                if(rotation != null && rotation.angle() != 0F) {
                    var ox = rotation.originX() / 16D;
                    var oy = rotation.originY() / 16D;
                    var oz = rotation.originZ() / 16D;

                    poseStack.translate(ox, oy, oz);

                    var axis = switch(rotation.axis()) {
                        case X -> Axis.XP;
                        case Y -> Axis.YP;
                        case Z -> Axis.ZP;
                    };

                    poseStack.rotateDegrees(axis, rotation.angle());

                    if(rotation.rescale()) {
                        var scale = 1F / (float) Math.cos(Math.toRadians(rotation.angle()));

                        switch(rotation.axis()) {
                            case X -> poseStack.scale(1F, scale, scale);
                            case Y -> poseStack.scale(scale, 1F, scale);
                            case Z -> poseStack.scale(scale, scale, 1F);
                        };
                    }

                    poseStack.translate(-ox, -oy, -oz);
                }

                var shape = Shapes.box(
                        box.minX() / 16D,
                        box.minY() / 16D,
                        box.minZ() / 16D,
                        box.maxX() / 16D,
                        box.maxY() / 16D,
                        box.maxZ() / 16D
                );

                submitOutline(submitNodeCollector, poseStack, shape, highContrast, isTranslucent, lineWidth);
                poseStack.popPose();
            }

            poseStack.popPose();
            return true;
        }

        private static void submitOutline(
                SubmitNodeCollector nodeCollector,
                PoseStack poseStack,
                VoxelShape shape,
                boolean highContrast,
                boolean isTranslucent,
                float lineWidth
        ) {
            var color = ARGB.black(102);

            if(highContrast) {
                nodeCollector.submitShapeOutline(poseStack, shape, RenderTypes.lines(), CommonColors.BLACK, 7F, false);
                color = CommonColors.HIGH_CONTRAST_DIAMOND;
            }

            nodeCollector.submitShapeOutline(poseStack, shape, getRenderType(highContrast), color, lineWidth, isTranslucent);
        }

        private static RenderType getRenderType(boolean highContrast) {
            if(highContrast) {
                return RenderTypes.linesDepthBias();
            } else if(Minecraft.getInstance().gameRenderer.useImprovedTransparency()) {
                return RenderTypes.linesTranslucentNoDepthWrite();
            } else {
                return RenderTypes.linesTranslucent();
            }
        }
    }
}
