package me.starletboh.lethe.client.render;


import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import me.starletboh.lethe.client.LetheClient;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class ModPipelines {
    private ModPipelines() {}

    private static final VertexFormat FORMAT = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RGB32_FLOAT)
            .addAttribute("Color", GpuFormat.RGBA8_UNORM)
            .addAttribute("UV0", GpuFormat.RG32_FLOAT)
            .addAttribute("UV1", GpuFormat.RG16_SINT)
            .addAttribute("UV2", GpuFormat.RG16_SINT)
            .build();

    public static final RenderPipeline ROUNDED = RenderPipelines.register(
            RenderPipeline.builder()
                    .withLocation(id("pipeline/rounded"))
                    .withVertexShader(id("core/rounded"))
                    .withFragmentShader(id("core/rounded"))
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withColorTargetState(0, new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withVertexBinding(0, FORMAT)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .build());

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(LetheClient.MOD_ID, path);
    }
}