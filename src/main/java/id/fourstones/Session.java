package id.fourstones;

import java.util.UUID;

/** Status kekuatan milik satu pemain. */
public class Session {
    public Power power;      // null = tidak aktif
    public UUID id;          // mengikat batu & senjata sementara
    public int ticksLeft;
    public int cooldown;
    public int ultimateCooldown;
    public int burstCooldown;
}
