package fuzs.easymagic.common.init;

import fuzs.easymagic.common.world.inventory.CustomEnchantmentMenu;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static final Holder.Reference<MenuType<CustomEnchantmentMenu>> ENCHANTING_MENU_TYPE = ModRegistry.REGISTRIES.registerMenuType(
            "enchanting",
            CustomEnchantmentMenu::new);

    public static void bootstrap() {
        // NO-OP
    }
}
