#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;    // position relative to the rect's center
in ivec2 UV1;   // half width, half height
in ivec2 UV2;   // x = corner radius, y = unused

out vec2 localPos;
flat out vec2 halfSize;
flat out float radius;
out vec4 vertexColor;
flat out float thickness;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

   localPos = UV0 * 0.5;
   halfSize = vec2(UV1) * 0.5;
   radius = float(UV2.x) * 0.5;
    vertexColor = Color;
    thickness = float(UV2.y) * 0.5;
}