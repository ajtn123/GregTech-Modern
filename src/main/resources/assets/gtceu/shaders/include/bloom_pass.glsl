#version 330

// The uniforms of a bloom post pass. Before 26.1 these were the loose uniforms of the post shaders.
layout(std140) uniform BloomPass {
    vec2 InSize;
    vec2 OutSize;
    vec2 BlurDir;
    float Radius;
    float SampleStep;
    float BloomStrength;
    float BaseBrightness;
    float MaxBrightness;
    float MinBrightness;
    float BloomRadius;
};
