package me.starletboh.lethe.client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;

import me.starletboh.lethe.client.LetheClient;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

public final class ModPipelines {

    private ModPipelines() {}

    private static final VertexFormat FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("UV1", VertexFormatElement.UV1)
            .add("UV2", VertexFormatElement.UV2)
            .build();

    public static final RenderPipeline ROUNDED =
            RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(id("pipeline/rounded"))
                    .withVertexShader(id("core/rounded"))
                    .withFragmentShader(id("core/rounded"))
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withVertexFormat(FORMAT, VertexFormat.DrawMode.QUADS)
                    .build();

    private static Identifier id(String path) {
        return Identifier.of(
                LetheClient.MOD_ID,
                path
        );
    }
}