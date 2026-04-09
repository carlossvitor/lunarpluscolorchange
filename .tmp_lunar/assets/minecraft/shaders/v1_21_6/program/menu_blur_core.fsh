#version 150

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform LunarFragmentUniforms {
    vec2 BlurDir;
    float Radius;
    float Progress;
};

out vec4 fragColor;

void main() {
    vec2 oneTexel = 1.0 / InSize;
    vec4 blurred = vec4(0.0);
    float progRadius = floor(Radius * Progress);
    for (float r = -progRadius; r <= progRadius; r += 1.0) {
        blurred += texture(InSampler, texCoord + oneTexel * BlurDir * r);
    }
    // force alpha to be 1.0 since otherwise areas with zero alpha turn black?
    // this causes issues with the sky if we use totalAlpha.
    fragColor = blurred / (progRadius * 2.0 + 1.0);
}
