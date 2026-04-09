#version 150

uniform sampler2D InSampler;

in vec2 texCoord;
in vec2 oneTexel;

uniform vec2 InSize;

uniform vec2 BlurDir;
uniform float Radius;
uniform float Progress;

out vec4 fragColor;

void main() {
    vec4 blurred = vec4(0.0);
    float progRadius = floor(Radius * Progress);
    for (float r = -progRadius; r <= progRadius; r += 1.0) {
        blurred += texture(InSampler, texCoord + oneTexel * BlurDir * r);
    }
    // force alpha to be 1.0 since otherwise areas with zero alpha turn black?
    // this causes issues with the sky if we use totalAlpha.
    fragColor = blurred / (progRadius * 2.0 + 1.0);
}
