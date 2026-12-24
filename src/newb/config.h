#ifndef NL_CONFIG_H
#define NL_CONFIG_H

/*
  NEWB X BLUE ARCHIVE v1.5 by Jkrouzt (MIT base: devendrn/newb-x-mcbe)
  Clean-room techniques adapted for single-pass RenderDragon (GLES 3.00) mobile GPUs:
   - Bliss & Photon: Beer-powder cumulus lighting, dual-lobe HG phase, cirrus layer, bright HDR whites
   - BSL & Derivative: Exponential horizon fog gradient, purplish storm lightning calibration
   - Complementary: Multi-tide layered night nebula with embedded star dust + pure-white stars
   - Kappa: Rayleigh + Mie long-distance atmospheric aerial perspective
   - SEUS/Photon-inspired: Crisp cool-indigo shadows, glossy water sheen, soaked rain puddles & splash rings
   - Sanctum: 14+ asymmetrical ripple rings + 4+ vast expanding overhead sub-rings + breathing beam
*/

/* Color correction - bright slice-of-life Blue Archive clarity */
#define NL_TONEMAP_TYPE 4
#define NL_GAMMA 1.10
#define NL_EXPOSURE 1.12
#define NL_SATURATION 0.99

/* Single-pass material polish. These are local approximations, not deferred effects. */
#define NL_TERRAIN_MICRO_CONTRAST 0.035
#define NL_FAKE_GI_STRENGTH 0.075
#define NL_WET_SPECULAR_STRENGTH 0.24
#define NL_EMISSIVE_HALATION 0.075
#define NL_AERIAL_PERSPECTIVE 0.045
#define NL_TINT
#define NL_TINT_LOW  vec3(0.78,0.90,1.15)
#define NL_TINT_HIGH vec3(1.06,1.01,0.95)

/* Lighting & Shadows - deeper, crisper sunlit-vs-shadow separation */
#define NL_SUNLIGHT_INTENSITY   3.05
#define NL_TORCHLIGHT_INTENSITY 1.42
#define NL_SHADOW_INTENSITY     0.92
#define NL_MIN_LIGHTING_BOOST   1.18
//#define NL_BLINKING_TORCH
#define NL_CLOUD_SHADOW

/* Ambient light for nether/end */
#define NL_NETHER_AMBIENT vec3(1.65,0.88,0.72) // richer PTGI/Complementary volcanic contrast
#define NL_END_AMBIENT    vec3(0.42,0.52,0.88)

/* Sun/moon light color */
#define NL_DAWN_SUNLIGHT_COL   vec3(0.96,0.78,0.92) // Arona lilac-blush sunset light
#define NL_NOON_SUNLIGHT_COL   vec3(1.0,0.96,0.89)
#define NL_NIGHT_MOONLIGHT_COL vec3(0.15,0.30,0.62)

/* Torch colors */
#define NL_OVERWORLD_TORCH_COL  vec3(1.0,0.74,0.44)
#define NL_UNDERWATER_TORCH_COL vec3(0.40,0.85,1.0)
#define NL_NETHER_TORCH_COL     vec3(1.0,0.54,0.22)
#define NL_END_TORCH_COL        vec3(0.50,0.82,1.0)

/* Fog - BSL & Derivative inspired exponential atmosphere */
#define NL_FOG 0.76
#define NL_MIST_DENSITY 0.08
#define NL_RAIN_MIST_OPACITY 0.12 // subtle rain mist (avoids hard vertex fog clipping)

/* Sky */
#define NL_SKY_VOID_FACTOR     0.5
#define NL_SKY_VOID_DARKNESS   0.35
#define NL_SKY_RAIN_MIX_FACTOR 0.92

/* Sky colors - radiant Blue Archive azure + dreamy lavender sunset */
#define NL_DAWN_ZENITH_COL   vec3(0.18,0.28,0.72) // dreamy periwinkle-indigo
#define NL_DAWN_HORIZON_COL  vec3(0.95,0.76,1.08) // pastel lavender-lilac
#define NL_DAWN_EDGE_COL     vec3(1.24,0.96,1.12) // soft blush-cream rim
#define NL_DAY_ZENITH_COL    vec3(0.16,0.72,1.94) // radiant Blue Archive azure
#define NL_DAY_HORIZON_COL   vec3(0.92,1.56,2.14) // airy slice-of-life horizon
#define NL_DAY_EDGE_COL      vec3(1.22,1.66,1.96) // bright pale-cyan rim
#define NL_NIGHT_ZENITH_COL  vec3(0.01,0.035,0.11)
#define NL_NIGHT_HORIZON_COL vec3(0.04,0.12,0.27)
#define NL_NIGHT_EDGE_COL    vec3(0.07,0.19,0.38)

/* Rain sky - cool urban silver-grey overcast */
#define NL_RAIN_ZENITH_COL   vec3(0.32,0.36,0.42)
#define NL_RAIN_HORIZON_COL  vec3(0.58,0.62,0.67)

#define NL_END_ZENITH_COL    vec3(0.012,0.025,0.085)
#define NL_END_HORIZON_COL   vec3(0.08,0.24,0.52)

/* Rainbow - disabled */
//#define NL_RAINBOW
#define NL_RAINBOW_CLEAR 0.0
#define NL_RAINBOW_RAIN  0.0

/* Ore glow intensity */
#define NL_GLOW_TEX 3.4
#define NL_GLOW_SHIMMER 0.65
#define NL_GLOW_SHIMMER_SPEED 0.90

/* Waving */
#define NL_PLANTS_WAVE 0.038
#define NL_LANTERN_WAVE 0.10
#define NL_WAVE_SPEED 2.2
#define NL_WAVE_RANGE 14.0

/* Water - clean SEUS/Photon-inspired clarity */
#define NL_WATER_TRANSPARENCY 0.74
#define NL_WATER_BUMP 0.072
#define NL_WATER_WAVE_SPEED 0.72
#define NL_WATER_TEX_OPACITY 0.14
#define NL_WATER_WAVE
#define NL_WATER_TINT vec3(0.24,0.78,0.96)

/* Underwater */
#define NL_UNDERWATER_BRIGHTNESS 1.00
#define NL_CAUSTIC_INTENSITY 2.3
#define NL_UNDERWATER_WAVE 0.07
#define NL_UNDERWATER_STREAKS 1.15
#define NL_UNDERWATER_TINT vec3(0.60,0.88,1.0)

/* Cloud type - 0 opacity so procedural Sky/fragment.sc clouds render seamlessly with Sanctum rings */
#define NL_CLOUD_TYPE 1

#define NL_CLOUD0_THICKNESS 2.0
#define NL_CLOUD0_RAIN_THICKNESS 3.8
#define NL_CLOUD0_OPACITY 0.0
#define NL_CLOUD0_MULTILAYER

#define NL_CLOUD1_SCALE vec2(0.014, 0.018)
#define NL_CLOUD1_DEPTH 1.8
#define NL_CLOUD1_SPEED 0.025
#define NL_CLOUD1_DENSITY 0.50
#define NL_CLOUD1_OPACITY 0.0

#define NL_CLOUD2_THICKNESS 2.2
#define NL_CLOUD2_RAIN_THICKNESS 2.8
#define NL_CLOUD2_STEPS 5
#define NL_CLOUD2_SCALE vec2(0.032, 0.032)
#define NL_CLOUD2_SHAPE vec2(0.45, 0.35)
#define NL_CLOUD2_DENSITY 28.0
#define NL_CLOUD2_VELOCITY 0.65
#define NL_CLOUD2_LAYER2_OFFSET 143.0
#define NL_CLOUD2_LAYER2_THICKNESS 2.5
#define NL_CLOUD2_LAYER2_RAIN_THICKNESS 3.0
#define NL_CLOUD2_LAYER2_STEPS 3
#define NL_CLOUD2_LAYER2_SCALE vec2(0.03, 0.03)
#define NL_CLOUD2_LAYER2_SHAPE vec2(0.5, 0.4)
#define NL_CLOUD2_LAYER2_DENSITY 25.0
#define NL_CLOUD2_LAYER2_VELOCITY 0.7

#define NL_CLOUD3_SCALE vec2(0.03, 0.03)
#define NL_CLOUD3_SPEED 0.005
#define NL_CLOUD3_SHADOW 0.85
#define NL_CLOUD3_SHADOW_OFFSET 0.3

/* Aurora - subtle night accent */
#define NL_AURORA 0.55
#define NL_AURORA_VELOCITY 0.02
#define NL_AURORA_SCALE 0.04
#define NL_AURORA_WIDTH 0.16
#define NL_AURORA_COL1 vec3(0.22,0.82,1.0)
#define NL_AURORA_COL2 vec3(0.55,0.52,0.95)
#define NL_CLOUD_AURORA_REFLECTION

/* Replaced by custom smooth downward baRenderStarfall inside Sky/fragment.sc */
//#define NL_SHOOTING_STAR 1.0
#define NL_SHOOTING_STAR_PERIOD 3.5
#define NL_SHOOTING_STAR_DELAY 14.0

/* Galaxy disabled (kept clean for Complementary-style nebula + pure-white stars + starfall) */
//#define NL_GALAXY_STARS 0.8
#define NL_GALAXY_VIBRANCE 0.55
#define NL_GALAXY_SPEED 0.015
#define NL_GALAXY_DAY_VISIBILITY 0.0

/* Sun/Moon - matches baGetSunDir() yaw=15.0 / tilt=31.0 in Sky/fragment.sc */
#define NL_SUN_SIZE  0.78
#define NL_MOON_SIZE 0.92
#define NL_SUN_PATH_YAW    15.0
#define NL_MOON_PATH_YAW   17.0
#define NL_SUN_PATH_TILT   31.0
#define NL_MOON_PATH_TILT -28.0
#define NL_SUN_TILT        45.0
#define NL_MOON_TILT       45.0

/* Sunlight shafts */
#define NL_GODRAY 0.36

/* Sky reflection & soaked wet rain ground */
#define NL_GROUND_REFL 0.56
#define NL_GROUND_RAIN_WETNESS 1.0
#define NL_GROUND_RAIN_PUDDLES 1.0

/* Entity */
#define NL_ENTITY_BRIGHTNESS     0.72
#define NL_ENTITY_EDGE_HIGHLIGHT 0.50

/* Weather particles */
#define NL_WEATHER_SPECK 0.45
#define NL_WEATHER_RAIN_SLANT 3.2
#define NL_WEATHER_PARTICLE_SIZE 0.95

/* Lava */
#define NL_LAVA_NOISE
#define NL_LAVA_NOISE_SPEED 0.2

/* Subpack config */
#ifdef LITE
  #define NO_WAVE
  #undef NL_TERRAIN_MICRO_CONTRAST
  #undef NL_FAKE_GI_STRENGTH
  #undef NL_WET_SPECULAR_STRENGTH
  #undef NL_EMISSIVE_HALATION
  #undef NL_AERIAL_PERSPECTIVE
  #undef NL_GLOW_SHIMMER
  #undef NL_LAVA_NOISE
  #undef NL_WEATHER_SPECK
  #undef NL_CLOUD_AURORA_REFLECTION
  #undef NL_UNDERWATER_STREAKS
  #undef NL_RAIN_MIST_OPACITY
  #undef NL_ENTITY_EDGE_HIGHLIGHT
  #undef NL_GODRAY
  #undef NL_GROUND_REFL
#endif

#ifdef NO_WAVE_NO_FOG
  #define NO_WAVE
  #define NO_FOG
#endif

#ifdef NO_FOG
  #undef NL_FOG
#endif

#ifdef NO_WAVE
  #undef NL_PLANTS_WAVE
  #undef NL_LANTERN_WAVE
  #undef NL_UNDERWATER_WAVE
  #undef NL_WATER_WAVE
  #undef NL_RAIN_MIST_OPACITY
#endif

#ifdef CHUNK_ANIM
  #define NL_CHUNK_LOAD_ANIM 100.0
#endif

#ifdef ROUNDED_CLOUDS
  #undef NL_CLOUD_TYPE
  #define NL_CLOUD_TYPE 2
  #undef NL_CLOUD_SHADOW
#endif

#ifdef BOX_CLOUDS
  #undef NL_CLOUD_TYPE
  #define NL_CLOUD_TYPE 0
  #undef NL_CLOUD_SHADOW
#endif

#ifdef REALISTIC_CLOUDS
  #undef NL_CLOUD_TYPE
  #define NL_CLOUD_TYPE 3
  #undef NL_CLOUD_SHADOW
#endif

#endif
