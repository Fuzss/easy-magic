package fuzs.easymagic.common.init;

import fuzs.easymagic.common.EasyMagic;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> ENCHANTING_CATALYSTS_ITEM_TAG = register("enchanting_catalysts");
        public static final TagKey<Item> REROLL_CATALYSTS_ITEM_TAG = register("reroll_catalysts");

        private static TagKey<Item> register(String name) {
            return TagKey.create(Registries.ITEM, EasyMagic.id(name));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> UNALTERED_ENCHANTING_TABLES_BLOCK_TAG = register("unaltered_enchanting_tables");

        private static TagKey<Block> register(String name) {
            return TagKey.create(Registries.BLOCK, EasyMagic.id(name));
        }
    }
}
