#ifndef INSTANCING
  $input v_worldPos, v_underwaterRainTimeDay
#endif

#include <bgfx_shader.sh>

#ifndef INSTANCING
  #include <newb/main.sh>
  uniform vec4 TimeOfDay;
  uniform vec4 FogColor;
  uniform vec4 FogAndDistanceControl;

  // Kivotos BA Shader v0.8 feature toggles (clean-room GLES 3.00 single-pass)
  #define BA_KAPPA_ATMOS
  #define BA_CIRRUS_LAYER
  #define BA_SKY_CLOUDS
  #define BA_NYUDOGUMO
  #define BA_CREPUSCULAR_RAYS
  #define BA_INTRAOCULAR_SCATTER
  #define BA_NIGHT_NEBULA
  #define BA_WHITE_STARS
  #define BA_SANCTUM_RINGS
  #define BA_SANCTUM_BEAM
  #define BA_NIGHT_STARFALL
  #define BA_STORM_THUNDER

  // Precision-safe mobile hash (zero sin() overflow on Adreno/Mali GPUs)
  float baHash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
  }

  float baNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    float a = baHash(i);
    float b = baHash(i + vec2(1.0, 0.0));
    float c = baHash(i + vec2(0.0, 1.0));
    float d = baHash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
  }

  // Rotated 4-octave FBM (reduces axis-aligned grid artifacts at long distances)
  float baFbm4(vec2 p) {
    const mat2 rot = mat2(0.80, -0.60, 0.60, 0.80);
    float v = 0.0;
    float amp = 0.50;
    v += baNoise(p) * amp; p = rot * p * 2.04 + vec2(11.7, 7.3); amp *= 0.50;
    v += baNoise(p) * amp; p = rot * p * 2.06 + vec2(5.1, 19.2); amp *= 0.50;
    v += baNoise(p) * amp; p = rot * p * 2.08 + vec2(13.4, 3.8); amp *= 0.50;
    v += baNoise(p) * amp;
    return v;
  }

  // Sun direction matching Newb's NL_SUN_PATH_YAW (15 deg) & NL_SUN_PATH_TILT (31 deg)
  vec3 baGetSunDir(float timeOfDay) {
    float ang = timeOfDay * 6.2831853;
    float cy = cos(0.2617994); // cos(15 deg)
    float sy = sin(0.2617994); // sin(15 deg)
    float ct = cos(0.5410521); // cos(31 deg)
    float st = sin(0.5410521); // sin(31 deg)
    vec3 d = vec3(-sin(ang), cos(ang), 0.0);
    // Tilt around X axis then yaw around Y axis
    vec3 tilted = vec3(d.x, d.y * ct - d.z * st, d.y * st + d.z * ct);
    return normalize(vec3(tilted.x * cy + tilted.z * sy, tilted.y, -tilted.x * sy + tilted.z * cy));
  }

  // Henyey-Greenstein phase function (Bliss/Photon-style forward silver-lining)
  float baPhaseHG(float cosTheta, float g) {
    float g2 = g * g;
    float denom = max(1.0 + g2 - 2.0 * g * cosTheta, 0.0001);
    return (1.0 - g2) / (12.5663706 * denom * sqrt(denom));
  }

  // Dual-lobe cloud scattering phase + powder effect (bright sunlit anime tops)
  float baCloudPhase(float cosTheta) {
    return 0.72 * baPhaseHG(cosTheta, 0.76) + 0.28 * baPhaseHG(cosTheta, -0.22);
  }

  float baPowder(float density, float cosTheta) {
    float p = 1.0 - exp(-density * 4.8);
    return mix(p, 1.0, 0.55 * pow(clamp(cosTheta * 0.5 + 0.5, 0.0, 1.0), 2.0));
  }

  // 4-point anime star sparkle flare
  float baCrossFlare(vec2 rel, float scale) {
    vec2 p = rel * scale;
    float h = exp(-abs(p.y) * 28.0) * exp(-abs(p.x) * 4.5);
    float v = exp(-abs(p.x) * 28.0) * exp(-abs(p.y) * 4.5);
    float core = exp(-length(p) * 14.0);
    return clamp(core + (h + v) * 0.72, 0.0, 1.6);
  }

  // Kappa & BSL inspired long-distance Rayleigh + horizon atmospheric scattering
  #ifdef BA_KAPPA_ATMOS
  vec3 baRenderAtmosphere(vec3 sky, vec3 dir, vec3 sunDir, float dayFactor, float night, float rain) {
    if (dir.y < -0.05) return sky;
    float mu = clamp(dir.y, 0.0, 1.0);
    float cosTheta = clamp(dot(dir, sunDir), -1.0, 1.0);

    // Rayleigh phase gently lifts blue clarity overhead & toward horizon
    float rayleigh = 0.059683 * (1.0 + cosTheta * cosTheta);
    float mieGlow  = baPhaseHG(cosTheta, 0.78) * 0.14;
    float horizonBand = exp(-mu * mix(5.8, 3.2, rain));
    float dusk = pow(clamp(1.0 - abs(dayFactor * 2.0 - 1.0), 0.0, 1.0), 1.35);

    vec3 dayHaze   = vec3(0.46, 0.78, 1.24);
    vec3 duskHaze  = vec3(0.92, 0.66, 0.96);
    vec3 nightHaze = vec3(0.03, 0.09, 0.22);
    vec3 rainHaze  = vec3(0.42, 0.46, 0.52);

    vec3 hazeCol = mix(dayHaze, duskHaze, dusk * 0.78);
    hazeCol = mix(hazeCol, nightHaze, night);
    hazeCol = mix(hazeCol, rainHaze, rain * 0.88);

    vec3 sunMieCol = mix(vec3(0.96, 0.98, 1.0), vec3(1.0, 0.82, 0.88), dusk * 0.75);
    float clearVis = 1.0 - rain * 0.82;
    sky += hazeCol * horizonBand * (0.14 + rayleigh * 0.45) * (1.0 - night * 0.55);
    sky += sunMieCol * mieGlow * (0.35 + 0.65 * horizonBand) * smoothstep(0.0, 0.35, dayFactor) * clearVis;
    return sky;
  }
  #endif

  // Photon-inspired wispy high-altitude cirrus veil (adds vast sky depth behind cumulus)
  #ifdef BA_CIRRUS_LAYER
  vec3 baRenderCirrus(vec3 sky, vec3 dir, float t, float dayFactor, float night, float rain) {
    if (dir.y <= 0.04) return sky;
    float vis = (1.0 - clamp(rain * 0.90, 0.0, 0.90)) * (1.0 - night * 0.78);
    if (vis <= 0.01) return sky;

    vec2 uv = dir.xz / (dir.y + 0.16);
    // Anisotropic stretch simulates upper-troposphere wind shear
    vec2 drift = vec2(t * 0.008, t * 0.003);
    vec2 p = vec2(uv.x * 0.85 + uv.y * 0.45, uv.y * 2.2 - uv.x * 0.35) * 0.62 + drift;
    float warp = baNoise(p * 0.8 + drift * 0.4);
    float streak = baFbm4(p + vec2(warp * 0.55, -warp * 0.25));
    float mask = smoothstep(0.54, 0.86, streak);
    float hFade = smoothstep(0.04, 0.22, dir.y);

    float dusk = pow(clamp(1.0 - abs(dayFactor * 2.0 - 1.0), 0.0, 1.0), 1.35);
    vec3 col = mix(vec3(1.22, 1.32, 1.48), vec3(1.08, 0.84, 1.04), dusk * 0.75);
    return mix(sky, col, clamp(mask * hFade * vis * 0.34, 0.0, 0.48));
  }
  #endif

  // Bliss & Photon inspired 2D billowy cumulus clouds with Beer-powder & HG silver lining
  #ifdef BA_SKY_CLOUDS
  vec3 baRenderClouds(vec3 sky, vec3 dir, vec3 sunDir, float t, float night, float rain, float dayFactor) {
    if (dir.y <= 0.018) return sky;

    // Extended horizon projection so cloud deck reaches far into the distance
    vec2 uv = (dir.xz / (dir.y + 0.082)) * 0.90;
    vec2 drift = vec2(t * 0.014, t * 0.0055);
    vec2 warp = vec2(
      baNoise(uv * 0.68 + drift * 0.38),
      baNoise(uv * 0.68 + vec2(4.2, 9.1) + drift * 0.32)
    ) - 0.5;

    float n = baFbm4(uv + drift + warp * 0.44);
    // Offset lookup along sun direction for realistic self-shadowing across cloud tops
    vec2 sunStep = normalize(sunDir.xz + vec2(0.001, 0.001)) * 0.11;
    float nLit = baFbm4(uv + drift + warp * 0.44 + sunStep);

    float cover = mix(0.42, 0.20, rain);
    cover = mix(cover, 0.54, night * (1.0 - rain));
    float density = smoothstep(cover, cover + 0.26, n);
    if (density <= 0.002) return sky;

    float cosTheta = dot(dir, sunDir);
    float lightStep = clamp((n - nLit) * 4.5 + 0.60, 0.0, 1.0);
    float opticalDepth = exp(-max(nLit - cover, 0.0) * 3.2);
    float powder = baPowder(density, cosTheta);
    float phase = clamp(baCloudPhase(cosTheta) * 2.2, 0.0, 1.25);

    float silverRim = smoothstep(0.0, 0.16, density) * (1.0 - smoothstep(0.16, 0.52, density));
    float sunLit = clamp(lightStep * 0.62 + opticalDepth * 0.28 + powder * 0.24, 0.0, 1.0);
    float dusk = pow(clamp(1.0 - abs(dayFactor * 2.0 - 1.0), 0.0, 1.0), 1.35);

    vec3 dayHi   = vec3(1.56, 1.59, 1.64); // balanced bright Blue Archive white under ACES
    vec3 dayLo   = vec3(0.90, 1.14, 1.48); // airy sky-blue underside
    vec3 duskHi  = vec3(0.96, 0.80, 1.04); // pastel lilac-pearl rim
    vec3 duskLo  = vec3(0.26, 0.32, 0.58); // cool slate-indigo base
    vec3 nightHi = vec3(0.16, 0.30, 0.56);
    vec3 nightLo = vec3(0.05, 0.10, 0.22);
    vec3 rainHi  = vec3(0.68, 0.72, 0.77); // urban silver-white overcast
    vec3 rainLo  = vec3(0.30, 0.34, 0.40); // moody slate underside

    vec3 hi = mix(dayHi, duskHi, dusk * 0.74);
    vec3 lo = mix(dayLo, duskLo, dusk * 0.74);
    hi = mix(hi, nightHi, night);
    lo = mix(lo, nightLo, night);
    hi = mix(hi, rainHi, rain * 0.90);
    lo = mix(lo, rainLo, rain * 0.90);

    vec3 cloudCol = mix(lo, hi, smoothstep(0.12, 0.82, sunLit));
    // Forward-scattered silver-lining glow around sunlit cloud edges
    vec3 rimCol = mix(vec3(1.0, 1.0, 1.0), vec3(1.0, 0.86, 0.92), dusk * 0.72);
    cloudCol += rimCol * silverRim * (0.18 + 0.34 * phase) * (1.0 - night * 0.75) * (1.0 - rain * 0.75);

    // Smooth atmospheric aerial perspective fade into the horizon (no hard PNG cut-off)
    float aerialFade = smoothstep(0.015, 0.15, dir.y);
    float alpha = density * aerialFade * mix(0.90, 0.54, night * (1.0 - rain * 0.5));
    return mix(sky, cloudCol, clamp(alpha, 0.0, 1.0));
  }
  #endif

  // Complementary-inspired multi-tide night nebula + embedded cosmic star dust
  #ifdef BA_NIGHT_NEBULA
  vec3 baRenderNebula(vec3 sky, vec3 dir, float t, float night, float rain) {
    if (night < 0.20 || dir.y <= 0.02) return sky;
    float vis = smoothstep(0.20, 0.78, night) * (1.0 - clamp(rain * 0.85, 0.0, 0.85));

    vec2 uv = dir.xz / (dir.y + 0.30);
    float bandCoord = (uv.x * 0.54 + uv.y * 0.84) + 0.62;
    float band = exp(-bandCoord * bandCoord * 1.12);

    float tide = 0.04 * sin(t * 0.06);
    vec2 flow = vec2(t * 0.004, -t * 0.002);
    float n1 = baFbm4(uv * 1.25 + flow);
    float n2 = baFbm4(uv * 2.25 - flow * 1.4 + vec2(7.3, 2.9));
    float n3 = baFbm4(uv * 3.10 + flow * 0.8 + vec2(-4.1, 6.2));

    float f1 = smoothstep(0.32 + tide, 0.84, n1 * 0.60 + n2 * 0.45) * band;
    float f2 = smoothstep(0.42 - tide, 0.90, n2 * 0.55 + n3 * 0.50) * band;
    float core = smoothstep(0.56, 0.92, n1) * band;

    vec3 colOuter = vec3(0.10, 0.30, 0.84); // deep sapphire-cobalt
    vec3 colCyan  = vec3(0.18, 0.82, 1.00); // luminous Blue Archive cyan
    vec3 colLav   = vec3(0.52, 0.44, 0.96); // soft pastel lavender

    vec3 neb = mix(colOuter, colCyan, smoothstep(0.30, 0.78, n2));
    neb = mix(neb, colLav, f2 * 0.52);
    neb += vec3(0.80, 0.96, 1.0) * core * 0.30;

    // Embedded fine star dust inside bright nebula filaments
    vec2 dustCell = floor(uv * 90.0);
    float dustR = baHash(dustCell);
    float dustSpark = smoothstep(0.955, 1.0, dustR) * (0.5 + 0.5 * f1);
    neb += vec3(0.92, 0.97, 1.0) * dustSpark * 0.85;

    float horizonFade = smoothstep(0.02, 0.22, dir.y);
    return sky + neb * clamp(f1 + f2 * 0.35, 0.0, 1.0) * horizonFade * vis * 0.74;
  }
  #endif

  // Pure white & pale ice-cyan pinpoint stars with 4-point sparkle twinkle
  #ifdef BA_WHITE_STARS
  vec3 baRenderWhiteStars(vec3 sky, vec3 dir, float t, float night, float rain) {
    if (night < 0.25 || dir.y <= 0.04) return sky;
    float vis = smoothstep(0.25, 0.82, night) * (1.0 - clamp(rain * 0.90, 0.0, 0.90));

    vec2 p = (dir.xz / (dir.y + 0.28)) * 54.0;
    vec2 cell = floor(p);
    vec2 f = fract(p) - 0.5;

    float rnd = baHash(cell);
    if (rnd < 0.960) return sky;

    vec2 jitter = vec2(baHash(cell + vec2(3.1, 1.7)), baHash(cell + vec2(7.9, 4.3))) - 0.5;
    float d = length(f - jitter * 0.65);
    float twinkle = 0.70 + 0.30 * sin(t * (1.5 + fract(rnd * 97.0) * 2.5) + rnd * 62.83);
    float star = exp(-d * 25.0) * twinkle;
    float big  = smoothstep(0.991, 1.0, rnd) * 0.78;
    float fade = smoothstep(0.04, 0.24, dir.y);

    float sparkle = 0.0;
    if (rnd > 0.985) {
      sparkle = baCrossFlare(f - jitter * 0.65, 8.8) * (0.55 + 0.45 * twinkle);
    }
    vec3 col = mix(vec3(0.90, 0.96, 1.0), vec3(1.0, 1.0, 1.0), smoothstep(0.96, 0.995, rnd));
    return sky + col * (star + big * exp(-d * 10.0) + sparkle * 0.88) * fade * vis * 1.10;
  }
  #endif

  // Iconic towering anime summer cumulonimbus (nyudogumo) + contrails
  #ifdef BA_NYUDOGUMO
  vec3 baRenderNyudogumo(vec3 sky, vec3 dir, vec3 sunDir, float t, float dayFactor, float rain) {
    float vis = smoothstep(0.32, 0.82, dayFactor) * (1.0 - clamp(rain * 1.15, 0.0, 1.0));
    if (vis <= 0.01 || dir.y <= 0.02) return sky;

    // Subtle wispy airplane contrails across clear azure sky
    vec2 skyP = dir.xz / (dir.y + 0.18);
    float drift = t * 0.002;
    float w1 = baNoise(vec2(skyP.x * 3.5 + drift, skyP.y * 1.5)) * 0.018;
    float c1d = abs((skyP.y - 0.34 * skyP.x + 0.85) + w1);
    float c1 = exp(-c1d * 98.0) * smoothstep(-2.4, -0.2, skyP.x) * (1.0 - smoothstep(0.8, 2.2, skyP.x));
    float c2d = abs((skyP.y - 0.22 * skyP.x + 1.25) - w1 * 0.8);
    float c2 = exp(-c2d * 118.0) * smoothstep(-2.0, -0.4, skyP.x) * (1.0 - smoothstep(0.6, 1.9, skyP.x));
    sky = mix(sky, vec3(0.98, 1.0, 1.0), clamp((c1 + c2 * 0.75) * 0.54 * vis, 0.0, 0.65));

    // Towering sculpted cumulonimbus rising along the eastern/southeastern horizon
    if (dir.x > 0.12) {
      vec2 base = vec2(dir.z / max(dir.x, 0.18), dir.y / max(dir.x, 0.18));
      base.x += 0.18;

      float macroN  = baFbm4(base * 3.8 + vec2(t * 0.004, 1.7)) - 0.48;
      float detailN = baNoise(base * 12.0 + vec2(t * 0.007, 4.3)) - 0.50;
      float microN  = baNoise(base * 23.0 + vec2(t * 0.009, 2.1)) - 0.50;
      float edgeNoise = macroN * 0.78 + detailN * 0.32 + microN * 0.16;

      float p1 = 0.50 - length((base - vec2(0.00, 0.46)) * vec2(1.08, 0.88));
      float p2 = 0.38 - length((base - vec2(-0.34, 0.24)) * vec2(0.96, 1.04));
      float p3 = 0.35 - length((base - vec2(0.32, 0.22)) * vec2(0.96, 1.04));
      float p4 = 0.33 - length((base - vec2(-0.15, 0.70)) * vec2(1.16, 0.92));
      float p5 = 0.28 - length((base - vec2(0.18, 0.64)) * vec2(1.12, 0.95));
      float shape = max(max(max(p1, p2), max(p3, p4)), p5) + edgeNoise * 0.30;

      float mask = smoothstep(-0.014, 0.028, shape);
      float sunBoost = clamp(dot(dir, sunDir) * 0.5 + 0.5, 0.0, 1.0);
      float topLit = clamp((base.y - 0.14) * 1.48 + detailN * 0.72 + macroN * 0.80 + 0.20 + sunBoost * 0.10, 0.0, 1.0);

      // Matched to BA_SKY_CLOUDS so the main cloud blends harmoniously with the rest of the sky
      vec3 shadowCol = vec3(0.86, 1.10, 1.44);
      vec3 brightCol = vec3(1.54, 1.57, 1.62);
      vec3 col = mix(shadowCol, brightCol, smoothstep(0.18, 0.88, topLit));
      float hFade = smoothstep(0.02, 0.12, dir.y);
      sky = mix(sky, col, clamp(mask * hFade * vis * 0.90, 0.0, 1.0));
    }

    return sky;
  }
  #endif

  // Soft diagonal atmospheric sunlight shafts (zero off-center radial pinwheel artifact)
  #ifdef BA_CREPUSCULAR_RAYS
  vec3 baRenderCrepuscularRays(vec3 sky, vec3 dir, vec3 sunDir, float t, float dayFactor, float rain) {
    float vis = smoothstep(0.10, 0.58, dayFactor) * (1.0 - clamp(rain * 0.92, 0.0, 0.92));
    if (vis <= 0.01 || dir.y <= 0.02) return sky;

    // Gentle parallel slanted light beams filtering through clouds across the sunlit hemisphere
    vec2 skyUV = dir.xz / (dir.y + 0.35);
    float bandCoord = skyUV.x * 0.72 + skyUV.y * 0.69;
    float drift = t * 0.012;
    float shaft1 = pow(0.5 + 0.5 * sin(bandCoord * 4.5 + drift + baNoise(vec2(bandCoord * 1.4, t * 0.02)) * 1.6), 3.0);
    float shaft2 = pow(0.5 + 0.5 * sin(bandCoord * 8.2 - drift * 0.7 + 1.9), 3.5);
    float shafts = clamp(shaft1 * 0.65 + shaft2 * 0.45, 0.0, 1.0);

    // Broad soft atmospheric fade (no hard point convergence)
    float skyLift = smoothstep(0.02, 0.25, dir.y) * (1.0 - smoothstep(0.68, 0.98, dir.y));
    float sideFade = smoothstep(-0.25, 0.45, dot(dir, sunDir));
    float dusk = pow(clamp(1.0 - abs(dayFactor * 2.0 - 1.0), 0.0, 1.0), 1.3);
    vec3 rayCol = mix(vec3(0.90, 0.97, 1.0), vec3(1.0, 0.86, 0.90), dusk * 0.72);

    return sky + rayCol * shafts * skyLift * (0.28 + 0.72 * sideFade) * vis * mix(0.12, 0.22, dusk);
  }
  #endif

  // Subtle broad atmospheric veiling glow (avoids second off-center sun ring)
  #ifdef BA_INTRAOCULAR_SCATTER
  vec3 baRenderIntraocularScatter(vec3 sky, vec3 dir, vec3 sunDir, float dayFactor, float rain) {
    float vis = smoothstep(0.08, 0.48, dayFactor) * (1.0 - clamp(rain * 0.90, 0.0, 0.90));
    if (vis <= 0.01) return sky;

    float cosA = clamp(dot(dir, sunDir), 0.0, 1.0);
    float veil = pow(cosA, 3.5) * 0.09;
    float dusk = pow(clamp(1.0 - abs(dayFactor * 2.0 - 1.0), 0.0, 1.0), 1.3);
    vec3 veilCol = mix(vec3(0.88, 0.96, 1.0), vec3(1.0, 0.86, 0.92), dusk * 0.70);
    return sky + veilCol * veil * vis;
  }
  #endif

  // 3-layer purplish storm thunder: violet sky flash, branching cloud web, jagged bolt
  #ifdef BA_STORM_THUNDER
  vec3 baRenderThunder(vec3 sky, vec3 dir, float t, float rain) {
    if (rain < 0.22 || dir.y <= 0.02) return sky;
    float rVis = smoothstep(0.22, 0.65, rain);

    float slot  = floor(t / 7.5);
    float phase = fract(t / 7.5);
    float trig  = step(0.30, baHash(vec2(slot, 11.7)));
    float f1 = exp(-pow((phase - 0.06) / 0.022, 2.0));
    float f2 = exp(-pow((phase - 0.12) / 0.038, 2.0)) * 0.78;
    float flash = clamp(f1 + f2, 0.0, 1.0) * trig * rVis;
    if (flash <= 0.005) return sky;

    vec2 uv = dir.xz / (dir.y + 0.18);
    // Layer 1: Derivative-inspired purplish-blue sky sheet flash
    vec3 purpleFlash = vec3(0.54, 0.36, 1.12);
    sky += purpleFlash * flash * 0.28;

    // Layer 2: Branching spider-web lightning veins crawling across the storm clouds
    float ridge1 = 1.0 - abs(baNoise(uv * 3.8 + vec2(slot * 3.1, 1.7)) * 2.0 - 1.0);
    float ridge2 = 1.0 - abs(baNoise(uv * 7.2 - vec2(1.4, slot * 2.3)) * 2.0 - 1.0);
    float web = pow(clamp(ridge1, 0.0, 1.0), 10.0) * 0.85 + pow(clamp(ridge2, 0.0, 1.0), 12.0) * 0.65;
    float webArea = smoothstep(0.08, 0.35, dir.y);
    sky += mix(vec3(0.62, 0.36, 1.18), vec3(0.94, 0.84, 1.0), web) * web * webArea * flash * 1.20;

    // Layer 3: Crisp purplish-white jagged bolt striking down in the distance
    float bx = baHash(vec2(slot, 4.9)) * 1.6 - 0.8;
    float jag = (baNoise(vec2(dir.y * 16.0, slot * 5.7)) - 0.5) * 0.10;
    float boltDist = abs((dir.x - bx) + jag);
    float boltCore = exp(-boltDist * 140.0);
    float boltGlow = exp(-boltDist * 24.0) * 0.36;
    float boltH = smoothstep(0.02, 0.08, dir.y) * (1.0 - smoothstep(0.62, 0.90, dir.y)) * step(dir.z, 0.1);
    sky += mix(vec3(0.68, 0.34, 1.28), vec3(1.0, 0.94, 1.0), boltCore) * (boltCore * 1.5 + boltGlow) * boltH * flash * 0.98;

    return sky;
  }
  #endif

  // Analytical AA ring (safe on all mobile GLES compilers)
  float baRing(vec2 p, float radius, float width) {
    float len = length(p);
    float d   = abs(len - radius);
    float aa  = max(0.0022, len * 0.0042);
    float core = 1.0 - smoothstep(width - aa, width + aa, d);
    float glow = exp(-d * 34.0) * 0.22;
    return clamp(core + glow, 0.0, 1.0);
  }

  // Organic underwater-ripple cluster of 14+ asymmetrical rings + 4+ vast overhead sub-rings + beam flare
  vec3 baRenderSanctum(vec3 sky, vec3 dir, float t, float night, float rain) {
    if (dir.y <= 0.015) return sky;

    float vis = 1.0 - clamp(rain * 0.65, 0.0, 0.65);
    if (vis <= 0.01) return sky;

    const vec2 TOWER_OFFSET = vec2(0.0, -2.0);
    float totalAlpha = 0.0;

    #ifdef BA_SANCTUM_RINGS
      vec2 p = (dir.xz / max(dir.y, 0.05)) - TOWER_OFFSET;
      float rot = t * 0.045;
      float a = 0.0;

      // Primary ripple cluster around Sanctum tower
      a = max(a, baRing(p, 1.02 + 0.012 * sin(t * 0.55), 0.011));
      a = max(a, baRing(p + vec2(0.04, -0.02), 0.91, 0.0045) * 0.85);
      a = max(a, baRing(p + vec2(-0.02, 0.03), 0.72, 0.0040) * 0.62);
      a = max(a, baRing(p, 0.52, 0.0055) * 0.75);
      a = max(a, baRing(p + vec2(0.015, 0.01), 0.30, 0.0045) * 0.68);
      a = max(a, baRing(p, 0.16, 0.0065) * 0.82);

      // Vast expanding outer sub-rings sweeping overhead PAST the player when looking up
      a = max(a, baRing(p + vec2(-0.08, 0.05), 1.48, 0.0055) * 0.56);
      a = max(a, baRing(p + vec2(0.10, -0.04), 1.92, 0.0050) * 0.48);
      a = max(a, baRing(p + vec2(-0.05, 0.14), 2.55, 0.0055) * 0.42);
      a = max(a, baRing(p + vec2(0.06, -0.10), 3.30, 0.0060) * 0.36);
      a = max(a, baRing(p + vec2(0.00, 0.08),  4.25, 0.0065) * 0.30);
      a = max(a, baRing(p + vec2(-0.04, -0.05), 5.30, 0.0070) * 0.24);

      // 8 asymmetrical drifting satellite ripple rings
      for (int i = 0; i < 8; i++) {
        float fi = float(i);
        float seed = baHash(vec2(fi * 3.7, 1.9));
        float ang = 6.2831853 * fi / 8.0 + rot * (0.7 + seed * 0.6) + seed * 0.45;
        float dist = 0.88 + baHash(vec2(fi, 5.1)) * 0.72;
        float rad  = 0.14 + baHash(vec2(fi, 9.3)) * 0.24;
        vec2 c = vec2(cos(ang), sin(ang)) * dist;

        a = max(a, baRing(p - c, rad, 0.0055) * (0.48 + seed * 0.36));
        if (seed > 0.35) {
          a = max(a, baRing(p - c, rad * 0.64, 0.0032) * 0.42);
        }
      }

      a *= smoothstep(0.025, 0.20, dir.y);
      a *= mix(0.56, 0.88, night) * vis;
      totalAlpha = max(totalAlpha, a);
    #endif

    // Vertical Sanctum beam + luminous base flare
    #ifdef BA_SANCTUM_BEAM
      vec2 towerDirXZ = normalize(TOWER_OFFSET);
      float forward = dot(normalize(dir.xz + vec2(0.00001, 0.00001)), towerDirXZ);
      if (forward > 0.90) {
        float crossDist = abs(dir.x * towerDirXZ.y - dir.z * towerDirXZ.x);
        float beamPulse = 0.90 + 0.10 * sin(t * 1.15 - dir.y * 4.0);
        float beamCore = 1.0 - smoothstep(0.0016, 0.0050, crossDist);
        float beamGlow = exp(-crossDist * 75.0) * 0.42;
        float heightFade = smoothstep(0.015, 0.06, dir.y) * (1.0 - smoothstep(0.58, 0.96, dir.y));
        float beam = clamp(beamCore + beamGlow, 0.0, 1.0) * heightFade * beamPulse * mix(0.46, 0.86, night) * vis;

        float baseDist = abs(dir.y - 0.055);
        float baseFlare = exp(-baseDist * 32.0) * exp(-crossDist * 14.0) * 0.55 * vis;

        vec3 beamCol = mix(vec3(0.95, 1.0, 1.0), vec3(0.65, 0.92, 1.0), night);
        sky += beamCol * (beam * 0.85 + baseFlare);
      }
    #endif

    vec3 ringTint = mix(vec3(0.74, 0.98, 1.0), vec3(0.56, 0.88, 1.0), night);
    return mix(sky, ringTint * 1.12, clamp(totalAlpha, 0.0, 1.0));
  }

  // Smooth multi-streak diagonal starfall with 4-point cross flare heads
  #ifdef BA_NIGHT_STARFALL
  vec3 baRenderStarfall(vec3 sky, vec3 dir, float t, float night, float rain) {
    if (night < 0.28 || dir.y <= 0.08) return sky;
    float vis = smoothstep(0.28, 0.82, night) * (1.0 - clamp(rain * 0.90, 0.0, 0.90));
    vec2 skyUV = dir.xz / max(dir.y, 0.14);
    float total = 0.0;

    for (int i = 0; i < 4; i++) {
      float fi = float(i);
      float period = 8.0 + fi * 2.7;
      float phase  = fract((t + fi * 2.9) / period);
      float slot   = floor((t + fi * 2.9) / period);

      if (phase > 0.22) continue;
      float prog = phase / 0.22;

      float rx = baHash(vec2(slot, fi * 13.7)) * 3.0 - 1.5;
      float ry = baHash(vec2(slot + 7.1, fi * 5.3)) * 1.0 - 1.9;
      vec2 startPos = vec2(rx, ry);
      vec2 fallDir  = normalize(vec2(0.62, 0.78));
      vec2 head     = startPos + fallDir * (prog * 1.35);

      vec2 rel   = skyUV - head;
      float back = dot(rel, -fallDir);
      float perp = abs(rel.x * fallDir.y - rel.y * fallDir.x);

      float headFlare = baCrossFlare(rel, 18.0);
      float coreTail  = smoothstep(0.0, 0.015, back) * exp(-back * 4.0) * exp(-perp * 95.0);
      float glowTail  = smoothstep(0.0, 0.04, back) * exp(-back * 2.6) * exp(-perp * 30.0) * 0.42;
      float lifeFade  = sin(prog * 3.1415926);

      total += (headFlare * 1.15 + coreTail * 0.95 + glowTail) * lifeFade;
    }

    vec3 col = mix(vec3(0.62, 0.90, 1.0), vec3(1.0, 1.0, 1.0), clamp(total * 0.7, 0.0, 1.0));
    return sky + col * total * vis;
  }
  #endif
#endif

void main() {
  #ifndef INSTANCING
    vec3 viewDir = normalize(v_worldPos);

    nl_environment env;
    env.end = false;
    env.nether = false;
    env.underwater = v_underwaterRainTimeDay.x > 0.5;
    env.rainFactor = v_underwaterRainTimeDay.y;
    env.dayFactor = v_underwaterRainTimeDay.w;
    env.fogCol = FogColor.rgb;
    env = calculateSunParams(env, TimeOfDay.x);

    nl_skycolor skycol = nlOverworldSkyColors(env);
    vec3 skyColor = nlRenderSky(skycol, env, -viewDir, v_underwaterRainTimeDay.z, true);

    if (!env.underwater) {
      float t = v_underwaterRainTimeDay.z;
      float nightAmount = 1.0 - clamp(env.dayFactor, 0.0, 1.0);
      vec3 sunDir = baGetSunDir(TimeOfDay.x);

      // 0. Kappa/BSL long-distance Rayleigh + Mie atmosphere
      #ifdef BA_KAPPA_ATMOS
        skyColor = baRenderAtmosphere(skyColor, viewDir, sunDir, env.dayFactor, nightAmount, env.rainFactor);
      #endif

      // 1. Complementary-style night nebula + pure-white sparkling stars
      #ifdef BA_NIGHT_NEBULA
        skyColor = baRenderNebula(skyColor, viewDir, t, nightAmount, env.rainFactor);
      #endif
      #ifdef BA_WHITE_STARS
        skyColor = baRenderWhiteStars(skyColor, viewDir, t, nightAmount, env.rainFactor);
      #endif

      // 2. Photon-style wispy high-altitude cirrus veil
      #ifdef BA_CIRRUS_LAYER
        skyColor = baRenderCirrus(skyColor, viewDir, t, env.dayFactor, nightAmount, env.rainFactor);
      #endif

      // 3. Bliss & Photon Beer-powder cumulus clouds
      #ifdef BA_SKY_CLOUDS
        skyColor = baRenderClouds(skyColor, viewDir, sunDir, t, nightAmount, env.rainFactor, env.dayFactor);
      #endif
      #ifdef BA_STORM_THUNDER
        skyColor = baRenderThunder(skyColor, viewDir, t, env.rainFactor);
      #endif
      #ifdef BA_NYUDOGUMO
        skyColor = baRenderNyudogumo(skyColor, viewDir, sunDir, t, env.dayFactor, env.rainFactor);
      #endif

      // 4. Sun-aligned crepuscular rays & intraocular scatter
      #ifdef BA_CREPUSCULAR_RAYS
        skyColor = baRenderCrepuscularRays(skyColor, viewDir, sunDir, t, env.dayFactor, env.rainFactor);
      #endif
      #ifdef BA_INTRAOCULAR_SCATTER
        skyColor = baRenderIntraocularScatter(skyColor, viewDir, sunDir, env.dayFactor, env.rainFactor);
      #endif

      // 5. Smooth diagonal starfall with 4-point cross flares
      #ifdef BA_NIGHT_STARFALL
        skyColor = baRenderStarfall(skyColor, viewDir, t, nightAmount, env.rainFactor);
      #endif

      // 6. Organic underwater-ripple Sanctum rings + expanding overhead sub-rings + beam flare
      skyColor = baRenderSanctum(skyColor, viewDir, t, nightAmount, env.rainFactor);
    }

    // Urban silver-grey desaturation during rain + night-rain brightness floor
    if (env.rainFactor > 0.01) {
      float lum = dot(skyColor, vec3(0.299, 0.587, 0.114));
      vec3 greySky = vec3(lum * 0.94, lum * 0.98, lum * 1.04);
      skyColor = mix(skyColor, greySky, clamp(env.rainFactor * 0.72, 0.0, 0.72));
    }
    skyColor = max(skyColor, mix(vec3(0.022, 0.038, 0.078), vec3(0.055, 0.065, 0.082), env.rainFactor));
    skyColor = colorCorrection(skyColor);

    gl_FragColor = vec4(skyColor, 1.0);
  #else
    gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0);
  #endif
}
