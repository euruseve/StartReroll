package com.euruseve.startreroll.client;

import com.euruseve.startreroll.command.StartRerollCommand;
import net.fabricmc.api.ClientModInitializer;
import com.euruseve.startreroll.config.StartRerollConfig;

public class StartRerollClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        StartRerollConfig.load();
        StartRerollCommand.register();
    }
}
