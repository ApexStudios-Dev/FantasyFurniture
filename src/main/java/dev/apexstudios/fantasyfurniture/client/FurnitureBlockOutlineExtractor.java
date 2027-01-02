package dev.apexstudios.fantasyfurniture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockEntity;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

interface FurnitureBlockOutlineExtractor {
    static void extract(ExtractBlockOutlineRenderStateEvent event) {
        var blockState = event.getBlockState();

        if(!(blockState.getBlock() instanceof FurnitureBase)) {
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

        var facing = FurnitureBlockHelper.getFacing(level, masterPos);
        var edges = FurnitureDataMaps.getOutlineEdges(masterBlockState.getBlock(), facing);

        if(edges != null && !edges.isEmpty()) {
            event.addCustomRenderer(new Renderer(masterPos, edges));
        }
    }

    record Renderer(
            BlockPos masterPos,
            List<FurnitureDataMaps.LineSegment> edges
    ) implements CustomBlockOutlineRenderer {
        @Override
        public boolean render(BlockOutlineRenderState renderState, SubmitNodeCollector submitNodeCollector, PoseStack poseStack, LevelRenderState levelRenderState) {
            var camPos = levelRenderState.cameraRenderState.pos;
            var highContrast = renderState.highContrast();
            var lineWidth = Minecraft.getInstance().getWindow().getAppropriateLineWidth();

            poseStack.pushPose();
            poseStack.translate(masterPos.getX() - camPos.x(), masterPos.getY() - camPos.y(), masterPos.getZ() - camPos.z());

            if(highContrast) {
                submitEdges(submitNodeCollector, poseStack, edges, RenderTypes.lines(), CommonColors.BLACK, 7F);
                submitEdges(submitNodeCollector, poseStack, edges, RenderTypes.linesDepthBias(), CommonColors.HIGH_CONTRAST_DIAMOND, lineWidth);
            } else {
                submitEdges(submitNodeCollector, poseStack, edges, getRenderType(), ARGB.black(102), lineWidth);
            }

            poseStack.popPose();
            return true;
        }

        private static void submitEdges(
                SubmitNodeCollector nodeCollector,
                PoseStack poseStack,
                List<FurnitureDataMaps.LineSegment> edges,
                RenderType renderType,
                int color,
                float lineWidth
        ) {
            nodeCollector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
                for(var edge : edges) {
                    var dx = edge.x2() - edge.x1();
                    var dy = edge.y2() - edge.y1();
                    var dz = edge.z2() - edge.z1();
                    var len = Mth.sqrt(dx * dx + dy * dy + dz * dz);

                    if(len < 1.0E-5F) {
                        continue;
                    }

                    var nx = dx / len;
                    var ny = dy / len;
                    var nz = dz / len;

                    consumer.addVertex(pose, edge.x1(), edge.y1(), edge.z1())
                            .setColor(color)
                            .setNormal(pose, nx, ny, nz)
                            .setLineWidth(lineWidth);

                    consumer.addVertex(pose, edge.x2(), edge.y2(), edge.z2())
                            .setColor(color)
                            .setNormal(pose, nx, ny, nz)
                            .setLineWidth(lineWidth);
                }
            });
        }

        private static RenderType getRenderType() {
            if(Minecraft.getInstance().gameRenderer.useImprovedTransparency()) {
                return RenderTypes.linesTranslucentNoDepthWrite();
            } else {
                return RenderTypes.linesTranslucent();
            }
        }
    }
}
