#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 localPos;
layout(location = 1) flat in vec2 halfSize;
layout(location = 2) flat in float radius;
layout(location = 3) in vec4 vertexColor;
layout(location = 4) flat in float thickness;

layout(location = 0) out vec4 fragColor;

float roundedBox(vec2 p, vec2 half_, float r) {
    vec2 q = abs(p) - half_ + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    float d = roundedBox(localPos, halfSize, radius);
    float aa = fwidth(d);
    if (thickness > 0.0) d = abs(d + thickness * 0.5) - thickness * 0.5;
    float alpha = 1.0 - smoothstep(-aa * 0.5, aa * 0.5, d);
    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha);
}