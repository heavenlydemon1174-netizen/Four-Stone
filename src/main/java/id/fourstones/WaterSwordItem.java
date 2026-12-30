package id.fourstones;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class WaterSwordItem extends SwordItem {
    public WaterSwordItem() {
        super(ToolMaterials.DIAMOND, 4, -2.2f, new Item.Settings());
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user instanceof ServerPlayerEntity p && Bound.isValidFor(stack, p)) {
            if (p.isSneaking()) Abilities.whirlpool(p); else Abilities.waterBolt(p);
            p.getItemCooldownManager().set(this, p.isSneaking() ? 100 : 20);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayerEntity p && !Bound.isValidFor(stack, p)) stack.setCount(0);
    }
}
