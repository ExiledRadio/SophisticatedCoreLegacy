package com.exiledradio.scorelegacy.client.gui.utils;

import com.exiledradio.scorelegacy.common.gui.StorageContainerBase;
import net.minecraft.client.gui.Gui;
import net.minecraft.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/**
 * Storage screens taller than the window show only as many storage rows as fit and scroll the
 * rest, as the original's 1.20 screens do. Everything is client side: hidden slots are moved off
 * screen, and the slots below the storage (player inventory, upgrades) move up by the rows that
 * are hidden. The container and the server never see a difference.
 */
public class StorageSlotScroller {
    /** Everything in a storage screen except the storage rows: title, player inventory, borders. */
    public static final int HEIGHT_WITHOUT_STORAGE_SLOTS = 114;
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int SCROLLBAR_TRACK_COLOR = 0xFF8B8B8B;
    private static final int SCROLLBAR_THUMB_COLOR = 0xFFDDDDDD;
    private static final int SCROLLBAR_THUMB_SHADOW_COLOR = 0xFF555555;

    private final List<Slot> storageSlots;
    private final int[] storageX;
    private final int[] storageY;
    private final List<Slot> slotsBelow;
    private final int[] belowY;
    private final int slotsOnLine;
    private final int totalRows;
    private int visibleRows;
    private int firstRow = 0;

    /**
     * Call once, from the screen's constructor, before anything moves the slots: the positions
     * the container gave them are what the scroller works from.
     */
    public StorageSlotScroller(List<Slot> storageSlots, List<Slot> slotsBelow, int slotsOnLine, int totalRows) {
        this.storageSlots = new ArrayList<>(storageSlots);
        this.slotsBelow = new ArrayList<>(slotsBelow);
        this.slotsOnLine = Math.max(1, slotsOnLine);
        this.totalRows = totalRows;
        visibleRows = totalRows;
        storageX = new int[this.storageSlots.size()];
        storageY = new int[this.storageSlots.size()];
        for (int i = 0; i < storageX.length; i++) {
            storageX[i] = this.storageSlots.get(i).xPos;
            storageY[i] = this.storageSlots.get(i).yPos;
        }
        belowY = new int[this.slotsBelow.size()];
        for (int i = 0; i < belowY.length; i++) {
            belowY[i] = this.slotsBelow.get(i).yPos;
        }
    }

    /** Works out how many rows fit in a window this tall and lays the slots out for it. */
    public void update(int screenHeight) {
        visibleRows = Math.max(1, Math.min(totalRows, (screenHeight - HEIGHT_WITHOUT_STORAGE_SLOTS) / 18));
        firstRow = Math.max(0, Math.min(firstRow, getMaxFirstRow()));
        layOut();
    }

    public boolean isScrolling() {
        return visibleRows < totalRows;
    }

    public int getVisibleRows() {
        return visibleRows;
    }

    /** How much shorter the screen is than it would be with every row shown. */
    public int getHiddenHeight() {
        return (totalRows - visibleRows) * 18;
    }

    /** Scrolls by rows (negative is up). Returns true if the view moved. */
    public boolean scroll(int rows) {
        int newFirstRow = Math.max(0, Math.min(firstRow + rows, getMaxFirstRow()));
        if (newFirstRow == firstRow) {
            return false;
        }
        firstRow = newFirstRow;
        layOut();
        return true;
    }

    private int getMaxFirstRow() {
        return Math.max(0, totalRows - visibleRows);
    }

    private void layOut() {
        for (int i = 0; i < storageSlots.size(); i++) {
            Slot slot = storageSlots.get(i);
            int row = i / slotsOnLine - firstRow;
            if (row < 0 || row >= visibleRows) {
                slot.xPos = StorageContainerBase.DISABLED_SLOT_X_POS;
                slot.yPos = storageY[i];
            } else {
                slot.xPos = storageX[i];
                slot.yPos = storageY[i] - firstRow * 18;
            }
        }
        int hiddenHeight = getHiddenHeight();
        for (int i = 0; i < slotsBelow.size(); i++) {
            Slot slot = slotsBelow.get(i);
            slot.yPos = belowY[i] - hiddenHeight;
        }
    }

    /** Slot backgrounds for the visible storage slots; the texture must already be bound. */
    public void drawSlotBackgrounds(int guiLeft, int guiTop) {
        for (Slot slot : storageSlots) {
            if (slot.xPos != StorageContainerBase.DISABLED_SLOT_X_POS) {
                Gui.drawModalRectWithCustomSizedTexture(guiLeft + slot.xPos - 1, guiTop + slot.yPos - 1, 0, 0, 18, 18, 256, 256);
            }
        }
    }

    /** A thin scroll bar in the screen's right border, beside the storage rows. */
    public void drawScrollbar(int x, int top) {
        if (!isScrolling()) {
            return;
        }
        int trackHeight = visibleRows * 18;
        Gui.drawRect(x, top, x + SCROLLBAR_WIDTH, top + trackHeight, SCROLLBAR_TRACK_COLOR);
        int thumbHeight = Math.max(8, trackHeight * visibleRows / totalRows);
        int thumbTop = top + (trackHeight - thumbHeight) * firstRow / getMaxFirstRow();
        Gui.drawRect(x, thumbTop, x + SCROLLBAR_WIDTH, thumbTop + thumbHeight, SCROLLBAR_THUMB_SHADOW_COLOR);
        Gui.drawRect(x, thumbTop, x + SCROLLBAR_WIDTH - 1, thumbTop + thumbHeight - 1, SCROLLBAR_THUMB_COLOR);
    }

    /** Clicking or dragging on the scroll bar's track jumps there. Returns true if the point is on it. */
    public boolean scrollTo(int mouseX, int mouseY, int x, int top) {
        if (!isScrolling() || mouseX < x - 1 || mouseX > x + SCROLLBAR_WIDTH || mouseY < top || mouseY >= top + visibleRows * 18) {
            return false;
        }
        int row = (mouseY - top) * (getMaxFirstRow() + 1) / (visibleRows * 18);
        scroll(row - firstRow);
        return true;
    }

    public static int getScrollbarWidth() {
        return SCROLLBAR_WIDTH;
    }
}
