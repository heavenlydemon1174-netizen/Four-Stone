package id.fourstones;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import java.util.*;

/** Disimpan bersama dunia, jadi timer tetap ada setelah relog atau restart. */
public class PowerState extends PersistentState {
    private final Map<UUID, Session> sessions = new HashMap<>();

    public static PowerState get(MinecraftServer server) {
        return server.getWorld(World.OVERWORLD).getPersistentStateManager()
                .getOrCreate(PowerState::read, PowerState::new, "fourstones_powers");
    }

    public Session of(UUID player) {
        return sessions.computeIfAbsent(player, k -> new Session());
    }

    private static PowerState read(NbtCompound nbt) {
        PowerState state = new PowerState();
        for (String key : nbt.getKeys()) {
            NbtCompound c = nbt.getCompound(key);
            Session s = state.of(UUID.fromString(key));
            s.power = Power.byIndex(c.getInt("power"));
            if (c.containsUuid("id")) s.id = c.getUuid("id");
            s.ticksLeft = c.getInt("ticks");
            s.cooldown = c.getInt("cooldown");
            s.ultimateCooldown = c.getInt("ultimate");
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        sessions.forEach((uuid, s) -> {
            NbtCompound c = new NbtCompound();
            c.putInt("power", s.power == null ? -1 : s.power.ordinal());
            if (s.id != null) c.putUuid("id", s.id);
            c.putInt("ticks", s.ticksLeft);
            c.putInt("cooldown", s.cooldown);
            c.putInt("ultimate", s.ultimateCooldown);
            nbt.put(uuid.toString(), c);
        });
        return nbt;
    }

    @Override
    public boolean isDirty() { return true; }
}
