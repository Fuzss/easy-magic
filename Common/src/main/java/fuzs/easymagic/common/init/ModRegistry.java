package fuzs.easymagic.common.init;

import fuzs.easymagic.common.EasyMagic;
import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;

public class ModRegistry {
    static final RegistryManager REGISTRIES = RegistryManager.from(EasyMagic.MOD_ID);

    public static void bootstrap() {
        ModBlockEntityTypes.bootstrap();
        ModMenuTypes.bootstrap();
    }
}
