#version 400 compatibility

/*
  Devils Den Shaders: a sonda da neblina (ver gbuffers_skybasic.vsh). Os 5 numeros do jogo nos pixels (0..4, 0) do colortex15:
  0 o fogStart, 1 o fogEnd, 2 a 4 o fogColor (o vermelho, o verde e o azul, na tela). O colortex15 nao se limpa: se o ceu do jogo
  nao se desenhar num quadro (a cegueira, a lava), ficam os numeros do quadro de antes.
*/

#ifdef DISTANT_HORIZONS
void main() {
	discard;
}
#else
layout (location = 0) out float dd_sonda;

/* RENDERTARGETS: 15 */

uniform float fogStart;
uniform float fogEnd;
uniform vec3 fogColor;

void main() {
	ivec2 p = ivec2(gl_FragCoord.xy);
	if (p.y != 0 || p.x > 4) discard;

	// as estrelas se desenham sem neblina (o FogRenderer.setupNoFog do jogo poe o comeco em Float.MAX_VALUE): esse desenho nao conta
	// (a 1a rodada, 21/11/2026: com as estrelas da madrugada, a neblina da manha sumia)
	if (fogStart > 1e20 || fogStart > fogEnd) discard;

	if      (p.x == 0) dd_sonda = fogStart;
	else if (p.x == 1) dd_sonda = fogEnd;
	else if (p.x == 2) dd_sonda = fogColor.r;
	else if (p.x == 3) dd_sonda = fogColor.g;
	else               dd_sonda = fogColor.b;
}
#endif
