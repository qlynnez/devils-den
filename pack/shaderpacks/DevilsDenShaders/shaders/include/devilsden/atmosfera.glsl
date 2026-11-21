#if !defined INCLUDE_DEVILSDEN_ATMOSFERA
#define INCLUDE_DEVILSDEN_ATMOSFERA

/*
--------------------------------------------------------------------------------

  Devils Den Shaders (o fork do Photon b7a374182227, MIT; ver CREDITOS.txt)

  include/devilsden/atmosfera.glsl (Devils Den, 20/11/2026):
  A Atmosfera do Devils Den debaixo do shader e a noite pelo alvo medido sem shader.

  - A SONDA DA NEBLINA. O Iris 1.7.6 so passa o fogStart, o fogEnd e o fogColor aos programas gbuffers (os composites recebem o
    FogMode.OFF: o CompositeRenderer e o FinalPassRenderer). O gbuffers_skybasic (vazio no Photon) grava os 5 numeros nos pixels
    (0..4, 0) do colortex15 (o buffer da profundidade do Distant Horizons, que o Devils Den nao usa). O ceu do jogo se desenha com a
    neblina FOG_SKY: o fim e a cor sao os mesmos do terreno (o NeblinaMixin da Atmosfera muda os dois modos); o comeco, ao ar livre,
    e 0 (no terreno, 5% do fim), e debaixo de teto e a distancia ate o ceu aberto nos dois.
  - O MAPA DE LUZ DO JOGO (customTexture.dd_lightmap = minecraft:dynamic/lightmap_1, o LightmapMarker do Iris). O texel (bloco 0,
    ceu 15) e a conta do LightTexture.updateLightTexture do 1.20.1: o vetor (f, f, 1) puxado 35% para o branco, vezes f*0,95+0,05,
    puxado 4% para o cinza 0,75, a curva do brilho do jogador (1 - (1-x)^4, misturada pelo gamma) e outros 4% para o cinza. A razao
    vermelho/azul antes da curva e 0,65 f + 0,35: da o getSkyDarken de verdade (f), que o CeuNubladoMixin (os raios secos) baixa em
    ate 25%, sem depender do clarao do raio (o f*0,95+0,05 vira 1 no clarao e some na razao).
  - A NOITE. O escuro sem shader e o mapa de luz (e o brilho do jogador). O shader casa com o alvo medido (a rua a meia-noite no
    Minimo, no brilho 0,5) por dois fatores calibrados (DD_NOITE_CHAO e DD_NOITE_CEU) e segue o brilho do jogador pela mesma conta
    do jogo (o 1,0 clareia como sem shader).

--------------------------------------------------------------------------------
*/

// O cinza para onde o jogo puxa o mapa de luz (LightTexture: lerp(0.75, 0.04)), antes e depois da curva do brilho
float dd_lm_pos(float v, float gama) {
	float x = clamp(v * 0.96 + 0.03, 0.0, 1.0);
	float u = 1.0 - x;
	float sem_gama = 1.0 - u * u * u * u; // o notGamma do jogo
	float y = mix(x, sem_gama, max(gama, 0.0));
	return clamp(y * 0.96 + 0.03, 0.0, 1.0);
}

// O contrario do dd_lm_pos: do valor do texel (0..1) e do gamma ao valor antes da curva (Newton; a curva e crescente)
float dd_lm_inv(float w, float gama) {
	float y = (w - 0.03) / 0.96;
	float x = clamp(y, 0.0, 1.0);
	for (int i = 0; i < 6; ++i) {
		float u = 1.0 - x;
		float h = (1.0 - gama) * x + gama * (1.0 - u * u * u * u) - y;
		float dh = (1.0 - gama) + 4.0 * gama * u * u * u;
		x = clamp(x - h / max(dh, 1e-3), 0.0, 1.0);
	}
	return (x - 0.03) / 0.96;
}

// O getSkyDarken do jogo sem o ceu fechado (ClientLevel.getSkyDarken do 1.20.1): a hora, a chuva e a trovoada.
// O Iris: sunAngle = timeOfDay + 0,25 (o CelestialUniforms.getSunAngle).
float dd_sky_darken_esperado(float sun_angle, float chuva, float trovoada) {
	float t = fract(sun_angle - 0.25);
	float f = 1.0 - (cos(t * 6.28318531) * 2.0 + 0.2);
	f = 1.0 - clamp(f, 0.0, 1.0);
	f *= 1.0 - chuva * 5.0 / 16.0;
	f *= 1.0 - trovoada * 5.0 / 16.0;
	return f * 0.8 + 0.2;
}

// O texel (ceu 15, bloco 0) do mapa de luz do jogo, o vermelho e o azul, para o getSkyDarken f e o gamma g (sem o clarao do raio)
vec2 dd_lm_ceu15(float f, float g) {
	float f1 = f * 0.95 + 0.05;
	return vec2(dd_lm_pos((0.65 * f + 0.35) * f1, g), dd_lm_pos(f1, g));
}

// O getSkyDarken de verdade, lido no mapa de luz do jogo (o texel do ceu 15; a linha 15 ou a 0, a que tiver o azul maior: o texel
// (bloco 0, ceu 0) e o mais escuro do mapa, e a orientacao da textura nao precisa ser adivinhada). Devolve -1 se nao der para ler.
float dd_sky_darken_lido(sampler2D mapa, float g) {
	vec4 a = texelFetch(mapa, ivec2(0, 15), 0);
	vec4 b = texelFetch(mapa, ivec2(0, 0), 0);
	vec4 t = max_of(a.rgb) >= max_of(b.rgb) ? a : b;
	float r = dd_lm_inv(t.r, g);
	float z = dd_lm_inv(t.b, g);
	float maior = max(r, z);
	if (maior < 0.05) return -1.0;
	float razao = min(r, z) / maior; // = 0,65 f + 0,35 (o azul e o maior; a ordem dos canais nao importa)
	return clamp((razao - 0.35) / 0.65, 0.0, 1.0);
}

// A forca do ceu fechado dos raios secos (0..1): o CeuNubladoMixin multiplica o getSkyDarken por 1 - 0,25 n.
// A zona morta cresce a noite (o f pequeno, o 8 bits do texel erra mais).
float dd_nublado(float f_lido, float f_esperado) {
	if (f_lido < 0.0) return 0.0;
	float n = (1.0 - f_lido / max(f_esperado, 1e-3)) / 0.25;
	float zona = mix(0.10, 0.40, clamp((0.6 - f_esperado) / 0.35, 0.0, 1.0));
	return clamp((n - zona) / (1.0 - zona), 0.0, 1.0);
}

// Quanto o mundo do jogo clareia ou escurece agora contra o padrao (o brilho 0,5 sem o ceu fechado), no texel do ceu 15. O mapa de
// luz multiplica a cor na tela; no shader, a luma media da rua a noite seguiu o HDR^(1/1,42) (a 1a rodada, 21/11/2026: o HDR x2,26
// deu a rua x1,77): o expoente 1,45 leva a razao da tela do jogo ao HDR.
float dd_mul_do_jogo(float f_agora, float g_agora, float f_padrao) {
	vec2 agora  = dd_lm_ceu15(f_agora, g_agora);
	vec2 padrao = dd_lm_ceu15(f_padrao, 0.5);
	float q = (agora.x + agora.y) / max(padrao.x + padrao.y, 1e-3);
	return pow(q, 1.45);
}

// A neblina do jogo (o fog.glsl do 1.20.1: o linear_fog com o smoothstep)
float dd_neblina_do_jogo(float d, float inicio, float fim) {
	if (d <= inicio) return 0.0;
	return d < fim ? smoothstep(inicio, fim, d) : 1.0;
}

#endif // INCLUDE_DEVILSDEN_ATMOSFERA
