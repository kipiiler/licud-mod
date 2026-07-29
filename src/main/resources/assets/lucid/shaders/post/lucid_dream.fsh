#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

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
    vec4 DepthFade;
};

in vec2 texCoord;
out vec4 fragColor;

float luminance(vec3 color) {
    return dot(color, vec3(0.299, 0.587, 0.114));
}

float pixelNoise(vec2 position) {
    return fract(sin(dot(position, vec2(12.9898, 78.233))) * 43758.5453);
}

float orderedDither(vec2 position) {
    vec2 pixel = mod(floor(position), 4.0);
    return fract((pixel.x * 0.5 + pixel.y * 0.75) * (pixel.x + pixel.y + 1.0));
}

float viewDistance(float depth) {
    const float nearPlane = 0.05;
    const float farPlane = 512.0;
    return (nearPlane * farPlane) / max(farPlane - depth * (farPlane - nearPlane), 0.0001);
}

void main() {
    vec2 oneTexel = 1.0 / InSize;
    float depth = texture(DepthSampler, texCoord).r;
    float distanceFade = smoothstep(DepthFade.x, DepthFade.y, viewDistance(depth));
    vec2 focusOffset = texCoord - 0.5;
    focusOffset.x *= InSize.x / InSize.y;
    float edgeFade = smoothstep(0.18, 0.72, length(focusOffset));
    float pixelationFade = max(distanceFade, edgeFade);
    float nearPixelSize = max(DepthFade.w, 1.0);
    float pixel = mix(nearPixelSize, max(PixelSize, nearPixelSize), pixelationFade);
    vec2 gridUv = (floor(texCoord * InSize / pixel) + 0.5) * pixel * oneTexel;

    float blurStrength = max(Softness, 0.0) * mix(DepthFade.z, 1.0, pixelationFade);
    vec2 blurStep = oneTexel * blurStrength;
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

    vec3 coolShadows = vec3(0.64, 0.72, 0.88);
    vec3 warmHighlights = vec3(1.08, 0.88, 0.82);
    color *= mix(coolShadows, warmHighlights, smoothstep(0.18, 0.82, luma));

    float shadowWeight = 1.0 - smoothstep(0.12, 0.48, luma);
    float midtoneWeight = smoothstep(0.12, 0.42, luma) * (1.0 - smoothstep(0.52, 0.86, luma));
    color = mix(color, color * vec3(0.68, 0.78, 1.04), shadowWeight * 0.18);
    color += vec3(0.018, 0.024, 0.052) * shadowWeight;
    color = mix(color, color * vec3(1.12, 0.78, 0.82), midtoneWeight * 0.18);

    float contrast = clamp(Grade.y, 0.0, 2.0);
    color = (color - 0.5) * contrast + 0.50;

    vec2 bloomStep = oneTexel * max(Grade.z, 0.0);
    vec3 bloom = vec3(0.0);
    bloom += texture(InSampler, gridUv + vec2(bloomStep.x, 0.0)).rgb;
    bloom += texture(InSampler, gridUv - vec2(bloomStep.x, 0.0)).rgb;
    bloom += texture(InSampler, gridUv + vec2(0.0, bloomStep.y)).rgb;
    bloom += texture(InSampler, gridUv - vec2(0.0, bloomStep.y)).rgb;
    bloom *= 0.25;
    bloom = max(bloom - vec3(0.58), vec3(0.0));
    color += bloom * vec3(1.08, 0.84, 0.72) * 0.28;

    float upperHaze = smoothstep(0.24, 0.92, texCoord.y);
    float fog = clamp(FogColor.a * distanceFade * mix(0.35, 1.0, upperHaze), 0.0, 1.0);
    color = mix(color, FogColor.rgb, fog);
    color = mix(color, FogColor.rgb, FogColor.a * 0.10 * (1.0 - luma));

    float grain = (pixelNoise(floor(gl_FragCoord.xy)) - 0.5) * Grade.w;
    color += grain;

    vec2 pixelCell = floor(gl_FragCoord.xy / pixel);
    float dither = orderedDither(pixelCell) - 0.5;
    float colorLevels = 32.0;
    color = floor(clamp(color, 0.0, 1.0) * colorLevels + 0.5 + dither * 0.75) / colorLevels;

    vec2 centered = texCoord - 0.5;
    float dist = length(centered) * 1.4142;
    float vig = 1.0 - clamp(Vignette, 0.0, 1.0) * smoothstep(0.4, 1.0, dist);
    color *= vig;

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
