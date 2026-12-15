package fuzs.easymagic.common.client;

import fuzs.easymagic.common.EasyMagic;
import fuzs.easymagic.common.client.gui.screens.inventory.CustomEnchantmentScreen;
import fuzs.easymagic.common.client.handler.ChiseledBookshelfTooltipHandler;
import fuzs.easymagic.common.client.renderer.blockentity.ModEnchantTableRenderer;
import fuzs.easymagic.common.handler.BlockConversionHandler;
import fuzs.easymagic.common.init.ModBlockEntityTypes;
import fuzs.easymagic.common.init.ModMenuTypes;
import fuzs.easymagic.common.init.ModTags;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BlockStateResolverContext;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import fuzs.puzzleslib.common.api.client.event.v1.ClientTagsUpdatedCallback;
import fuzs.puzzleslib.common.api.client.renderer.v1.model.ModelLoadingHelper;
import fuzs.puzzleslib.common.api.event.v1.core.EventPhase;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.concurrent.Executor;
import java.util.function.BiConsumer;

public class EasyMagicClient implements ClientModConstructor {

    @Override
    public void onConstructMod() {
        registerEventHandlers();
    }

    private static void registerEventHandlers() {
        ClientTagsUpdatedCallback.EVENT.register(EventPhase.FIRST,
                BlockConversionHandler.onClientTagsUpdated(ModTags.Blocks.UNALTERED_ENCHANTING_TABLES_BLOCK_TAG,
                        EasyMagic.BLOCK_PREDICATE)::accept);
    }

    @Override
    public void onRegisterBlockStateResolver(BlockStateResolverContext context) {
        BlockConversionHandler.getBlockConversions().forEach((Block originalBlock, Block substituteBlock) -> {
            context.registerBlockStateResolver(substituteBlock,
                    (ResourceManager resourceManager, Executor executor) -> {
                        return ModelLoadingHelper.loadBlockState(resourceManager, originalBlock, executor);
                    },
                    (BlockStateModelLoader.LoadedModels loadedModels, BiConsumer<BlockState, BlockStateModel.UnbakedRoot> blockStateConsumer) -> {
                        for (BlockState blockState : substituteBlock.getStateDefinition().getPossibleStates()) {
                            BlockStateModel.UnbakedRoot model = loadedModels.models()
                                    .get(originalBlock.withPropertiesOf(blockState));
                            if (model != null) {
                                blockStateConsumer.accept(blockState, model);
                            } else {
                                EasyMagic.LOGGER.warn("Missing model for variant: '{}'", blockState);
                                blockStateConsumer.accept(blockState, ModelLoadingHelper.missingModel());
                            }
                        }
                    });
        });
    }

    @Override
    public void onRegisterBuiltInClientContent(BuiltInClientContentContext context) {
        context.registerMenuScreen(ModMenuTypes.ENCHANTING_MENU_TYPE, CustomEnchantmentScreen::new);
        context.registerBlockEntityRenderer(ModBlockEntityTypes.ENCHANTING_TABLE_BLOCK_ENTITY_TYPE,
                ModEnchantTableRenderer::new);
    }

    @Override
    public void onRegisterHudLayers(HudLayersContext context) {
        context.registerHudLayer(HudLayersContext.HELD_ITEM_TOOLTIP,
                EasyMagic.id("chiseled_bookshelf_tooltip"),
                ChiseledBookshelfTooltipHandler::render);
    }
}
