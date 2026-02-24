package com.coordselector;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.awt.Color;
import java.nio.file.Path;

public class CoordSelectorConfig {

    public static final ConfigClassHandler<CoordSelectorConfig> HANDLER =
            ConfigClassHandler.createBuilder(CoordSelectorConfig.class)
                    .id(Identifier.fromNamespaceAndPath("coordselector", "config"))
                    .serializer(config -> GsonConfigSerializerBuilder.create(config)
                            .setPath(Path.of("config/coordselector.json"))
                            .build())
                    .build();

    @SerialEntry
    public Color pos1Color = new Color(0, 255, 0);

    @SerialEntry
    public Color pos2Color = new Color(0, 255, 255);

    @SerialEntry
    public Color selectionColor = new Color(255, 217, 0);

    @SerialEntry
    public float lineWidth = 2.0f;

    public static CoordSelectorConfig get() {
        return HANDLER.instance();
    }

    public static Screen makeScreen(Screen parent) {
        return YetAnotherConfigLib.create(HANDLER, (defaults, config, builder) -> builder
                .title(Component.literal("Coord Selector"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("Visuals"))
                        .option(Option.<Color>createBuilder()
                                .name(Component.literal("Pos1 Color"))
                                .description(OptionDescription.of(Component.literal("Color of the pos1 block outline.")))
                                .binding(defaults.pos1Color, () -> config.pos1Color, v -> config.pos1Color = v)
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(false))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.literal("Pos2 Color"))
                                .description(OptionDescription.of(Component.literal("Color of the pos2 block outline.")))
                                .binding(defaults.pos2Color, () -> config.pos2Color, v -> config.pos2Color = v)
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(false))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.literal("Selection Box Color"))
                                .description(OptionDescription.of(Component.literal("Color of the full selection region outline.")))
                                .binding(defaults.selectionColor, () -> config.selectionColor, v -> config.selectionColor = v)
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(false))
                                .build())
                        .option(Option.<Float>createBuilder()
                                .name(Component.literal("Line Width"))
                                .description(OptionDescription.of(Component.literal("Thickness of the outlines (1–5).")))
                                .binding(defaults.lineWidth, () -> config.lineWidth, v -> config.lineWidth = v)
                                .controller(opt -> FloatSliderControllerBuilder.create(opt).range(1.0f, 5.0f).step(0.5f))
                                .build())
                        .build())
        ).generateScreen(parent);
    }
}
