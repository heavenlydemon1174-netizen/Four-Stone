package id.fourstones;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.UUID;

/** Item yang terikat pada satu sesi kekuatan. Di luar sesinya, item hancur. */
public final class Bound {
    private static final String KEY = "FourStonesSession";

    public static void bind(ItemStack stack, UUID session) {
        stack.getOrCreateNbt().putUuid(KEY, session);
    }

    public static boolean isBound(ItemStack stack) {
        NbtCompound n = stack.getNbt();
        return n != null && n.containsUuid(KEY);
    }

    public static boolean matches(ItemStack stack, UUID session) {
        return session != null && isBound(stack) && session.equals(stack.getNbt().getUuid(KEY));
    }

    public static boolean isValidFor(ItemStack stack, ServerPlayerEntity player) {
        Session s = PowerState.get(player.server).of(player.getUuid());
        return s.power != null && matches(stack, s.id);
    }
}
