package com.exiledradio.scorelegacy.client;

import com.exiledradio.scorelegacy.SophisticatedCoreLegacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketCloseWindow;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Keeps the player's inventory in step with the server when a mod's screen fails to open.
 *
 * <p>Forge opens a modded screen on the client by asking the mod's GUI handler for it, then
 * stamps the server's window id on whatever container the player has open. When the handler
 * returns nothing (its client copy of the backpack or block isn't there) or throws, that
 * container is the player's own inventory. From then on every click in the inventory goes out
 * under a window the server has already moved past, so it is ignored and the item snaps back,
 * and the server's updates for the real window land in the 46-slot inventory and crash the
 * client. It lasts until the player relogs.
 *
 * <p>So each mod's client GUI handler is wrapped: a missing screen leaves a placeholder
 * container open for Forge to stamp instead, and on the next tick the server is told to close
 * that window and the player's inventory is put back. This covers every mod, not only ours.
 */
public final class FailedGuiGuard {

    private FailedGuiGuard() {}

    /** Wraps every registered client GUI handler. Call once all mods have registered theirs. */
    @SuppressWarnings("unchecked")
    public static void install() {
        try {
            Field field = NetworkRegistry.class.getDeclaredField("clientGuiHandlers");
            field.setAccessible(true);
            Map<ModContainer, IGuiHandler> handlers = (Map<ModContainer, IGuiHandler>) field.get(NetworkRegistry.INSTANCE);
            for (Map.Entry<ModContainer, IGuiHandler> entry : handlers.entrySet()) {
                if (!(entry.getValue() instanceof GuardedHandler)) {
                    entry.setValue(new GuardedHandler(entry.getKey(), entry.getValue()));
                }
            }
        } catch (Exception e) {
            SophisticatedCoreLegacy.LOGGER.warn("Could not guard mod GUI handlers; a screen that fails to open "
                    + "can still leave the inventory out of sync", e);
        }
        MinecraftForge.EVENT_BUS.register(new FailedGuiGuard());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null) {
            return;
        }
        if (player.openContainer instanceof Placeholder) {
            Placeholder placeholder = (Placeholder) player.openContainer;
            if (placeholder.windowId == 0) {
                // Not an open from the server (a mod opened a client-only screen and got none):
                // nothing was stamped, so whatever was open before still is.
                player.openContainer = placeholder.previous;
                return;
            }
            closeOnServer(player, placeholder.windowId);
            player.openContainer = player.inventoryContainer;
            player.sendStatusMessage(new TextComponentTranslation("message.scorelegacy.gui_failed", placeholder.modName), true);
        } else if (player.inventoryContainer.windowId != 0 && player.openContainer == player.inventoryContainer) {
            // Stamped some other way (a handler registered after we wrapped them all).
            SophisticatedCoreLegacy.LOGGER.warn("The player's inventory was left as window {} after a screen failed "
                    + "to open; closing it so the inventory stays in sync", player.inventoryContainer.windowId);
            closeOnServer(player, player.inventoryContainer.windowId);
            player.inventoryContainer.windowId = 0;
        }
    }

    /** The server closes whatever it has open for us, which is the screen we never showed. */
    private static void closeOnServer(EntityPlayerSP player, int windowId) {
        player.connection.sendPacket(new CPacketCloseWindow(windowId));
    }

    private static final class GuardedHandler implements IGuiHandler {
        private final ModContainer mod;
        private final IGuiHandler handler;

        GuardedHandler(ModContainer mod, IGuiHandler handler) {
            this.mod = mod;
            this.handler = handler;
        }

        @Nullable
        @Override
        public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
            return this.handler.getServerGuiElement(id, player, world, x, y, z);
        }

        @Nullable
        @Override
        public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
            Object gui;
            try {
                gui = this.handler.getClientGuiElement(id, player, world, x, y, z);
            } catch (RuntimeException e) {
                SophisticatedCoreLegacy.LOGGER.error("{} threw while building its screen {} at {}, {}, {}",
                        this.mod.getModId(), id, x, y, z, e);
                gui = null;
            }
            if (gui == null && player == Minecraft.getMinecraft().player) {
                SophisticatedCoreLegacy.LOGGER.warn("{} gave the client no screen for its GUI {} at {}, {}, {}; "
                        + "closing it on the server so the inventory stays in sync", this.mod.getModId(), id, x, y, z);
                player.openContainer = new Placeholder(player.openContainer, this.mod.getName());
            }
            return gui;
        }
    }

    /**
     * Stands in for the screen that never opened, so Forge stamps its window id here rather than
     * on the player's inventory. Whatever the server sends for that window before it closes is
     * dropped.
     */
    private static final class Placeholder extends Container {
        final Container previous;
        final String modName;

        Placeholder(Container previous, String modName) {
            this.previous = previous;
            this.modName = modName;
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }

        @Override
        public void putStackInSlot(int slotId, ItemStack stack) {
        }

        @Override
        public void setAll(List<ItemStack> stacks) {
        }
    }
}
