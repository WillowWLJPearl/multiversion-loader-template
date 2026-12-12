package dev.example;

import net.neoforged.fml.common.Mod;

@Mod("examplemod")
public final class NeoMod {
    public NeoMod() {
        Example.init();
    }
}
