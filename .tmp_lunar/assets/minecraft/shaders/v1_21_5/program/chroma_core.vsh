#version 150

in vec4 Position;

uniform mat4 ProjMat;

out vec2 uv;

void main(){
    vec4 outPos = vec4(Position.xy, 0.0, 1.0);
    outPos -= 0.5;
    outPos *= 2.0;
    gl_Position = vec4(outPos.xy, 0.2, 1.0);

    uv = Position.xy;
    uv.y = 1.0 - uv.y;
}
