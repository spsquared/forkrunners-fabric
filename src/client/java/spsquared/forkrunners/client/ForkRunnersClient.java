package spsquared.forkrunners.client;

import net.fabricmc.api.ClientModInitializer;
import spsquared.forkrunners.client.network.FRClientNetworking;

public class ForkRunnersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		FRClientNetworking.init();
	}
}