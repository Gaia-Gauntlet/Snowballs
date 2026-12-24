package com.gaiagauntlet.snowballs;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockComponentSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkGrid;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3i;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class DelayedStateChangeInteraction extends SimpleBlockInteraction {
    public static final String ID = "Delayed_State_Change";
    public static final BuilderCodec<DelayedStateChangeInteraction> CODEC = BuilderCodec
        .builder(DelayedStateChangeInteraction.class, DelayedStateChangeInteraction::new, SimpleBlockInteraction.CODEC)
        .appendInherited(new KeyedCodec<>("State", Codec.STRING),
            (i, v) -> i.state = v,
            i -> i.state,
            (i, parent) -> i.state = parent.state)
        .addValidator(Validators.nonNull())
        .add()
        .appendInherited(new KeyedCodec<>("Delay", Codec.Units.SECONDS_FLOAT),
            (i, v) -> i.delay = v,
            i -> i.delay,
            (i, parent) -> i.delay = parent.delay)
        .addValidator(Validators.nonNull())
        .addValidator(Validators.greaterThan(0f))
        .add()
        .build();

    private String state;
    private float delay;

    @Override
    protected void interactWithBlock(
        @NonNull World world,
        @NonNull CommandBuffer<EntityStore> commandBuffer,
        @NonNull InteractionType type,
        @NonNull InteractionContext context,
        @Nullable ItemStack itemInHand,
        @NonNull ChunkGrid chunkGrid,
        @NonNull Vector3i targetBlock,
        @NonNull CooldownHandler cooldownHandler
    ) {
        var store = chunkGrid.getStore();
        var sectionRef = chunkGrid.getChunkSectionReferenceAtBlock(targetBlock.x, targetBlock.y, targetBlock.z);
        if (sectionRef == null || !sectionRef.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        var blockSection = store.getComponent(sectionRef, BlockSection.getComponentType());
        var blockComponents = store.getComponent(sectionRef, BlockComponentSection.getComponentType());
        if (blockSection == null || blockComponents == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        var index = ChunkUtil.indexBlock(targetBlock.x, targetBlock.y, targetBlock.z);
        var componentType = DelayedStateChangeComponent.getComponentType();
        var timer = new DelayedStateChangeComponent(state, delay);
        var blockRef = blockComponents.getBlockReference(index);
        if (blockRef != null && blockRef.isValid()) {
            store.putComponent(blockRef, componentType, timer);
        } else if (blockComponents.getBlockHolder(index) == null) {
            var template = BlockType.getAssetMap().getAsset(blockSection.get(index)).getBlockEntity();
            var holder = template != null ? template.clone() : ChunkStore.REGISTRY.newHolder();
            holder.putComponent(BlockModule.BlockStateInfo.getComponentType(),
                new BlockModule.BlockStateInfo(index, sectionRef));
            holder.putComponent(componentType, timer);
            store.addEntity(holder, AddReason.SPAWN, store.getParent(sectionRef));
        } else {
            context.getState().state = InteractionState.Failed;
            return;
        }
        blockComponents.markBlockNeedsSaving(index);
    }

    @Override
    protected void simulateInteractWithBlock(
        @NonNull InteractionType type,
        @NonNull InteractionContext context,
        @Nullable ItemStack itemInHand,
        @NonNull World world,
        @NonNull ChunkGrid chunkGrid,
        @NonNull Vector3i targetBlock
    ) {}
}
