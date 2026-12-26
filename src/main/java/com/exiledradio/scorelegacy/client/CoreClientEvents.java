package com.exiledradio.scorelegacy.client;

import com.exiledradio.scorelegacy.SophisticatedCoreLegacy;
import com.exiledradio.scorelegacy.client.gui.StorageScreenBase;
import com.exiledradio.scorelegacy.common.gui.StorageContainerBase;
import com.exiledradio.scorelegacy.init.ModFluids;
import com.exiledradio.scorelegacy.upgrades.battery.BatteryUpgradeContainer;
import com.exiledradio.scorelegacy.upgrades.tank.TankUpgradeContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Sprites Core's GUI and fluids draw from the block atlas, and first pick of the mouse wheel on storage screens. */
@Mod.EventBusSubscriber(modid = SophisticatedCoreLegacy.MODID, value = Side.CLIENT)
public final class CoreClientEvents {
    private CoreClientEvents() {}

    /**
     * JEI takes the wheel anywhere in its item list's rectangle, also where an open upgrade tab covers it
     * (it asks for exclusion areas on clicks, not on scrolling), and cancels the event before the screen
     * sees it. So over our own controls the wheel is ours first, canceled or not.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void scrollStorageScreen(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (event.getGui() instanceof StorageScreenBase && ((StorageScreenBase) event.getGui()).handleWheel()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void registerSprites(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) {
            return;
        }
        event.getMap().registerSprite(new ResourceLocation(StorageContainerBase.EMPTY_UPGRADE_SLOT_SPRITE));
        event.getMap().registerSprite(new ResourceLocation(TankUpgradeContainer.EMPTY_TANK_INPUT_SLOT_SPRITE));
        event.getMap().registerSprite(new ResourceLocation(TankUpgradeContainer.EMPTY_TANK_OUTPUT_SLOT_SPRITE));
        event.getMap().registerSprite(new ResourceLocation(BatteryUpgradeContainer.EMPTY_BATTERY_INPUT_SLOT_SPRITE));
        event.getMap().registerSprite(new ResourceLocation(BatteryUpgradeContainer.EMPTY_BATTERY_OUTPUT_SLOT_SPRITE));
        event.getMap().registerSprite(ModFluids.XP_STILL_TEXTURE);
        event.getMap().registerSprite(ModFluids.XP_FLOWING_TEXTURE);
    }
}
