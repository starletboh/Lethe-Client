#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;

layout(location = 0) out vec2 localPos;
layout(location = 1) flat out vec2 halfSize;
layout(location = 2) flat out float radius;
layout(location = 3) out vec4 vertexColor;
layout(location = 4) flat out float thickness;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    localPos = UV0 * 0.5;
    halfSize = vec2(UV1) * 0.5;
    radius = float(UV2.x) * 0.5;
    vertexColor = Color;
    thickness = float(UV2.y) * 0.5;
}