$input v_color0, v_fog, v_light, v_texcoord0, v_edgemap

#include <bgfx_shader.sh>
#include <MinecraftRenderer.Materials/ActorUtil.dragonh>
#include <newb/main.sh>

uniform vec4 ChangeColor;
uniform vec4 OverlayColor;
uniform vec4 ColorBased;
uniform vec4 MatColor;
uniform vec4 MultiplicativeTintColor;

SAMPLER2D_AUTOREG(s_MatTexture);

void main() {
  #if defined(DEPTH_ONLY) || defined(INSTANCING)
    gl_FragColor = vec4_splat(0.0);
    return;
  #endif

  vec4 albedo = MatColor * texture2D(s_MatTexture, v_texcoord0);

  #ifdef ALPHA_TEST
    if (albedo.a < 0.5) {
      discard;
    }
  #endif

  #ifdef MULTI_COLOR_TINT
    albedo = applyMultiColorChange(albedo, ChangeColor.rgb, MultiplicativeTintColor.rgb);
  #else
    albedo = applyColorChange(albedo, ChangeColor, albedo.a);
  #endif

  albedo.rgb *= mix(vec3_splat(1.0), v_color0.rgb, ColorBased.x);

  albedo = applyOverlayColor(albedo, OverlayColor);

  // Save pre-lit texture color to detect bright emissive pixels on held torches, lanterns, glowstone, lava buckets
  vec3 rawTex = albedo.rgb;
  float texLum = dot(rawTex, vec3(0.299, 0.587, 0.114));
  float maxC = max(rawTex.r, max(rawTex.g, rawTex.b));
  float minC = min(rawTex.r, min(rawTex.g, rawTex.b));
  float sat = (maxC - minC) / max(maxC, 0.001);

  float warmEmitter = smoothstep(0.55, 0.92, rawTex.r) * smoothstep(0.25, 0.85, rawTex.g) * smoothstep(0.25, 0.65, sat);
  float coolEmitter = smoothstep(0.55, 0.95, rawTex.b) * smoothstep(0.45, 0.92, rawTex.g) * smoothstep(0.20, 0.60, sat);
  float whiteCore   = smoothstep(0.84, 0.99, texLum);
  float emissive    = clamp(max(max(warmEmitter, coolEmitter), whiteCore * 0.72), 0.0, 1.0);

  albedo.rgb *= albedo.rgb * v_light.rgb;
  // Soft emissive lift keeps held torches/lanterns/glowstone bright even in caves or night
  albedo.rgb = mix(albedo.rgb, rawTex * rawTex * 1.95, emissive * 0.82);

  albedo.rgb *= nlEntityEdgeHighlight(v_edgemap);

  albedo.rgb = mix(albedo.rgb, v_fog.rgb, v_fog.a);

  albedo.rgb = colorCorrection(albedo.rgb);

  gl_FragColor = albedo;
}
