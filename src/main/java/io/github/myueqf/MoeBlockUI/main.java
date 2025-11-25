package io.github.myueqf.MoeBlockUI;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import javax.swing.*;

public class main implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            SwingUtilities.invokeLater(() -> {
                ServerGui gui = new ServerGui(server);
                gui.setVisible(true);
            });
        });
    }
}
