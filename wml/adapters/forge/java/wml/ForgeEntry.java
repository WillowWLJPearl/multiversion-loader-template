package wml;

import net.minecraftforge.fml.common.Mod;

@Mod("${mod_id}")
public final class ForgeEntry {
    public ForgeEntry() {
        ${initializer}.init();
    }
}
