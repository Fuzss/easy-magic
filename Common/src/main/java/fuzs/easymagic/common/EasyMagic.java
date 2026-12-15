package fuzs.easymagic.common;

import fuzs.easymagic.common.config.ClientConfig;
import fuzs.easymagic.common.config.ServerConfig;
import fuzs.easymagic.common.handler.BlockConversionHandler;
import fuzs.easymagic.common.init.ModBlockEntityTypes;
import fuzs.easymagic.common.init.ModRegistry;
import fuzs.easymagic.common.init.ModTags;
import fuzs.easymagic.common.network.ClientboundEnchantmentCluesMessage;
import fuzs.easymagic.common.world.level.block.EnchantingTableContainerBlock;
import fuzs.puzzleslib.common.api.config.v3.ConfigHolder;
import fuzs.puzzleslib.common.api.core.v1.ModConstructor;
import fuzs.puzzleslib.common.api.core.v1.context.PayloadTypesContext;
import fuzs.puzzleslib.common.api.event.v1.AddBlockEntityTypeBlocksCallback;
import fuzs.puzzleslib.common.api.event.v1.RegistryEntryAddedCallback;
import fuzs.puzzleslib.common.api.event.v1.core.EventPhase;
import fuzs.puzzleslib.common.api.event.v1.entity.player.PlayerInteractEvents;
import fuzs.puzzleslib.common.api.event.v1.server.ServerResourcesLoadCallback;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;

public class EasyMagic implements ModConstructor {
    public static final String MOD_ID = "easymagic";
    public static final String MOD_NAME = "Easy Magic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    public static final ConfigHolder CONFIG = ConfigHolder.builder(MOD_ID)
            .client(ClientConfig.class)
            .server(ServerConfig.class);

    public static final Predicate<Block> BLOCK_PREDICATE = (Block block) -> {
        return block instanceof EnchantingTableBlock && !(block instanceof EnchantingTableContainerBlock);
    };

    @Override
    public void onConstructMod() {
        ModRegistry.bootstrap();
        registerLoadingHandlers();
    }

    private static void registerLoadingHandlers() {
        RegistryEntryAddedCallback.registryEntryAdded(Registries.BLOCK)
                .register(BlockConversionHandler.onRegistryEntryAdded(BLOCK_PREDICATE,
                        EnchantingTableContainerBlock::new,
                        MOD_ID));
        AddBlockEntityTypeBlocksCallback.EVENT.register(BlockConversionHandler.onAddBlockEntityTypeBlocks(
                ModBlockEntityTypes.ENCHANTING_TABLE_BLOCK_ENTITY_TYPE));
    }

    @Override
    public void onCommonSetup() {
        registerEventHandlers();
    }

    private static void registerEventHandlers() {
        PlayerInteractEvents.USE_BLOCK.register(BlockConversionHandler.onUseBlock(ModTags.Blocks.UNALTERED_ENCHANTING_TABLES_BLOCK_TAG,
                SoundEvents.ENCHANTMENT_TABLE_USE,
                () -> CONFIG.get(ServerConfig.class).convertVanillaEnchantingTableWhenInteracting));
        ServerResourcesLoadCallback.EVENT.register(EventPhase.FIRST,
                BlockConversionHandler.onServerResourcesLoad(ModTags.Blocks.UNALTERED_ENCHANTING_TABLES_BLOCK_TAG,
                        BLOCK_PREDICATE)::accept);
    }

    @Override
    public void onRegisterPayloadTypes(PayloadTypesContext context) {
        context.playToClient(ClientboundEnchantmentCluesMessage.class, ClientboundEnchantmentCluesMessage.STREAM_CODEC);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
