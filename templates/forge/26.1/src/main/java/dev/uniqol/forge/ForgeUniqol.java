package dev.uniqol.forge;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(ForgeUniqol.MOD_ID)
public final class ForgeUniqol {
    public static final String MOD_ID = "uniqol";

    public ForgeUniqol() {
        MinecraftForge.EVENT_BUS.addListener(RightClickHarvest::onRightClickBlock);
    }
}