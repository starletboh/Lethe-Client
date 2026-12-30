#version 150

in vec2 localPos;
flat in vec2 halfSize;
flat in float radius;
in vec4 vertexColor;
flat in float thickness;

out vec4 fragColor;

float roundedBox(vec2 p, vec2 half_, float r) {
    vec2 q = abs(p) - half_ + r;
    return length(max(q, 0.0))
        + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    float d = roundedBox(localPos, halfSize, radius);

    float aa = fwidth(d);

    if (thickness > 0.0) {
        d = abs(d + thickness * 0.5) - thickness * 0.5;
    }

    float alpha = 1.0 -
        smoothstep(-aa * 0.5, aa * 0.5, d);

    fragColor = vec4(
        vertexColor.rgb,
        vertexColor.a * alpha
    );
}