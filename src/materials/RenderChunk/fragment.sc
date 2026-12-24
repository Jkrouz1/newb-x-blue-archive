$input v_color0, v_color1, v_fog, v_refl, v_texcoord0, v_lightmapUV, v_extra

#include <bgfx_shader.sh>
#include <newb/main.sh>

SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_SeasonsTexture);
SAMPLER2D_AUTOREG(s_LightMapTexture);

// Precision-safe mobile hash (zero sin() overflow on Adreno/Mali GPUs)
float baChunkHash(vec2 p) {
  vec3 p3 = fract(vec3(p.xyx) * 0.1031);
  p3 += dot(p3, p3.yzx + 33.33);
  return fract((p3.x + p3.y) * p3.z);
}

float baChunkNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  vec2 u = f * f * (3.0 - 2.0 * f);
  return mix(
    mix(baChunkHash(i), baChunkHash(i + vec2(1.0, 0.0)), u.x),
    mix(baChunkHash(i + vec2(0.0, 1.0)), baChunkHash(i + vec2(1.0, 1.0)), u.x),
    u.y
  );
}

// Animated expanding raindrop splash ripples in world-space XZ
float baAnimatedPuddleRipples(vec2 worldXZ, float t) {
  float ripples = 0.0;

  for (int layer = 0; layer < 2; layer++) {
    float fl = float(layer);
    vec2 p = worldXZ * (1.85 + fl * 0.75) + vec2(fl * 7.3, fl * 4.1);
    vec2 cell = floor(p);
    vec2 f = fract(p) - 0.5;

    float seed = baChunkHash(cell + vec2(fl * 19.7, 3.1));
    float speed = 1.45 + seed * 0.85;
    float cycle = fract(t * speed * 0.55 + seed * 6.2831);

    float dropSlot = floor(t * speed * 0.55 + seed * 6.2831);
    float activeDrop = step(0.30, baChunkHash(cell + vec2(dropSlot * 2.3, fl * 11.9)));

    vec2 dropPos = (vec2(baChunkHash(cell + vec2(dropSlot, 1.7)), baChunkHash(cell + vec2(5.9, dropSlot))) - 0.5) * 0.52;
    float d = length(f - dropPos);

    float radius1 = cycle * 0.44;
    float radius2 = max(cycle - 0.16, 0.0) * 0.42;
    float fade = (1.0 - cycle) * (1.0 - cycle);

    float w1 = exp(-pow((d - radius1) * 30.0, 2.0));
    float w2 = exp(-pow((d - radius2) * 34.0, 2.0)) * step(0.16, cycle) * 0.65;
    float impactDot = exp(-d * 46.0) * (1.0 - smoothstep(0.0, 0.14, cycle)) * 1.15;

    ripples += (w1 + w2 + impactDot) * fade * activeDrop;
  }

  return clamp(ripples, 0.0, 1.4);
}

void main() {
  #if defined(DEPTH_ONLY_OPAQUE) || defined(DEPTH_ONLY) || defined(INSTANCING)
    gl_FragColor = vec4(1.0, 1.0, 1.0, 1.0);
    return;
  #endif

  vec4 diffuse = texture2D(s_MatTexture, v_texcoord0);
  vec3 rawTex = diffuse.rgb;
  vec4 color = v_color0;

  #ifdef ALPHA_TEST
    if (diffuse.a < 0.6) {
      discard;
    }
  #endif

  #if defined(SEASONS) && (defined(OPAQUE) || defined(ALPHA_TEST))
    diffuse.rgb *= mix(vec3(1.0, 1.0, 1.0), texture2D(s_SeasonsTexture, v_color1.xy).rgb * 2.0, v_color1.z);
  #endif

  vec3 glow = nlGlow(s_MatTexture, v_texcoord0, v_extra.a);

  diffuse.rgb *= diffuse.rgb;

  #if defined(TRANSPARENT) && !(defined(SEASONS) || defined(RENDER_AS_BILLBOARDS))
    if (v_extra.b > 0.9) {
      diffuse.rgb = vec3_splat(1.0 - NL_WATER_TEX_OPACITY * (1.0 - diffuse.b * 1.8));
      diffuse.a = color.a;
    }
  #else
    diffuse.a = 1.0;
  #endif

  // Crisp shadow contrast with cool Blue Archive indigo shadow tint
  float lightLum = dot(color.rgb, vec3(0.299, 0.587, 0.114));
  float openSky = smoothstep(0.08, 0.85, v_lightmapUV.y);
  // Strict rain skylight mask so underground/cave water & stone never get raindrop splashes
  float rainSky = smoothstep(0.68, 0.96, v_lightmapUV.y);
  float shadowMask = (1.0 - smoothstep(0.22, 0.72, lightLum)) * openSky * (1.0 - smoothstep(0.62, 0.96, v_lightmapUV.x));
  vec3 coolShadowTint = mix(vec3(1.0, 1.0, 1.0), vec3(0.84, 0.91, 1.08), shadowMask * 0.62);
  color.rgb *= coolShadowTint * mix(1.0, 0.82, shadowMask * 0.55);

  // Richer blocklight warmth around torches, lanterns, glowstone, and lava at night/caves
  float blockLight = smoothstep(0.42, 0.98, v_lightmapUV.x);
  float darkEnv = 1.0 - smoothstep(0.25, 0.85, openSky * lightLum);
  color.rgb += vec3(0.24, 0.14, 0.05) * blockLight * (0.28 + 0.72 * darkEnv);

  diffuse.rgb *= color.rgb;

  // Subtle world-anchored terrain grain: material micro-contrast only.
  // It does not alter geometry or require extra passes.
  #if defined(NL_TERRAIN_MICRO_CONTRAST) && !(defined(SEASONS) && (defined(OPAQUE) || defined(ALPHA_TEST)))
    if (v_extra.b < 0.5) {
      float terrainN = baChunkNoise(v_color1.xy * 0.34);
      float terrainDetail = (terrainN - 0.5) * 2.0;
      float terrainMask = 1.0 - smoothstep(0.68, 0.98, lightLum);
      diffuse.rgb *= 1.0 + terrainDetail * NL_TERRAIN_MICRO_CONTRAST * (0.35 + 0.65 * terrainMask);
    }
  #endif

  // Soft-shoulder luminous boost for emissive-masked ores & light emitters
  float glowLum = dot(glow, vec3(0.299, 0.587, 0.114));
  vec3 richGlow = glow * (1.28 + 0.48 * smoothstep(0.05, 0.65, glowLum));
  richGlow = richGlow / (vec3_splat(1.0) + richGlow * 0.22);

  // Direct color-aware glow for vanilla Bedrock ores, Nether portals, soul flames & warm emitters
  // (works even without a separate emissive texture pack!)
  float maxC = max(rawTex.r, max(rawTex.g, rawTex.b));
  float minC = min(rawTex.r, min(rawTex.g, rawTex.b));
  float sat = (maxC - minC) / max(maxC, 0.001);
  float lowLight = 1.0 - smoothstep(0.32, 0.92, lightLum * openSky);

  // Diamond / Soul fire cyan specks
  float cyanSpeck = smoothstep(0.50, 0.85, rawTex.b) * smoothstep(0.45, 0.82, rawTex.g) * (1.0 - smoothstep(0.22, 0.55, rawTex.r)) * smoothstep(0.32, 0.65, sat);
  // Nether portal violet-magenta energy
  float portalGlow = smoothstep(0.30, 0.72, rawTex.r) * smoothstep(0.48, 0.88, rawTex.b) * (1.0 - smoothstep(0.18, 0.42, rawTex.g)) * smoothstep(0.36, 0.70, sat);
  // Bright warm flame / torch / glowstone / lava core (keeps lava evenly lit with zero dark bands)
  float warmCore = smoothstep(0.68, 0.95, rawTex.r) * smoothstep(0.34, 0.86, rawTex.g) * smoothstep(0.55, 0.92, v_lightmapUV.x);

  richGlow += rawTex * rawTex * vec3(0.55, 1.35, 1.75) * cyanSpeck * (0.45 + 1.15 * lowLight);
  richGlow += rawTex * rawTex * vec3(1.15, 0.42, 1.65) * portalGlow * 1.15;
  richGlow += rawTex * rawTex * vec3(1.35, 0.85, 0.42) * warmCore * 0.48;

  diffuse.rgb += richGlow;

  // Local emitter halation approximation; no screen-space framebuffer is available.
  #ifdef NL_EMISSIVE_HALATION
    float localHalo = smoothstep(0.72, 1.45, glowLum);
    diffuse.rgb += richGlow * localHalo * NL_EMISSIVE_HALATION;
  #endif

  // Flat horizontal top-surface detection (relaxed threshold so high/steep views work cleanly)
  float dy = abs(dFdy(v_extra.g));
  float isFlatTop = step(dy, 0.008);

  if (v_extra.b > 0.9) {
    // Water surface: crisp Fresnel reflections + raindrop ripples ONLY under open sky
    float reflBoost = clamp(v_refl.a * 1.18, 0.0, 1.0);
    float reflLum = dot(v_refl.rgb, vec3(0.299, 0.587, 0.114));
    vec3 specularSheen = v_refl.rgb * (0.28 + 0.52 * smoothstep(0.35, 0.95, reflLum));
    #ifdef NL_WET_SPECULAR_STRENGTH
      specularSheen *= 1.0 + NL_WET_SPECULAR_STRENGTH;
    #endif
    diffuse.rgb = mix(diffuse.rgb, diffuse.rgb * vec3(0.76, 0.92, 1.06), 0.22 * reflBoost);
    diffuse.rgb += v_refl.rgb * reflBoost + specularSheen * 0.22;

    #if !(defined(SEASONS) && (defined(OPAQUE) || defined(ALPHA_TEST)))
      float rainAmt = v_color1.w;
      if (rainAmt > 0.05 && rainSky > 0.01 && isFlatTop > 0.5) {
        float wRip = baAnimatedPuddleRipples(v_color1.xy, v_color1.z);
        diffuse.rgb += (v_refl.rgb * 0.72 + vec3(0.45, 0.54, 0.66)) * wRip * rainAmt * rainSky * 0.40;
      }
    #endif

    diffuse.a = clamp(diffuse.a + 0.06 * reflBoost, 0.0, 0.96);
  } else if (isFlatTop > 0.5) {
    // Flat horizontal ground: wet puddles & animated raindrop splashes visible from ALL angles (including from above)
    float puddleRefl = v_refl.a * (clamp(v_extra.r * 10.0, 8.2, 8.8) - 7.8);

    #if !(defined(SEASONS) && (defined(OPAQUE) || defined(ALPHA_TEST)))
      vec2 worldXZ = v_color1.xy;
      float t = v_color1.z;
      float rainAmt = v_color1.w;

      // Stretch wetness falloff so soaked puddles linger longer as rain clears out
      float wetRain = smoothstep(0.01, 0.42, rainAmt);
      if (wetRain > 0.02 && rainSky > 0.01) {
        float patchNoise = baChunkNoise(worldXZ * 0.28);
        float puddlePatch = smoothstep(0.34, 0.68, patchNoise) * wetRain * rainSky;
        float wetMask = clamp(max(puddleRefl, puddlePatch * 0.76), 0.0, 1.0);
        // Active splash rings fade smoothly with actual rainfall while dark wet sheen lingers
        float splash = baAnimatedPuddleRipples(worldXZ, t) * puddlePatch * smoothstep(0.08, 0.45, rainAmt);

        // Wet darkening + mirror sky sheen + animated raindrop splash ripples
        diffuse.rgb *= 1.0 - 0.56 * wetMask;
        vec3 skyFallback = max(v_refl.rgb, v_fog.rgb * 0.85 + vec3(0.18, 0.22, 0.28));
        diffuse.rgb += skyFallback * (wetMask * 0.62);
        #ifdef NL_WET_SPECULAR_STRENGTH
          float wetFresnel = clamp(v_refl.a * 1.12, 0.0, 1.0);
          diffuse.rgb += skyFallback * wetMask * wetFresnel * NL_WET_SPECULAR_STRENGTH;
        #endif
        diffuse.rgb += (skyFallback * 0.65 + vec3(0.50, 0.58, 0.70)) * splash * 0.48;
      } else if (v_refl.a > 0.0) {
        float mask = clamp(puddleRefl, 0.0, 1.0);
        diffuse.rgb *= 1.0 - 0.62 * mask;
        diffuse.rgb += v_refl.rgb * mask;
      }
    #else
      if (v_refl.a > 0.0) {
        float mask = clamp(puddleRefl, 0.0, 1.0);
        diffuse.rgb *= 1.0 - 0.62 * mask;
        diffuse.rgb += v_refl.rgb * mask;
      }
    #endif
  }

  vec3 biomeShift = mix(vec3(1.0, 1.0, 1.0), v_fog.rgb * 1.15, clamp(v_fog.a * 0.22, 0.0, 0.18));
  diffuse.rgb *= biomeShift;
  diffuse.rgb = mix(diffuse.rgb, v_fog.rgb, v_fog.a);
  diffuse.rgb = colorCorrection(diffuse.rgb);

  gl_FragColor = diffuse;
}
