package net.fernyam.chaosmania.gui.custom.base;

import net.fernyam.chaosmania.gui.custom.MainSettingScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.List;

public abstract class BaseScrollingList<T, E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {
    protected final MainSettingScreen parent;
    protected static final int DEFAULT_SLOT_HEIGHT = 55;

    private final java.util.Map<Integer, Integer> slotHeights = new java.util.HashMap<>();
    @Nullable
    private E hoveredEntry;

    // Храним состояние скроллинга отдельно
    private boolean isScrolling = false;

    public BaseScrollingList(MainSettingScreen parent, int x, int y, int width, int height) {
        super(parent.getMinecraft(), width, height, y, DEFAULT_SLOT_HEIGHT);
        this.parent = parent;
        this.setX(x);
    }

    public BaseScrollingList(MainSettingScreen parent, int x, int y, int width, int height, int slotHeight) {
        super(parent.getMinecraft(), width, height, y, slotHeight);
        this.parent = parent;
        this.setX(x);
    }

    public void setSlotHeight(int index, int height) {
        slotHeights.put(index, height);
    }

    protected int getSlotHeight(int index) {
        return slotHeights.getOrDefault(index, this.itemHeight);
    }

    @Override
    protected int getRowTop(int index) {
        int y = this.getY() + 4 - (int)this.getScrollAmount() + this.headerHeight;
        for (int i = 0; i < index; i++) {
            y += getSlotHeight(i);
        }
        return y;
    }

    @Override
    protected int getRowBottom(int index) {
        return getRowTop(index) + getSlotHeight(index);
    }

    @Override
    protected int getMaxPosition() {
        int totalHeight = this.headerHeight;
        for (int i = 0; i < this.getItemCount(); i++) {
            totalHeight += getSlotHeight(i);
        }
        return totalHeight;
    }

    @Override
    protected void renderListItems(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int i = this.getRowLeft();
        int j = this.getRowWidth();
        int k = this.itemHeight - 4;
        int l = this.getItemCount();

        this.hoveredEntry = this.getEntryAtPositionCustom(mouseX, mouseY);

        for(int i1 = 0; i1 < l; ++i1) {
            int j1 = this.getRowTop(i1);
            int k1 = this.getRowBottom(i1);
            if (k1 >= this.getY() && j1 <= this.getBottom()) {
                this.renderItem(guiGraphics, mouseX, mouseY, partialTick, i1, i, j1, j, k);
            }
        }
    }

    @Nullable
    private E getEntryAtPositionCustom(double mouseX, double mouseY) {
        int i = this.getRowWidth() / 2;
        int j = this.getX() + this.width / 2;
        int k = j - i;
        int l = j + i;

        if (mouseX < (double)k || mouseX > (double)l) {
            return null;
        }

        double relativeY = mouseY - (double)this.getY() - 4 + this.getScrollAmount() - this.headerHeight;

        if (relativeY < 0) {
            return null;
        }

        int accumulatedHeight = 0;
        for (int index = 0; index < this.getItemCount(); index++) {
            int slotHeight = getSlotHeight(index);
            accumulatedHeight += slotHeight;

            if (relativeY < accumulatedHeight) {
                return this.getEntry(index);
            }
        }

        return null;
    }

    @Nullable
    @Override
    protected E getHovered() {
        return this.hoveredEntry;
    }

    // Переопределяем метод для обновления состояния скроллинга
    @Override
    protected void updateScrollingState(double mouseX, double mouseY, int button) {
        this.isScrolling = button == 0 &&
                mouseX >= (double)this.getScrollbarPosition() &&
                mouseX < (double)(this.getScrollbarPosition() + 6);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.isValidMouseClick(button)) {
            return false;
        }

        this.updateScrollingState(mouseX, mouseY, button);

        if (!this.isMouseOver(mouseX, mouseY)) {
            return false;
        }

        E entry = this.getEntryAtPositionCustom(mouseX, mouseY);
        if (entry != null) {
            if (entry.mouseClicked(mouseX, mouseY, button)) {
                this.setFocused(entry);
                this.setDragging(true);
                return true;
            }
        } else {
            int rowLeft = this.getX() + this.width / 2 - this.getRowWidth() / 2;
            int relativeX = (int)(mouseX - (double)rowLeft);
            int relativeY = (int)(mouseY - (double)this.getY()) + (int)this.getScrollAmount() - 4;
            if (this.clickedHeader(relativeX, relativeY)) {
                return true;
            }
        }

        return this.isScrolling;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        } else if (button == 0 && this.isScrolling) {
            if (mouseY < (double)this.getY()) {
                this.setScrollAmount(0.0);
            } else if (mouseY > (double)this.getBottom()) {
                this.setScrollAmount((double)this.getMaxScroll());
            } else {
                double d0 = (double)Math.max(1, this.getMaxScroll());
                int i = this.height;
                int j = Mth.clamp((int)((float)(i * i) / (float)this.getMaxPosition()), 32, i - 8);
                double d1 = Math.max(1.0, d0 / (double)(i - j));
                this.setScrollAmount(this.getScrollAmount() + dragY * d1);
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.setScrollAmount(this.getScrollAmount() - scrollY * (double)this.itemHeight / 2.0);
        return true;
    }

    public void clearSlotHeights() {
        slotHeights.clear();
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.getX() + this.width - 6;
    }

    public abstract void updateEntries(List<T> entries);
}