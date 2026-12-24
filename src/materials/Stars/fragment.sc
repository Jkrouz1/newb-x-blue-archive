$input v_color0

#include <bgfx_shader.sh>

void main() {
  // Kivotos BA Shader v1.0:
  // Disable vanilla colored star points so Sky/fragment.sc renders pure-white
  // twinkling stars with 4-point sparkles and zero distracting pink/yellow dots.
  gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0);
}
