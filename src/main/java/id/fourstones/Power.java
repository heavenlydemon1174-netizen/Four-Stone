package id.fourstones;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Formatting;

public enum Power {
    MIGHT("might", 0xD62828, Formatting.RED, SoundEvents.ENTITY_ENDER_DRAGON_GROWL),
    TIME("time", 0xF2B705, Formatting.YELLOW, SoundEvents.BLOCK_BEACON_ACTIVATE),
    WATER("water", 0x1D7CF2, Formatting.BLUE, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED),
    THORNS("thorns", 0x2BA84A, Formatting.GREEN, SoundEvents.BLOCK_GRASS_BREAK);

    public final String id;
    public final int color;
    public final Formatting format;
    public final SoundEvent sound;

    Power(String id, int color, Formatting format, SoundEvent sound) {
        this.id = id; this.color = color; this.format = format; this.sound = sound;
    }

    public static Power byIndex(int i) {
        return i >= 0 && i < values().length ? values()[i] : null;
    }
}
