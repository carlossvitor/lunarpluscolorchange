#version 120

varying vec2 texCoord0;
varying vec4 vertexColor;

uniform mat4 ProjMat;

void main() {
    gl_Position = ProjMat * gl_Vertex;
    texCoord0 = gl_MultiTexCoord0.st;
    vertexColor = gl_Color;
}
