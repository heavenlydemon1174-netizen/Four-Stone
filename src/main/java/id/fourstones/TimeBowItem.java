package id.fourstones;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class TimeBowItem extends BowItem {
    public static final String ARROW_TAG = "fourstones_time_arrow";

    public TimeBowItem() { super(new Item.Settings().maxCount(1)); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remaining) {
        if (!(user instanceof ServerPlayerEntity p) || !Bound.isValidFor(stack, p)) return;
        float pull = getPullProgress(getMaxUseTime(stack) - remaining);
        if (pull < 0.1f) return;
        ArrowEntity arrow = new ArrowEntity(world, user);
        arrow.setVelocity(user, user.getPitch(), user.getYaw(), 0f, pull * 3f, 0.5f);
        arrow.setCritical(pull >= 1f);
        arrow.addCommandTag(ARROW_TAG);
        arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
        world.spawnEntity(arrow);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1f, 1.3f);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayerEntity p && !Bound.isValidFor(stack, p)) stack.setCount(0);
    }
}
