package id.fourstones;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.Difficulty;

public class SummonItem extends Item {
    private final Power power;

    public SummonItem(Power power) {
        super(new Settings().maxCount(16));
        this.power = power;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        if (!(ctx.getWorld() instanceof ServerWorld world)) return ActionResult.SUCCESS;
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            if (ctx.getPlayer() != null) ctx.getPlayer().sendMessage(Text.translatable("message.fourstones.peaceful"), true);
            return ActionResult.FAIL;
        }
        EntityType<BossEntity> type = Content.BOSSES.get(power);
        if (type.spawn(world, ctx.getBlockPos().up(), SpawnReason.SPAWN_EGG) == null) return ActionResult.FAIL;
        ctx.getStack().decrement(1);
        return ActionResult.CONSUME;
    }
}
