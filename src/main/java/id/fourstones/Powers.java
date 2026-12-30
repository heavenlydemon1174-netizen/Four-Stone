package id.fourstones;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import java.util.UUID;

public final class Powers {
    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(FourStones.ACTIVATE,
                (server, player, handler, buf, sender) -> server.execute(() -> activate(player)));
        ServerPlayNetworking.registerGlobalReceiver(FourStones.ULTIMATE,
                (server, player, handler, buf, sender) -> server.execute(() -> ultimate(player)));
        ServerTickEvents.END_SERVER_TICK.register(Powers::tick);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity p) {
                Session s = session(p);
                if (s.power != null) end(p, s);
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(Powers::onDamage);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity p && session(p).power == Power.MIGHT
                    && entity instanceof LivingEntity target && Abilities.isEnemy(p, target)) {
                target.takeKnockback(1.2, p.getX() - target.getX(), p.getZ() - target.getZ());
                Fx.burst(p.getServerWorld(), Power.MIGHT, target.getPos().add(0, 1, 0), 20, 0.4);
            }
            return ActionResult.PASS;
        });
    }

    public static Session session(ServerPlayerEntity p) {
        return PowerState.get(p.server).of(p.getUuid());
    }

    private static void activate(ServerPlayerEntity p) {
        if (!p.isAlive() || p.isSpectator()) return;
        Session s = session(p);
        if (s.power != null) { msg(p, Text.translatable("message.fourstones.busy")); return; }
        if (s.cooldown > 0) { msg(p, Text.translatable("message.fourstones.cooldown", s.cooldown / 20)); return; }
        ItemStack stone = findStone(p);
        if (stone == null) { msg(p, Text.translatable("message.fourstones.nostone")); return; }

        Power power = ((StoneItem) stone.getItem()).power;
        UUID id = UUID.randomUUID();
        // pisahkan satu batu dari tumpukan, ikat ke sesi ini
        if (stone.getCount() > 1) {
            ItemStack rest = stone.copyWithCount(stone.getCount() - 1);
            stone.setCount(1);
            Bound.bind(stone, id);
            s.power = power; s.id = id;
            p.getInventory().offerOrDrop(rest);
        } else {
            Bound.bind(stone, id);
            s.power = power; s.id = id;
        }
        s.ticksLeft = Config.durationSeconds * 20;
        s.ultimateCooldown = 0;

        if (power == Power.TIME) give(p, Content.TIME_BOW, id);
        if (power == Power.WATER) {
            give(p, Content.WATER_SWORD, id);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, s.ticksLeft, 2, false, false, true));
        }
        msg(p, Text.translatable("message.fourstones.active." + power.id).formatted(power.format));
        Fx.sound(p, power.sound, 1f, 1f);
        Fx.sound(p, SoundEvents.ITEM_TOTEM_USE, 0.6f, 1.4f);
        Fx.burst(p.getServerWorld(), power, p.getPos().add(0, 1, 0), 150, 1);
        Fx.ring(p.getServerWorld(), power, p.getPos(), 2);
    }

    private static ItemStack findStone(ServerPlayerEntity p) {
        for (Hand hand : Hand.values()) {
            ItemStack st = p.getStackInHand(hand);
            if (st.getItem() instanceof StoneItem && !Bound.isBound(st)) return st;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.getItem() instanceof StoneItem && !Bound.isBound(st)) return st;
        }
        return null;
    }

    private static void give(ServerPlayerEntity p, Item item, UUID id) {
        ItemStack stack = new ItemStack(item);
        Bound.bind(stack, id);
        p.getInventory().offerOrDrop(stack);
    }

    private static void ultimate(ServerPlayerEntity p) {
        Session s = session(p);
        if (s.power == null || !p.isAlive() || p.isSpectator()) return;
        if (s.ultimateCooldown > 0) {
            msg(p, Text.translatable("message.fourstones.cooldown", s.ultimateCooldown / 20 + 1));
            return;
        }
        s.ultimateCooldown = Config.ultimateCooldownSeconds * 20;
        Abilities.ultimate(p, s.power);
    }

    /** Batu harus tetap dibawa (inventory atau kursor) selama kekuatan aktif. */
    private static boolean holdsStone(ServerPlayerEntity p, Session s) {
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (st.getItem() instanceof StoneItem && Bound.matches(st, s.id)) return true;
        }
        ItemStack cursor = p.currentScreenHandler.getCursorStack();
        return cursor.getItem() instanceof StoneItem && Bound.matches(cursor, s.id);
    }

    private static void end(ServerPlayerEntity p, Session s) {
        Power power = s.power;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            if (Bound.matches(inv.getStack(i), s.id)) inv.setStack(i, ItemStack.EMPTY);
        }
        if (Bound.matches(p.currentScreenHandler.getCursorStack(), s.id)) {
            p.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
        }
        s.power = null; s.id = null; s.ticksLeft = 0;
        s.cooldown = Config.cooldownSeconds * 20;
        if (power == Power.MIGHT && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().allowFlying = false;
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            effect(p, StatusEffects.SLOW_FALLING, 200, 0);
        }
        if (power == Power.WATER) p.removeStatusEffect(StatusEffects.ABSORPTION);
        msg(p, Text.translatable("message.fourstones.ended").formatted(power.format));
        Fx.sound(p, SoundEvents.BLOCK_BEACON_DEACTIVATE, 1f, 1f);
        Fx.sound(p, SoundEvents.ENTITY_ITEM_BREAK, 1f, 0.8f);
        Fx.burst(p.getServerWorld(), power, p.getPos().add(0, 1, 0), 120, 1.5);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Session s = session(p);
            if (s.cooldown > 0) s.cooldown--;
            if (s.ultimateCooldown > 0) s.ultimateCooldown--;
            if (s.burstCooldown > 0) s.burstCooldown--;
            if (s.power == null || !p.isAlive()) continue;
            s.ticksLeft--;
            if (s.ticksLeft <= 0 || s.ticksLeft % 10 == 0 && !holdsStone(p, s)) { end(p, s); continue; }

            int sec = s.ticksLeft / 20;
            if (s.ticksLeft % 20 == 0 && (sec == 60 || sec == 30 || sec == 10 || sec == 5)) {
                msg(p, Text.translatable("message.fourstones.warning", sec).formatted(s.power.format));
                Fx.sound(p, SoundEvents.BLOCK_BEACON_ACTIVATE, 0.5f, 2f);
            }
            if (s.ticksLeft % 4 == 0) Fx.burst(p.getServerWorld(), s.power, p.getPos().add(0, 0.6, 0), 2, 0.5);
            if (s.ticksLeft % 10 == 0) passive(p, s);
        }
        if (server.getTicks() % 5 == 0) sync(server);
    }

    private static void passive(ServerPlayerEntity p, Session s) {
        switch (s.power) {
            case MIGHT -> {
                effect(p, StatusEffects.STRENGTH, 30, 1);
                effect(p, StatusEffects.SPEED, 30, 0);
                effect(p, StatusEffects.RESISTANCE, 30, 0);
                if (!p.getAbilities().allowFlying) {
                    p.getAbilities().allowFlying = true;
                    p.sendAbilitiesUpdate();
                }
            }
            case TIME -> {
                effect(p, StatusEffects.SPEED, 30, 1);
                Abilities.enemies(p, 8).forEach(e -> effect(e, StatusEffects.SLOWNESS, 30, 2));
            }
            case WATER -> {
                effect(p, StatusEffects.WATER_BREATHING, 30, 0);
                effect(p, StatusEffects.DOLPHINS_GRACE, 30, 0);
                effect(p, StatusEffects.RESISTANCE, 30, 0);
            }
            case THORNS -> {
                effect(p, StatusEffects.RESISTANCE, 30, 1);
                if (s.ticksLeft % 60 == 0) {
                    Abilities.enemies(p, 5).forEach(e -> {
                        Fx.spike(p.getServerWorld(), e.getPos(), 1.5);
                        e.damage(p.getDamageSources().playerAttack(p), 3);
                    });
                }
            }
        }
    }

    private static void effect(LivingEntity e, StatusEffect effect, int ticks, int amplifier) {
        e.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier, false, false, true));
    }

    private static boolean onDamage(LivingEntity victim, DamageSource source, float amount) {
        if (source.getSource() != null && source.getSource().getCommandTags().contains(TimeBowItem.ARROW_TAG)) {
            Freeze.apply(victim, 60);
        }
        if (!(source.getAttacker() instanceof LivingEntity attacker) || attacker == victim
                || source.isOf(DamageTypes.THORNS)) return true;

        if (victim instanceof ServerPlayerEntity p && session(p).power == Power.THORNS) {
            attacker.damage(p.getDamageSources().thorns(p), amount * 0.4f);
            Session s = session(p);
            if (s.burstCooldown == 0) {
                s.burstCooldown = 40;
                Abilities.thornBurst(p);
            }
        } else if (victim instanceof BossEntity boss && boss.power == Power.THORNS) {
            attacker.damage(boss.getDamageSources().thorns(boss), amount * 0.25f);
        }
        return true;
    }

    private static void sync(MinecraftServer server) {
        var players = server.getPlayerManager().getPlayerList();
        for (ServerPlayerEntity subject : players) {
            Session s = session(subject);
            for (ServerPlayerEntity receiver : players) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeUuid(subject.getUuid());
                buf.writeInt(s.power == null ? -1 : s.power.ordinal());
                buf.writeInt(s.ticksLeft);
                buf.writeInt(s.ultimateCooldown);
                buf.writeInt(s.cooldown);
                ServerPlayNetworking.send(receiver, FourStones.SYNC, buf);
            }
        }
    }

    private static void msg(ServerPlayerEntity p, Text text) {
        p.sendMessage(text, true);
    }
}
