package net.fernyam.chaosmania.gui.custom.scrolls;

import net.fernyam.chaosmania.gui.custom.MainSettingScreen;
import net.fernyam.chaosmania.gui.custom.base.CustomScrollingList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static net.fernyam.chaosmania.util.SettingsHelper.*;

public class ScrollingBlockList extends CustomScrollingList<MainSettingScreen.BlockEntry, ScrollingBlockList.BlockSlot> {

    private static final int SLOT_HEIGHT = 65;
    private static final int EXPANDED_SLOT_HEIGHT = 100;

    // Храним ID развернутых слотов
    private final Map<Integer, Boolean> expandedSlots = new HashMap<>();

    public ScrollingBlockList(MainSettingScreen parent, int x, int y, int width, int height) {
        super(parent, x, y, width, height, SLOT_HEIGHT);
    }

    @Override
    public void updateEntries(List<MainSettingScreen.BlockEntry> entries) {
        this.clearEntries();
        this.clearSlotHeights();
        this.expandedSlots.clear(); // Очищаем состояние при обновлении

        if (entries != null) {
            for (int i = 0; i < entries.size(); i++) {
                MainSettingScreen.BlockEntry entry = entries.get(i);

                // По умолчанию все слоты одинаковой высоты
                setSlotHeight(i, SLOT_HEIGHT);

                this.addEntry(new BlockSlot(parent, entry, i, this));
            }
        }
    }

    // Метод для переключения состояния слота
    public void toggleSlotExpanded(int index) {
        if (expandedSlots.containsKey(index) && expandedSlots.get(index)) {
            // Сворачиваем
            expandedSlots.put(index, false);
            setSlotHeight(index, SLOT_HEIGHT);
        } else {
            // Разворачиваем
            expandedSlots.put(index, true);
            setSlotHeight(index, EXPANDED_SLOT_HEIGHT);
        }
    }

    // Проверка, развернут ли слот
    public boolean isSlotExpanded(int index) {
        return expandedSlots.getOrDefault(index, false);
    }

    @Override
    protected void renderBackground(GuiGraphics guiGraphics) {
        guiGraphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), 0xFF656565);
    }

    public static class BlockSlot extends Entry<BlockSlot> {
        private final MainSettingScreen parent;
        private final MainSettingScreen.BlockEntry entry;
        private final int index;
        private final ScrollingBlockList list; // Ссылка на родительский список
        private final Button disablePlaceButton;
        private final Button disableBreakButton;
        private final Button disableRightClickButton;
        private final Button disableLeftClickButton;

        public BlockSlot(MainSettingScreen parent, MainSettingScreen.BlockEntry entry, int index, ScrollingBlockList list) {
            this.parent = parent;
            this.entry = entry;
            this.index = index;
            this.list = list;

            String blockId = BuiltInRegistries.BLOCK.getKey(entry.getBlock()).toString();
            String uuid = MainSettingScreen.getSelectedPlayer() != null ? MainSettingScreen.getSelectedPlayer().getUuid() : null;

            this.disablePlaceButton = Button.builder(
                            Component.literal(uuid != null && canPlaceBlock(uuid, blockId) ? "✔" : "✖"),
                            button -> {
                                if (uuid != null) {
                                    toggleBlockPlace(uuid, blockId);
                                    button.setMessage(Component.literal(canPlaceBlock(uuid, blockId) ? "✔" : "✖"));
                                }
                            }
                    ).bounds(0, 0, 20, 20)
                    .tooltip(Tooltip.create(Component.literal("Можно ли устанавливать блок")))
                    .build();

            this.disableBreakButton = Button.builder(
                            Component.literal(uuid != null && canBreakBlock(uuid, blockId) ? "✔" : "✖"),
                            button -> {
                                if (uuid != null) {
                                    toggleBlockBreak(uuid, blockId);
                                    button.setMessage(Component.literal(canBreakBlock(uuid, blockId) ? "✔" : "✖"));
                                }
                            }
                    ).bounds(0, 0, 20, 20)
                    .tooltip(Tooltip.create(Component.literal("Можно ли ломать блок")))
                    .build();

            this.disableRightClickButton = Button.builder(
                            Component.literal(uuid != null && canRightClickBlock(uuid, blockId) ? "✔" : "✖"),
                            button -> {
                                if (uuid != null) {
                                    toggleBlockRightClick(uuid, blockId);
                                    button.setMessage(Component.literal(canRightClickBlock(uuid, blockId) ? "✔" : "✖"));
                                }
                            }
                    ).bounds(0, 0, 20, 20)
                    .tooltip(Tooltip.create(Component.literal("Можно ли взаимодействовать ПКМ")))
                    .build();

            this.disableLeftClickButton = Button.builder(
                            Component.literal(uuid != null && canLeftClickBlock(uuid, blockId) ? "✔" : "✖"),
                            button -> {
                                if (uuid != null) {
                                    toggleBlockLeftClick(uuid, blockId);
                                    button.setMessage(Component.literal(canLeftClickBlock(uuid, blockId) ? "✔" : "✖"));
                                }
                            }
                    ).bounds(0, 0, 20, 20)
                    .tooltip(Tooltip.create(Component.literal("Можно ли взаимодействовать ЛКМ")))
                    .build();
        }

        @Override
        public Component getNarration() {
            return Component.literal(entry.getName());
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean isHovered, boolean isSelected, float partialTick) {
            var font = parent.getMinecraft().font;
            ItemStack stack = entry.getItemStack();
            String name = entry.getName();

            // Иконка
            int iconSize = 16;
            int iconY = top + (height - iconSize) / 2;
            guiGraphics.renderItem(stack, left + 4, iconY);
            guiGraphics.renderItemDecorations(font, stack, left + 4, iconY);

            // Название
            int textStartY = top + (height - 24) / 2;
            if (font.width(name) > width - 100) {
                name = font.plainSubstrByWidth(name, width - 100) + "...";
            }
            guiGraphics.drawString(font, name, left + 28, textStartY, 0xFFFFFF, false);

            // ID блока
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(entry.getBlock());
            String idString = key.toString();
            if (font.width(idString) > width - 130) {
                idString = font.plainSubstrByWidth(idString, width - 130) + "...";
            }
            guiGraphics.drawString(font, idString, left + 28, textStartY + 12, 0x888888, false);

            // Позиционирование кнопок
            int buttonSize = 20;
            int buttonSpacing = 24;
            int buttonX = left + width - buttonSize - 4;

            int groupHeight = 48;
            int groupStartY = top + (height - groupHeight) / 2;

            // Верхний ряд (Place, Break)
            disablePlaceButton.setX(buttonX);
            disablePlaceButton.setY(groupStartY);

            disableBreakButton.setX(buttonX - buttonSpacing);
            disableBreakButton.setY(groupStartY);

            // Нижний ряд (Right Click, Left Click)
            disableRightClickButton.setX(buttonX);
            disableRightClickButton.setY(groupStartY + buttonSpacing);

            disableLeftClickButton.setX(buttonX - buttonSpacing);
            disableLeftClickButton.setY(groupStartY + buttonSpacing);

            // Рендерим кнопки
            disablePlaceButton.render(guiGraphics, mouseX, mouseY, partialTick);
            disableBreakButton.render(guiGraphics, mouseX, mouseY, partialTick);
            disableRightClickButton.render(guiGraphics, mouseX, mouseY, partialTick);
            disableLeftClickButton.render(guiGraphics, mouseX, mouseY, partialTick);


            if (list.isSlotExpanded(index))
            {
                guiGraphics.drawString(font, "idString", left + 28, textStartY + 20, 0x888888, false);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            // Проверяем клики по кнопкам
            if (disablePlaceButton.mouseClicked(mouseX, mouseY, button)) return true;
            if (disableBreakButton.mouseClicked(mouseX, mouseY, button)) return true;
            if (disableRightClickButton.mouseClicked(mouseX, mouseY, button)) return true;
            if (disableLeftClickButton.mouseClicked(mouseX, mouseY, button)) return true;

            // ✅ КЛИК ПО СЛОТУ - переключаем его размер
            list.toggleSlotExpanded(index);

            // Обновляем выделение
            list.setSelected(this);
            return true;
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            disablePlaceButton.mouseReleased(mouseX, mouseY, button);
            disableBreakButton.mouseReleased(mouseX, mouseY, button);
            disableRightClickButton.mouseReleased(mouseX, mouseY, button);
            disableLeftClickButton.mouseReleased(mouseX, mouseY, button);
            return true;
        }

        @Override
        public List<? extends GuiEventListener> getChildren() {
            return List.of(
                    disablePlaceButton,
                    disableBreakButton,
                    disableRightClickButton,
                    disableLeftClickButton
            );
        }
    }
}