package com.gaiagauntlet.snowballs;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import lombok.Getter;
import lombok.Setter;

public class DelayedStateChangeComponent implements Component<ChunkStore> {
    @Getter @Setter private static ComponentType<ChunkStore, DelayedStateChangeComponent> componentType;
    public static final BuilderCodec<DelayedStateChangeComponent> CODEC = BuilderCodec
        .builder(DelayedStateChangeComponent.class, DelayedStateChangeComponent::new)
        .append(new KeyedCodec<>("State", Codec.STRING),
            (c, v) -> c.state = v,
            c -> c.state)
        .addValidator(Validators.nonNull())
        .add()
        .append(new KeyedCodec<>("Delay", Codec.Units.SECONDS_FLOAT),
            (c, v) -> c.delay = v,
            c -> c.delay)
        .add()
        .append(new KeyedCodec<>("Elapsed", Codec.Units.SECONDS_FLOAT),
            (c, v) -> c.elapsed = v,
            c -> c.elapsed)
        .add()
        .build();

    @Getter private String state;
    @Getter private float delay;
    @Getter @Setter private float elapsed;

    protected DelayedStateChangeComponent() {}

    public DelayedStateChangeComponent(String state, float delay) {
        this(state, delay, 0f);
    }

    private DelayedStateChangeComponent(String state, float delay, float elapsed) {
        this.state = state;
        this.delay = delay;
        this.elapsed = elapsed;
    }

    @Override
    public Component<ChunkStore> clone() {
        return new DelayedStateChangeComponent(state, delay, elapsed);
    }
}
