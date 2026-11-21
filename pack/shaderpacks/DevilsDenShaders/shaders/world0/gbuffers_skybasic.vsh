#version 400 compatibility

/*
  Devils Den Shaders (o fork do Photon b7a374182227; ver CREDITOS.txt e include/devilsden/atmosfera.glsl)

  A sonda da neblina (Devils Den, 20/11/2026): no Photon este programa nao desenha nada. Aqui, o 1o triangulo de cada desenho do
  ceu do jogo (o disco do ceu, o leque do por do sol, as estrelas, o horizonte do Iris) vira um triangulo pequeno no canto de baixo
  a esquerda da tela (12 x 3 pixels), e o fragmento grava a neblina do jogo nos pixels (0..4, 0) do colortex15. Os outros vertices
  caem no mesmo ponto (triangulos sem area: nenhum fragmento).
*/

uniform float viewWidth;
uniform float viewHeight;

void main() {
#ifdef DISTANT_HORIZONS
	gl_Position = vec4(-1.0);
#else
	vec2 p = vec2(-1.0);
	if (gl_VertexID == 1) p.x += 24.0 / viewWidth;
	if (gl_VertexID == 2) p.y += 6.0 / viewHeight;
	gl_Position = vec4(p, 0.0, 1.0);
#endif
}
