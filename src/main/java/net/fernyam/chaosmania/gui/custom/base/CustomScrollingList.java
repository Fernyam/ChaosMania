package net.fernyam.chaosmania.gui.custom.base;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fernyam.chaosmania.gui.custom.MainSettingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class CustomScrollingList<T, E extends CustomScrollingList.Entry<E>> extends AbstractContainerWidget {

    // ========== КОНСТАНТЫ ДЛЯ РАЗМЕРОВ ==========
    protected static final int SCROLLBAR_WIDTH = 6;
    private static final int CONTENT_LEFT_OFFSET = 2;  // Отступ слева 2px

    // Спрайты скроллбара из ваниллы
    private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller");
    private static final ResourceLocation SCROLLER_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller_background");

    protected final MainSettingScreen parent;
    protected final Minecraft minecraft;
    protected final int defaultSlotHeight;

    protected final List<E> entries = new ArrayList<>();
    protected double scrollAmount = 0.0;
    protected boolean isScrolling = false;

    @Nullable
    protected E hoveredEntry = null;
    @Nullable
    protected E selectedEntry = null;

    private Map<Integer, Integer> slotHeights = new HashMap<>();

    public CustomScrollingList(MainSettingScreen parent, int x, int y, int width, int height, int defaultSlotHeight) {
        super(x, y, width, height, Component.empty());
        this.parent = parent;
        this.minecraft = parent.getMinecraft();
        this.defaultSlotHeight = defaultSlotHeight;
    }

    // ========== МЕТОДЫ УПРАВЛЕНИЯ ВЫСОТАМИ ==========

    public void setSlotHeight(int index, int height) {
        slotHeights.put(index, height);
    }

    protected int getSlotHeight(int index) {
        return slotHeights.getOrDefault(index, defaultSlotHeight);
    }

    public void clearSlotHeights() {
        slotHeights.clear();
    }

    // ========== МЕТОДЫ УПРАВЛЕНИЯ ЗАПИСЯМИ ==========

    public void clearEntries() {
        entries.clear();
        hoveredEntry = null;
        selectedEntry = null;
    }

    public void addEntry(E entry) {
        entries.add(entry);
        entry.list = this;
    }

    protected E getEntry(int index) {
        return entries.get(index);
    }

    public int getItemCount() {
        return entries.size();
    }

    // ========== ВЫЧИСЛЕНИЕ ПОЗИЦИЙ ==========

    protected int getRowTop(int index) {
        int y = this.getY() + 4 - (int)this.scrollAmount;
        for (int i = 0; i < index; i++) {
            y += getSlotHeight(i);
        }
        return y;
    }

    protected int getRowBottom(int index) {
        return getRowTop(index) + getSlotHeight(index);
    }

    protected int getMaxPosition() {
        int totalHeight = 0;
        for (int i = 0; i < getItemCount(); i++) {
            totalHeight += getSlotHeight(i);
        }
        return totalHeight + 8;
    }

    public int getMaxScroll() {
        return Math.max(0, getMaxPosition() - this.height);
    }

    public double getScrollAmount() {
        return scrollAmount;
    }

    public void setScrollAmount(double scroll) {
        this.scrollAmount = Mth.clamp(scroll, 0.0, (double)getMaxScroll());
    }

    // ✅ Ширина Entry: от левого отступа до скроллбара
    protected int getRowWidth() {
        return this.width - CONTENT_LEFT_OFFSET - SCROLLBAR_WIDTH;
    }

    // ✅ Левая граница Entry: отступ 2px от левой границы
    protected int getRowLeft() {
        return this.getX() + CONTENT_LEFT_OFFSET;
    }

    // ✅ Скроллбар прижат к правой границе (без отступа)
    protected int getScrollbarPosition() {
        return this.getX() + this.width - SCROLLBAR_WIDTH;
    }

    // ========== ОПРЕДЕЛЕНИЕ ЭЛЕМЕНТА ПОД КУРСОРОМ ==========

    @Nullable
    protected E getEntryAtPosition(double mouseX, double mouseY) {
        if (getItemCount() == 0) return null;

        int rowLeft = getRowLeft();
        int rowWidth = getRowWidth();

        // Проверяем попадание в область контента
        if (mouseX < rowLeft || mouseX > rowLeft + rowWidth) {
            return null;
        }

        // Проверяем попадание в границы списка
        if (mouseY < this.getY() || mouseY > this.getY() + this.height) {
            return null;
        }

        // Вычисляем относительную позицию внутри списка
        double relativeY = mouseY - this.getY() - 4 + this.scrollAmount;
        if (relativeY < 0) return null;

        int accumulatedHeight = 0;
        for (int index = 0; index < getItemCount(); index++) {
            int slotHeight = getSlotHeight(index);
            accumulatedHeight += slotHeight;
            if (relativeY < accumulatedHeight) {
                return getEntry(index);
            }
        }

        return null;
    }

    // ========== ДОЧЕРНИЕ ЭЛЕМЕНТЫ ==========

    @Override
    public List<? extends GuiEventListener> children() {
        List<GuiEventListener> children = new ArrayList<>();
        for (E entry : entries) {
            children.addAll(entry.getChildren());
        }
        return children;
    }

    // ========== ОТРИСОВКА ==========

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Обновляем hovered элемент
        this.hoveredEntry = this.isMouseOver(mouseX, mouseY) ? this.getEntryAtPosition(mouseX, mouseY) : null;

        // Рисуем фон
        renderBackground(guiGraphics);

        // ✅ Обрезка: от левого отступа до скроллбара
        int scissorX = this.getX() + CONTENT_LEFT_OFFSET;
        int scissorY = this.getY();
        int scissorWidth = this.width - CONTENT_LEFT_OFFSET - SCROLLBAR_WIDTH;
        int scissorHeight = this.height;

        guiGraphics.enableScissor(scissorX, scissorY, scissorX + scissorWidth, scissorY + scissorHeight);

        // Рисуем элементы внутри обрезанной области
        renderEntries(guiGraphics, mouseX, mouseY, partialTick);

        // Отключаем обрезку
        guiGraphics.disableScissor();

        // Рисуем скроллбар (поверх всего, прижат к правой границе)
        renderScrollbar(guiGraphics);

        // Рисуем разделители (границы)
        renderSeparators(guiGraphics);
    }

    protected void renderBackground(GuiGraphics guiGraphics) {
        // Черный фон
        guiGraphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), 0xFF000000);
    }

    protected void renderEntries(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int itemCount = getItemCount();
        int rowLeft = getRowLeft();
        int rowWidth = getRowWidth();

        for (int i = 0; i < itemCount; i++) {
            int top = getRowTop(i);
            int bottom = getRowBottom(i);
            int slotHeight = getSlotHeight(i);

            // Проверяем видимость элемента
            if (bottom >= this.getY() && top <= this.getBottom()) {
                E entry = getEntry(i);
                boolean isHovered = entry == hoveredEntry;
                boolean isSelected = entry == selectedEntry;

                // Отрисовываем фон слота
                entry.renderBack(guiGraphics, i, top, rowLeft, rowWidth, slotHeight,
                        mouseX, mouseY, isHovered, isSelected, partialTick);

                // Отрисовываем содержимое слота
                entry.render(guiGraphics, i, top, rowLeft, rowWidth, slotHeight,
                        mouseX, mouseY, isHovered, isSelected, partialTick);
            }
        }
    }

    protected void renderScrollbar(GuiGraphics guiGraphics) {
        if (getMaxScroll() <= 0) {
            return;
        }

        int scrollbarX = getScrollbarPosition();

        // Вычисляем высоту ползунка
        int scrollbarHeight = (int)((float)(this.height * this.height) / (float)getMaxPosition());
        scrollbarHeight = Mth.clamp(scrollbarHeight, 32, this.height - 8);

        // Вычисляем позицию ползунка
        int scrollbarY = (int)this.getScrollAmount() * (this.height - scrollbarHeight) / this.getMaxScroll() + this.getY();
        if (scrollbarY < this.getY()) {
            scrollbarY = this.getY();
        }

        // Рисуем скроллбар
        RenderSystem.enableBlend();
        guiGraphics.blitSprite(SCROLLER_BACKGROUND_SPRITE, scrollbarX, this.getY(), SCROLLBAR_WIDTH, this.getHeight());
        guiGraphics.blitSprite(SCROLLER_SPRITE, scrollbarX, scrollbarY, SCROLLBAR_WIDTH, scrollbarHeight);
        RenderSystem.disableBlend();
    }

    protected void renderSeparators(GuiGraphics guiGraphics) {
        // Рисуем разделители как в ванилле
        RenderSystem.enableBlend();
        ResourceLocation topSeparator = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
        ResourceLocation bottomSeparator = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;

        guiGraphics.blit(topSeparator, this.getX(), this.getY() - 2, 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
        guiGraphics.blit(bottomSeparator, this.getX(), this.getBottom(), 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
        RenderSystem.disableBlend();
    }

    // ========== ОБРАБОТКА СОБЫТИЙ МЫШИ ==========

    protected void updateScrollingState(double mouseX, double mouseY, int button) {
        this.isScrolling = button == 0 && mouseX >= (double)this.getScrollbarPosition() &&
                mouseX < (double)(this.getScrollbarPosition() + SCROLLBAR_WIDTH);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.active || !this.visible) return false;

        this.updateScrollingState(mouseX, mouseY, button);

        if (!this.isMouseOver(mouseX, mouseY)) {
            return false;
        }

        E entry = getEntryAtPosition(mouseX, mouseY);
        if (entry != null) {
            if (entry.mouseClicked(mouseX, mouseY, button)) {
                this.setSelected(entry);
                return true;
            }
        }

        return this.isScrolling;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.isScrolling = false;

        E entry = getEntryAtPosition(mouseX, mouseY);
        if (entry != null) {
            return entry.mouseReleased(mouseX, mouseY, button);
        }

        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isScrolling) {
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
        }

        E entry = getEntryAtPosition(mouseX, mouseY);
        if (entry != null) {
            return entry.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.setScrollAmount(this.scrollAmount - scrollY * (double)this.defaultSlotHeight / 2.0);
        return true;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= (double)this.getX() && mouseX <= (double)this.getRight() &&
                mouseY >= (double)this.getY() && mouseY <= (double)this.getBottom();
    }

    public void setSelected(@Nullable E entry) {
        this.selectedEntry = entry;
    }

    @Nullable
    public E getSelected() {
        return selectedEntry;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        // Базовая реализация
    }

    public abstract void updateEntries(List<T> entries);

    // ========== ВНУТРЕННИЙ КЛАСС ENTRY ==========

    public abstract static class Entry<E extends Entry<E>> implements GuiEventListener, NarrationSupplier {
        protected CustomScrollingList<?, E> list;

        public abstract Component getNarration();

        public abstract void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height,
                                    int mouseX, int mouseY, boolean isHovered, boolean isSelected, float partialTick);

        public void renderBack(GuiGraphics guiGraphics, int index, int top, int left, int width, int height,
                               int mouseX, int mouseY, boolean isHovered, boolean isSelected, float partialTick) {
            if (isSelected) {
                guiGraphics.fill(left, top, left + width, top + height, 0x44FFFFFF);
            }
            if (isHovered) {
                guiGraphics.fill(left, top, left + width, top + height, 0x22FFFFFF);
            }
        }

        public List<? extends GuiEventListener> getChildren() {
            return List.of();
        }

        public void setFocused(boolean focused) {}
        public boolean isFocused() { return false; }
        public boolean mouseClicked(double mouseX, double mouseY, int button) { return true; }
        public boolean mouseReleased(double mouseX, double mouseY, int button) { return false; }
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) { return false; }

        @Override
        public void updateNarration(NarrationElementOutput narrationElementOutput) {
            narrationElementOutput.add(NarratedElementType.TITLE, this.getNarration());
        }
    }
}