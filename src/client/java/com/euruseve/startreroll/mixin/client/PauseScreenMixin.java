package com.euruseve.startreroll.mixin.client;

import com.euruseve.startreroll.config.StartRerollConfig;
import com.euruseve.startreroll.gui.TextureButton;
import com.euruseve.startreroll.mixin.client.accessor.CreateWorldScreenInvoker;
import com.euruseve.startreroll.mixin.client.accessor.MinecraftServerAccessor;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("startreroll", "textures/sprites/reroll.png");

    protected PauseScreenMixin() {
        super(Component.empty());
    }

    @Inject(method = "createPauseMenu", at = @At("TAIL"))
    private void addRerollButton(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();

        Button disconnectButton = this.children().stream()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .filter(button -> button.getMessage().equals(CommonComponents.disconnectButtonLabel(mc.isLocalServer())))
                .findFirst()
                .orElse(null);
        if (disconnectButton == null) return;

        int btnSize = 20;
        int x = disconnectButton.getX() + disconnectButton.getWidth() + 4;
        int y = disconnectButton.getY();

        TextureButton rerollButton = new TextureButton(x, y, btnSize, TEXTURE, 14, 14,
                btn -> rerollWorld(mc));

        boolean isSingleplayer = mc.hasSingleplayerServer();
        IntegratedServer server = mc.getSingleplayerServer();
        boolean isLan = server != null && server.isPublished();

        if (!isSingleplayer) {
            rerollButton.active = false;
            rerollButton.setTooltip(Tooltip.create(Component.literal("Only available in singleplayer")));
        } else if (isLan) {
            rerollButton.active = false;
            rerollButton.setTooltip(Tooltip.create(Component.literal("Not available while open to LAN")));
        } else {
            StartRerollConfig.RerollDelay delay = StartRerollConfig.getDelay();
            boolean withinTime = true;

            if (delay != StartRerollConfig.RerollDelay.ALWAYS && mc.player != null) {
                int playedTicks = mc.player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
                int playedSeconds = playedTicks / 20;
                withinTime = playedSeconds <= delay.seconds;
            }

            if (withinTime) {
                rerollButton.active = true;
                rerollButton.setTooltip(Tooltip.create(Component.literal("Reroll World")));
            } else {
                rerollButton.active = false;
                rerollButton.setTooltip(Tooltip.create(Component.literal("Reroll time has passed")));
            }
        }

        this.addRenderableWidget(rerollButton);
    }

    private void rerollWorld(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || server.isPublished()) return;

        LevelStorageSource.LevelStorageAccess levelAccess =
                ((MinecraftServerAccessor) server).getStorageSource();

        Pair<LevelSettings, WorldCreationContext> data;
        try {
            data = mc.createWorldOpenFlows().recreateWorldData(levelAccess);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        LevelSettings levelSettings = data.getFirst();
        WorldCreationContext context = data.getSecond();
        java.nio.file.Path worldDir = levelAccess.getLevelDirectory().path();

        mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);

        new Thread(() -> {
            while (mc.getSingleplayerServer() != null) {
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }
            try {
                java.nio.file.Files.walk(worldDir)
                        .sorted(java.util.Comparator.reverseOrder())
                        .map(java.nio.file.Path::toFile)
                        .forEach(java.io.File::delete);
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }).start();

        CreateWorldScreen createScreen = CreateWorldScreen.createFromExisting(
                mc,
                () -> mc.gui.setScreen(new TitleScreen()),
                levelSettings,
                context,
                null
        );
        createScreen.getUiState().setSeed("");
        createScreen.init(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        ((CreateWorldScreenInvoker) createScreen).invokeOnCreate();
    }
}