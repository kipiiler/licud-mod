#version 330

uniform sampler2D InSampler;

// Provided automatically by the post-processing pipeline.
layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

// Custom knobs supplied by the post-effect chain JSON.
layout(std140) uniform LucidConfig {
    float PixelSize;
    float Softness;
    float Desaturate;
    float Vignette;
    vec4 FogColor;
    vec4 Grade;
};

in vec2 texCoord;
out vec4 fragColor;

float luminance(vec3 color) {
    return dot(color, vec3(0.299, 0.587, 0.114));
}

float pixelNoise(vec2 position) {
    return fract(sin(dot(position, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 oneTexel = 1.0 / InSize;
    float pixel = max(PixelSize, 1.0);
    vec2 gridUv = (floor(texCoord * InSize / pixel) + 0.5) * pixel * oneTexel;

    vec2 blurStep = oneTexel * max(Softness, 0.0);
    vec3 color = texture(InSampler, gridUv).rgb * 0.28;
    color += texture(InSampler, gridUv + vec2(blurStep.x, 0.0)).rgb * 0.12;
    color += texture(InSampler, gridUv - vec2(blurStep.x, 0.0)).rgb * 0.12;
    color += texture(InSampler, gridUv + vec2(0.0, blurStep.y)).rgb * 0.12;
    color += texture(InSampler, gridUv - vec2(0.0, blurStep.y)).rgb * 0.12;
    color += texture(InSampler, gridUv + blurStep).rgb * 0.06;
    color += texture(InSampler, gridUv - blurStep).rgb * 0.06;
    color += texture(InSampler, gridUv + vec2(blurStep.x, -blurStep.y)).rgb * 0.06;
    color += texture(InSampler, gridUv + vec2(-blurStep.x, blurStep.y)).rgb * 0.06;

    float luma = luminance(color);
    color = mix(color, vec3(luma), clamp(Desaturate, 0.0, 1.0));

    vec3 coolShadows = vec3(0.78, 0.86, 0.91);
    vec3 warmHighlights = vec3(1.10, 1.00, 0.76);
    color *= mix(coolShadows, warmHighlights, smoothstep(0.24, 0.82, luma));

    float contrast = clamp(Grade.y, 0.0, 2.0);
    color = (color - 0.5) * contrast + 0.54;

    vec2 bloomStep = oneTexel * max(Grade.z, 0.0);
    vec3 bloom = vec3(0.0);
    bloom += texture(InSampler, gridUv + vec2(bloomStep.x, 0.0)).rgb;
    bloom += texture(InSampler, gridUv - vec2(bloomStep.x, 0.0)).rgb;
    bloom += texture(InSampler, gridUv + vec2(0.0, bloomStep.y)).rgb;
    bloom += texture(InSampler, gridUv - vec2(0.0, bloomStep.y)).rgb;
    bloom *= 0.25;
    bloom = max(bloom - vec3(0.58), vec3(0.0));
    color += bloom * vec3(1.15, 0.98, 0.70) * 0.55;

    float upperHaze = smoothstep(0.24, 0.92, texCoord.y);
    float fog = clamp(FogColor.a * mix(0.55, 1.0, upperHaze), 0.0, 1.0);
    color = mix(color, FogColor.rgb, fog);
    color = mix(color, FogColor.rgb, FogColor.a * 0.10 * (1.0 - luma));

    float grain = (pixelNoise(floor(texCoord * InSize / pixel)) - 0.5) * Grade.w;
    color += grain;

    vec2 centered = texCoord - 0.5;
    float dist = length(centered) * 1.4142;
    float vig = 1.0 - clamp(Vignette, 0.0, 1.0) * smoothstep(0.4, 1.0, dist);
    color *= vig;

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
