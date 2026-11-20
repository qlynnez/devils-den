package com.devilsden.dev.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class DevilsDenDevClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(ExecutorRoteiro::iniciarSeHouver);
		ClientTickEvents.START_CLIENT_TICK.register(ExecutorRoteiro::ignorarTecladoEMouse);
		ClientTickEvents.END_CLIENT_TICK.register(ExecutorRoteiro::tickGlobal);
		GanchosDaE1.registrar();
	}
}
