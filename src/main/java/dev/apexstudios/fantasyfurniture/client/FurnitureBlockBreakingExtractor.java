package dev.apexstudios.fantasyfurniture.client;

import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import dev.apexstudios.fantasyfurniture.data.FurnitureModelData;
import java.util.ArrayList;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

public interface FurnitureBlockBreakingExtractor {
    static void extract(ExtractLevelRenderStateEvent event) {
        var renderStates = event.getRenderState().blockBreakingRenderStates;

        if(renderStates.isEmpty()) {
            return;
        }

        var level = event.getLevel();
        var extras = new ArrayList<BlockBreakingRenderState>();

        for(var breaking : renderStates) {
            var breakingPos = breaking.blockPos();
            var blockEntity = FurnitureBlockHelper.getBlockEntity(level, breakingPos);

            if(blockEntity == null) {
                continue;
            }

            var masterPos = blockEntity.getMasterPos();
            var masterBlockState = level.getBlockState(masterPos);
            var modelId = FurnitureBase.resolveModelId(level, masterPos, masterBlockState);

            if(modelId == null) {
                continue;
            }

            var cells = FurnitureModelData.getCells(modelId);

            if(cells.size() <= 1) {
                continue;
            }

            var breakingMaster = breakingPos.equals(masterPos);
            var facing = blockEntity.getFacing();

            for(var cell : cells) {
                var cellPos = masterPos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));

                if(breakingMaster && cellPos.equals(masterPos)) {
                    continue;
                }

                extras.add(new BlockBreakingRenderState(
                        cellPos,
                        masterBlockState,
                        breaking.progress(),
                        level.getModelData(cellPos)
                ));
            }
        }

        renderStates.addAll(extras);
    }
}
