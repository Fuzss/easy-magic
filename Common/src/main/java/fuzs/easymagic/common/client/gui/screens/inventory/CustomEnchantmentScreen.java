package fuzs.easymagic.common.client.gui.screens.inventory;

import fuzs.easymagic.common.EasyMagic;
import fuzs.easymagic.common.client.gui.components.RerollButton;
import fuzs.easymagic.common.client.util.EnchantmentTooltipHelper;
import fuzs.easymagic.common.config.ServerConfig;
import fuzs.easymagic.common.world.inventory.CustomEnchantmentMenu;
import fuzs.puzzleslib.common.api.client.gui.v3.tooltip.TooltipBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CustomEnchantmentScreen extends EnchantmentScreen {
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    public CustomEnchantmentScreen(EnchantmentMenu enchantmentMenu, Inventory inventory, Component title) {
        super(enchantmentMenu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        if (EasyMagic.CONFIG.get(ServerConfig.class).rerollEnchantments) {
            this.addRenderableWidget(this.createRerollButton());
        }
    }

    private AbstractWidget createRerollButton() {
        AbstractWidget rerollButton = new RerollButton(this.getRerollButtonX(),
                this.getRerollButtonY(),
                (Button button) -> {
                    if (!EasyMagic.CONFIG.get(ServerConfig.class).rerollEnchantments) {
                        return;
                    }

                    if (this.menu.clickMenuButton(this.minecraft.player, CustomEnchantmentMenu.REROLL_DATA_SLOT)) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                                CustomEnchantmentMenu.REROLL_DATA_SLOT);
                    }
                },
                this.getMenu());
        TooltipBuilder.create().messages(() -> {
            List<Component> tooltipLines = new ArrayList<>();
            EnchantmentTooltipHelper.gatherRerollTooltip(tooltipLines, this.minecraft.player, this.getMenu());
            return tooltipLines;
        }).extraSpaceAfterTitle(false).build(rerollButton);
        return rerollButton;
    }

    private int getRerollButtonX() {
        return this.leftPos + (EasyMagic.CONFIG.get(ServerConfig.class).dedicatedRerollCatalyst ? 12 : 14);
    }

    private int getRerollButtonY() {
        return this.topPos + 16;
    }

    @Override
    public @Nullable Component getClue(int index) {
        List<EnchantmentInstance> slotData = this.getMenu().clues.get(index);
        if (slotData.isEmpty()) {
            return null;
        } else {
            List<Component> tooltipLines = new ArrayList<>();
            EnchantmentTooltipHelper.gatherSlotEnchantmentsTooltip(slotData,
                    tooltipLines::add,
                    this.minecraft.getConnection().registryAccess());
            return CommonComponents.joinLines(tooltipLines);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);
        if (EasyMagic.CONFIG.get(ServerConfig.class).rerollEnchantments) {
            guiGraphics.blitSprite(GuiPipeline.TEXTURED,
                    RerollButton.REROLL_SLOT_SPRITES.disabled(),
                    this.getRerollButtonX(),
                    this.getRerollButtonY(),
                    38,
                    27);
        }

        if (EasyMagic.CONFIG.get(ServerConfig.class).dedicatedRerollCatalyst()) {
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, this.leftPos + 4, this.topPos + 46, 18, 18);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, this.leftPos + 22, this.topPos + 46, 18, 18);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, this.leftPos + 40, this.topPos + 46, 18, 18);
        }
    }

    @Override
    public void extractBook(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (!EasyMagic.CONFIG.get(ServerConfig.class).rerollEnchantments) {
            super.extractBook(guiGraphics, x, y);
        }
    }

    @Override
    public CustomEnchantmentMenu getMenu() {
        return (CustomEnchantmentMenu) super.getMenu();
    }
}
