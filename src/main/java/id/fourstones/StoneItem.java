package id.fourstones;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import java.util.List;

public class StoneItem extends Item {
    public final Power power;

    public StoneItem(Power power) {
        super(new Settings().maxCount(16));
        this.power = power;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayerEntity p && Bound.isBound(stack) && !Bound.isValidFor(stack, p)) {
            stack.setCount(0);
        }
    }

    @Override
    public boolean hasGlint(ItemStack stack) { return Bound.isBound(stack); }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.fourstones." + power.id).formatted(power.format));
        tooltip.add(Text.translatable("tooltip.fourstones.use"));
    }
}
