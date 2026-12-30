package id.fourstones;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.world.World;

/** Duri 3D yang muncul dari tanah. Hanya visual; damage diurus Abilities. */
public class ThornSpikeEntity extends Entity {
    public static final int LIFE = 24;
    private static final TrackedData<Float> HEIGHT =
            DataTracker.registerData(ThornSpikeEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public ThornSpikeEntity(EntityType<?> type, World world) {
        super(type, world);
        noClip = true;
    }

    public void setHeightScale(float height) { dataTracker.set(HEIGHT, height); }
    public float getHeightScale() { return dataTracker.get(HEIGHT); }

    @Override
    protected void initDataTracker() { dataTracker.startTracking(HEIGHT, 1f); }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age > LIFE) discard();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() { return new EntitySpawnS2CPacket(this); }
}
