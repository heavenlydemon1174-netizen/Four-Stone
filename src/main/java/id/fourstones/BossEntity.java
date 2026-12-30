package id.fourstones;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class BossEntity extends HostileEntity {
    public final Power power;
    private final ServerBossBar bar;
    private int skillTimer = 100;
    private int ultimateTimer = 400;

    public BossEntity(EntityType<? extends HostileEntity> type, World world, Power power) {
        super(type, world);
        this.power = power;
        this.bar = new ServerBossBar(getDisplayName(), switch (power) {
            case MIGHT -> BossBar.Color.RED;
            case TIME -> BossBar.Color.YELLOW;
            case WATER -> BossBar.Color.BLUE;
            case THORNS -> BossBar.Color.GREEN;
        }, BossBar.Style.NOTCHED_10);
        this.experiencePoints = 100;
        setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes(Power p) {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, p == Power.THORNS ? 300 : 250)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, p == Power.MIGHT ? 12 : 7)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, p == Power.TIME ? 0.32 : 0.26)
                .add(EntityAttributes.GENERIC_ARMOR, p == Power.THORNS ? 14 : 6)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16f));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        bar.setPercent(getHealth() / getMaxHealth());
        if (age % 6 == 0) Fx.burst((net.minecraft.server.world.ServerWorld) getWorld(), power,
                getPos().add(0, 1.4, 0), 2, 0.8);
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;

        if (--ultimateTimer <= 0) {
            ultimateTimer = 400;
            lookAtEntity(target, 180, 90);
            Abilities.ultimate(this, power);
        }
        if (--skillTimer > 0) return;
        skillTimer = 80;
        switch (power) {
            case MIGHT -> {   // lompatan menerjang
                var d = target.getPos().subtract(getPos()).normalize();
                setVelocity(d.x * 1.3, 0.6, d.z * 1.3);
                velocityModified = true;
            }
            case TIME -> shootTimeArrow(target);
            case WATER -> {
                lookAtEntity(target, 180, 90);
                if (squaredDistanceTo(target) < 36) Abilities.whirlpool(this);
                else Abilities.waterBolt(this);
                skillTimer = 50;
            }
            case THORNS -> {
                Fx.spike((net.minecraft.server.world.ServerWorld) getWorld(), target.getPos(), 2.5);
                Fx.sound(target, SoundEvents.BLOCK_GRASS_BREAK, 1f, 0.6f);
                if (squaredDistanceTo(target) < 256) target.damage(getDamageSources().mobAttack(this), 6);
                Abilities.thornBurst(this);
            }
        }
    }

    private void shootTimeArrow(LivingEntity target) {
        ArrowEntity arrow = new ArrowEntity(getWorld(), this);
        double dx = target.getX() - getX(), dz = target.getZ() - getZ();
        double dy = target.getBodyY(0.33) - arrow.getY();
        arrow.setVelocity(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.6f, 4f);
        arrow.addCommandTag(TimeBowItem.ARROW_TAG);
        arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
        getWorld().spawnEntity(arrow);
        Fx.sound(this, SoundEvents.ENTITY_ARROW_SHOOT, 1f, 0.7f);
        skillTimer = 40;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.DROWN)) return false;
        return super.damage(source, amount);
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        if (causedByPlayer && random.nextDouble() < Config.bossDropChance) {
            dropStack(new ItemStack(Content.STONES.get(power)));
        }
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) { return false; }

    @Override
    public boolean handleFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (hasCustomName()) bar.setName(getDisplayName());
    }

    @Override
    public void setCustomName(Text name) {
        super.setCustomName(name);
        if (bar != null) bar.setName(getDisplayName());
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bar.removePlayer(player);
    }
}
