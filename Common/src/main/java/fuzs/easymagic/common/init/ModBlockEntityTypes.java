package fuzs.easymagic.common.init;

import fuzs.easymagic.common.world.level.block.entity.EnchantingTableContainerBlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collections;

public class ModBlockEntityTypes {
    public static final Holder.Reference<BlockEntityType<EnchantingTableContainerBlockEntity>> ENCHANTING_TABLE_BLOCK_ENTITY_TYPE = ModRegistry.REGISTRIES.registerBlockEntityType(
            "enchanting_table",
            EnchantingTableContainerBlockEntity::new,
            Collections::emptySet);

    public static void bootstrap() {
        // NO-OP
    }
}
