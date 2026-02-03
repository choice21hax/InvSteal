package site.choice21.invsteal;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InvStealMod implements ModInitializer {
    public static final String MOD_ID = "invsteal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing InvSteal Mod");
    }
}
