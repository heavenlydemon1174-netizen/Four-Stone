package id.fourstones;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;

public class FourStones implements ModInitializer {
    public static final Identifier ACTIVATE = id("activate");
    public static final Identifier ULTIMATE = id("ultimate");
    public static final Identifier SYNC = id("sync");

    public static Identifier id(String path) { return new Identifier("fourstones", path); }

    @Override
    public void onInitialize() {
        Config.load();
        Content.register();
        Freeze.register();
        Powers.register();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient || player.isCreative()) return;
            boolean rock = state.isIn(BlockTags.BASE_STONE_OVERWORLD) || state.isIn(BlockTags.BASE_STONE_NETHER);
            ItemStack tool = player.getMainHandStack();
            if (!rock || !tool.isSuitableFor(state)
                    || EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, tool) > 0) return;
            if (world.random.nextDouble() < Config.miningDropChance) {
                Power p = Power.values()[world.random.nextInt(Power.values().length)];
                Block.dropStack(world, pos, new ItemStack(Content.STONES.get(p)));
            }
        });
    }
}
