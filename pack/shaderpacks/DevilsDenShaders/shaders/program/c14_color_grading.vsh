/*
--------------------------------------------------------------------------------

  Photon Shader by SixthSurge

  program/c14_color_grading:
  Apply bloom, color grading and tone mapping then convert to rec. 709

  Devils Den Shaders (20/11/2026): o vertice tambem le, uma vez por quadro, a sonda da neblina (o colortex15) e o mapa de luz do
  jogo, e passa ao fragmento a neblina da Atmosfera, o ceu fechado dos raios secos e os fatores da noite
  (include/devilsden/atmosfera.glsl).

--------------------------------------------------------------------------------
*/

#include "/include/global.glsl"

out vec2 uv;

#if defined WORLD_OVERWORLD && !defined DISTANT_HORIZONS && (defined DD_NEBLINA || defined DD_CEU_FECHADO || defined DD_NOITE || defined DD_BRILHO_DO_JOGO || defined DD_CEU_DO_NETHER)
	#define DD_ATIVO
#endif

#ifdef DD_ATIVO
flat out vec4 dd_neblina;     // o comeco, o fim, a forca (0..1) da neblina da Atmosfera; o alcance do jogo
flat out vec3 dd_neblina_cor; // a cor da neblina do jogo, na tela (sRGB)
flat out vec4 dd_ceu;         // o ceu fechado (0..1), o fator do mundo, o fator do ceu, 0

uniform sampler2D colortex15;  // a sonda da neblina (o gbuffers_skybasic)
uniform sampler2D dd_lightmap; // o mapa de luz do jogo (customTexture)

uniform float sunAngle;
uniform float rainStrength;
uniform float thunderStrength;
uniform float screenBrightness;
uniform float nightVision;
uniform float darknessFactor;
uniform float far;
uniform int isEyeInWater;
uniform float time_midnight;

#include "/include/devilsden/atmosfera.glsl"
#endif

void main() {
	uv = gl_MultiTexCoord0.xy;

#ifdef DD_ATIVO
	float alcance = max(far, 32.0);

	// A neblina da Atmosfera: so quando o fim fica bem antes do alcance (o jogo sem efeito fecha no alcance), fora da agua e da lava
	float inicio = texelFetch(colortex15, ivec2(0, 0), 0).x;
	float fim    = texelFetch(colortex15, ivec2(1, 0), 0).x;
	dd_neblina_cor = vec3(
		texelFetch(colortex15, ivec2(2, 0), 0).x,
		texelFetch(colortex15, ivec2(3, 0), 0).x,
		texelFetch(colortex15, ivec2(4, 0), 0).x
	);
	float forca = 0.0;
	#ifdef DD_NEBLINA
	if (isEyeInWater == 0 && fim > 0.5 && fim == fim) forca = linear_step(0.95 * alcance, 0.80 * alcance, fim);
	#endif
	dd_neblina = vec4(max(inicio, 0.0), max(fim, 0.5), forca, alcance);
	dd_neblina_cor = clamp(dd_neblina_cor, 0.0, 1.0);

	// O ceu fechado dos raios secos e o brilho do jogo (o mapa de luz)
	float f_esperado = dd_sky_darken_esperado(sunAngle, rainStrength, thunderStrength);
	float f_lido = (nightVision > 0.0 || darknessFactor > 0.0) ? -1.0 : dd_sky_darken_lido(dd_lightmap, screenBrightness);

	float nublado = 0.0;
	#ifdef DD_CEU_FECHADO
	nublado = dd_nublado(f_lido, f_esperado);
	#endif

	float f_agora = (nublado > 0.0 && f_lido >= 0.0) ? f_lido : f_esperado;
	#ifdef DD_BRILHO_DO_JOGO
	float g_agora = (nightVision > 0.0 || darknessFactor > 0.0) ? 0.5 : screenBrightness;
	#else
	float g_agora = 0.5;
	#endif
	float mul_mundo = dd_mul_do_jogo(f_agora, g_agora, f_esperado);
	float mul_ceu = 1.0;

	#ifdef DD_NOITE
	mul_mundo *= mix(1.0, DD_NOITE_CHAO, time_midnight);
	mul_ceu   *= mix(1.0, DD_NOITE_CEU,  time_midnight);
	#endif

	dd_ceu = vec4(nublado, mul_mundo, mul_ceu, 0.0);
	#ifdef DD_CEU_DO_NETHER
	dd_ceu.x = 1.0; // o Topo do Nether: o ceu fechado sempre ligado (o ceu e' o do jogo); o nublado segue no f_agora acima
	#endif
#endif

	gl_Position = vec4(gl_Vertex.xy * 2.0 - 1.0, 0.0, 1.0);
}
