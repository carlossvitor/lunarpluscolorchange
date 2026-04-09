#version 120

uniform sampler2D CosmeticDepth;
uniform sampler2D SceneDepth;
uniform vec2 Resolution;

varying vec2 texCoord0;
varying vec4 vertexColor;

vec4 fromDepth(vec2 c) {
    vec4 color = texture2D(CosmeticDepth, c);
    if (color.r == 1) {
        return vec4(0, 0, 0, 0);
    }
    return color;
}

float getGlowAlpha(vec2 coord, vec2 pixelSize) {
    vec4 blurColor = vec4(0.0);
    int blurSize = 4;

    for (int i = -blurSize; i <= blurSize; i++) {
        for (int j = -blurSize; j <= blurSize; j++) {
            vec4 neighborColor = fromDepth(coord + vec2(i, j) * pixelSize);
            blurColor += neighborColor;
        }
    }

    return (blurColor / float(blurSize * blurSize)).a * 0.05;
}

void main() {
    vec2 pixelSize = 1.0 / Resolution;
    vec4 cosmeticColor = texture2D(CosmeticDepth, texCoord0);

    float cDepth = cosmeticColor.r;
    float pDepth = texture2D(SceneDepth, texCoord0).r;
    cosmeticColor.a = 1.0 - cosmeticColor.r;
    bool doHighlight = cDepth <= pDepth;

    if (cosmeticColor.a != 0.0) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                vec4 neighborColor = texture2D(CosmeticDepth, texCoord0 + pixelSize * vec2(i,j));
                neighborColor.a = 1.0 - neighborColor.r;
                if (neighborColor.a == 0) {
                    if (doHighlight) {
                        gl_FragColor = vec4(vertexColor.r, vertexColor.g, vertexColor.b, 0.75);
                    } else {
                        discard;
                    }
                    return;
                }
            }
        }
        discard;
    } else {
        gl_FragColor = vec4(vertexColor.r, vertexColor.g, vertexColor.b, getGlowAlpha(texCoord0, pixelSize));
    }
}
