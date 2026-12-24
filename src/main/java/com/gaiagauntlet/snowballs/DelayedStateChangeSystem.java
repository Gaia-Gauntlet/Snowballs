package com.gaiagauntlet.snowballs;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockOperations;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkGrid;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.component.ChunkGridEntityTickingSystem;
import org.joml.Vector3i;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class DelayedStateChangeSystem extends ChunkGridEntityTickingSystem {
    private final Query<ChunkStore> query = Query.and(
        DelayedStateChangeComponent.getComponentType(), BlockModule.BlockStateInfo.getComponentType());

    @Override
    public Query<ChunkStore> getQuery() {
        return query;
    }

    @Override
    public void tick(
        float dt,
        int index,
        @Nullable Ref<ChunkStore> parentChunkGridRef,
        @NonNull ChunkGrid parentChunkGrid,
        @NonNull ArchetypeChunk<ChunkStore> archetypeChunk,
        @NonNull Store<ChunkStore> store,
        @NonNull CommandBuffer<ChunkStore> commandBuffer
    ) {
        var timer = archetypeChunk.getComponent(index, DelayedStateChangeComponent.getComponentType());
        var info = archetypeChunk.getComponent(index, BlockModule.BlockStateInfo.getComponentType());
        timer.setElapsed(timer.getElapsed() + dt);
        info.markNeedsSaving(commandBuffer);
        if (timer.getElapsed() < timer.getDelay()) return;

        commandBuffer.removeComponent(archetypeChunk.getReferenceTo(index), DelayedStateChangeComponent.getComponentType());
        var blockSection = commandBuffer.getComponent(info.getSectionRef(), BlockSection.getComponentType());
        var position = new Vector3i();
        if (blockSection == null || !info.fillWorldPos(commandBuffer, position)) return;
        var blockType = BlockType.getAssetMap().getAsset(blockSection.get(info.getIndex()));
        if (blockType == null) return;
        BlockOperations.setBlockInteractionState(parentChunkGrid, info.getSectionRef(),
            position.x, position.y, position.z, blockType, timer.getState(), false);
    }
}
