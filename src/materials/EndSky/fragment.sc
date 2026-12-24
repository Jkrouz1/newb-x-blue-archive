#ifndef INSTANCING
$input v_texcoord0, v_posTime
#endif

#include <bgfx_shader.sh>

#ifndef INSTANCING
  #include <newb/main.sh>

  SAMPLER2D_AUTOREG(s_SkyTexture);

  // Precision-safe mobile hash (zero sin() overflow on Adreno/Mali GPUs)
  float baIrisHash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
  }

  float baIrisNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(
      mix(baIrisHash(i), baIrisHash(i + vec2(1.0, 0.0)), u.x),
      mix(baIrisHash(i + vec2(0.0, 1.0)), baIrisHash(i + vec2(1.0, 1.0)), u.x),
      u.y
    );
  }

  // Rotated 5-octave FBM for wispy astrophotography dust petals
  float baIrisFbm(vec2 p) {
    const mat2 rot = mat2(0.80, -0.60, 0.60, 0.80);
    float v = 0.0;
    float amp = 0.50;
    v += baIrisNoise(p) * amp; p = rot * p * 2.04 + vec2(7.3, 13.1); amp *= 0.50;
    v += baIrisNoise(p) * amp; p = rot * p * 2.06 + vec2(3.7, 19.4); amp *= 0.50;
    v += baIrisNoise(p) * amp; p = rot * p * 2.08 + vec2(11.2, 5.8); amp *= 0.50;
    v += baIrisNoise(p) * amp; p = rot * p * 2.10 + vec2(2.9, 8.6);  amp *= 0.50;
    v += baIrisNoise(p) * amp;
    return v;
  }

  // Delicate 4-point diffraction cross for the central Iris Nebula star
  float baCrossFlare(vec2 p, float scale) {
    vec2 q = p * scale;
    float h = exp(-abs(q.y) * 32.0) * exp(-abs(q.x) * 4.2);
    float v = exp(-abs(q.x) * 32.0) * exp(-abs(q.y) * 4.2);
    float core = exp(-length(q) * 12.0);
    return clamp(core + (h + v) * 0.55, 0.0, 1.5);
  }

  // Procedural Iris Nebula (NGC 7023) End skybox:
  // Deep velvet void, dark silhouetted dust lanes, smoky outer petals,
  // radiant sapphire-cyan inner bloom, warm amber dust wisp, and crisp starfield.
  vec3 baRenderIrisNebula(vec3 dir, float t) {
    // Deep velvet cosmic void background (tiny cool tint so shadows never look flat-dead)
    vec3 col = vec3(0.006, 0.008, 0.014);

    // Local tangent projection centered high in the End sky
    vec3 centerDir = normalize(vec3(0.22, 0.56, -0.79));

    // Sweeping cosmic nebula ribbon (matches Overworld cyan/cobalt/lavender nebula)
    // angled diagonally so it connects straight into and through the Iris Nebula!
    vec2 bandUV = dir.xz / (abs(dir.y) + 0.36);
    float bandAxis = (bandUV.x * 0.62 + bandUV.y * 0.78) + 0.54;
    float bandEnv = exp(-bandAxis * bandAxis * 0.92);
    vec2 flow = vec2(t * 0.003, -t * 0.002);
    float bn1 = baIrisFbm(bandUV * 1.15 + flow);
    float bn2 = baIrisFbm(bandUV * 2.15 - flow * 1.3 + vec2(6.4, 3.2));
    float bandDens = smoothstep(0.30, 0.84, bn1 * 0.62 + bn2 * 0.45) * bandEnv;
    vec3 bOuter = vec3(0.06, 0.18, 0.52); // deep cobalt
    vec3 bCyan  = vec3(0.14, 0.64, 0.94); // luminous Blue Archive cyan
    vec3 bLav   = vec3(0.40, 0.34, 0.82); // soft lavender
    vec3 bandCol = mix(bOuter, bCyan, smoothstep(0.32, 0.78, bn2));
    bandCol = mix(bandCol, bLav, smoothstep(0.56, 0.90, bn1) * 0.48);
    // Brighter where the sweeping river flows into the Iris Nebula center
    float joinBoost = 0.72 + 0.55 * smoothstep(0.25, 0.92, dot(dir, centerDir));
    col += bandCol * bandDens * joinBoost * 0.56;
    vec3 upRef = vec3(0.0, 1.0, 0.0);
    vec3 tU = normalize(cross(upRef, centerDir));
    vec3 tV = cross(centerDir, tU);

    float cosC = dot(dir, centerDir);
    float dustOcc = 0.0;

    if (cosC > 0.02) {
      vec2 uv = vec2(dot(dir, tU), dot(dir, tV)) / max(cosC, 0.25);
      // Slight gentle cosmic drift
      vec2 drift = vec2(t * 0.0018, -t * 0.0012);

      float r = length(uv);
      // Domain warp creates sculpted petal-like reflection filaments
      vec2 q = vec2(baIrisFbm(uv * 2.2 + drift), baIrisFbm(uv * 2.2 + vec2(4.7, 2.3) - drift)) - 0.5;
      float nMain = baIrisFbm(uv * 3.1 + q * 1.15 + drift * 0.6);
      float nFine = baIrisFbm(uv * 6.8 - q * 0.85);
      float nDark = baIrisFbm(uv * 2.6 + vec2(9.2, -3.4) + q * 0.65);

      // Dark molecular dust pockets carved around the outer rim (signature NGC 7023 look)
      float darkLane = smoothstep(0.46, 0.72, nDark) * smoothstep(0.14, 0.55, r) * (1.0 - smoothstep(0.85, 1.35, r));
      dustOcc = clamp(darkLane * 0.88, 0.0, 0.88);

      // Outer smoky silver-slate reflection veil
      float outerEnv = exp(-r * r * 3.6);
      float outerMask = smoothstep(0.28, 0.78, nMain * 0.75 + nFine * 0.35) * outerEnv;
      vec3 outerCol = mix(vec3(0.13, 0.16, 0.20), vec3(0.32, 0.39, 0.48), nFine);
      col += outerCol * outerMask * (1.0 - dustOcc * 0.82) * 1.15;

      // Inner luminous sapphire-cyan reflection petals
      float innerEnv = exp(-r * r * 18.0);
      float innerMask = smoothstep(0.22, 0.76, nMain * 0.65 + nFine * 0.50) * innerEnv;
      vec3 blueCol = mix(vec3(0.10, 0.46, 0.98), vec3(0.48, 0.86, 1.0), smoothstep(0.10, 0.85, innerEnv + nFine * 0.35));
      col += blueCol * (innerMask * 1.35 + innerEnv * 0.62) * (1.0 - dustOcc * 0.55);

      // Signature warm golden-amber dust wisp tucked beside the bright blue core
      float amberDist = length(uv - vec2(-0.048, -0.028));
      float amberMask = exp(-amberDist * amberDist * 260.0) * (0.45 + 0.55 * nFine);
      col += vec3(0.96, 0.54, 0.20) * amberMask * 1.05;

      // Blazing pure ice-white central star + subtle 4-point diffraction cross
      float coreFlare = baCrossFlare(uv, 11.5);
      col += mix(vec3(0.62, 0.88, 1.0), vec3(1.0, 1.0, 1.0), clamp(coreFlare, 0.0, 1.0)) * coreFlare * 1.35;
    }

    // Dense crisp starfield across the entire End sky (two scale layers, dimmed behind dark dust)
    float starDim = 1.0 - dustOcc * 0.78;
    for (int layer = 0; layer < 2; layer++) {
      float fl = float(layer);
      float scale = mix(56.0, 108.0, fl);
      vec2 sp = (dir.xz / (abs(dir.y) + 0.32)) * scale + vec2(fl * 13.7, fl * 5.9);
      vec2 cell = floor(sp);
      vec2 f = fract(sp) - 0.5;
      float rnd = baIrisHash(cell);
      float thresh = mix(0.955, 0.972, fl);
      if (rnd > thresh) {
        vec2 jit = (vec2(baIrisHash(cell + vec2(2.1, 7.3)), baIrisHash(cell + vec2(5.7, 1.9))) - 0.5) * 0.65;
        float d = length(f - jit);
        float tw = 0.78 + 0.22 * sin(t * (1.2 + fract(rnd * 71.0) * 1.8) + rnd * 62.83);
        float size = mix(22.0, 30.0, fl);
        float mag = smoothstep(thresh, 1.0, rnd);
        float star = exp(-d * size) * (0.35 + 0.85 * mag) * tw;
        // Mostly pure crisp white with occasional faint warm pale-gold stars like NGC 7023 astrophotography
        float temp = baIrisHash(cell + vec2(11.3, 4.7));
        vec3 sCol = mix(vec3(0.92, 0.96, 1.0), vec3(1.0, 0.90, 0.72), smoothstep(0.68, 1.0, temp));
        col += sCol * star * starDim * mix(1.05, 0.75, fl);
      }
    }

    return col;
  }
#endif

void main() {
  #ifndef INSTANCING
    vec3 dir = normalize(v_posTime.xyz);
    float t = v_posTime.w;

    // Pure Iris Nebula deep-space skybox (vanilla static end_sky.png removed completely)
    vec3 color = baRenderIrisNebula(dir, t);

    color = colorCorrection(color);

    gl_FragColor = vec4(color, 1.0);
  #else
    gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0);
  #endif
}
