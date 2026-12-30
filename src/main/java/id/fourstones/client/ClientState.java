package id.fourstones.client;

import id.fourstones.Power;
import java.util.*;

public final class ClientState {
    public record Info(Power power, int ticks, int ultimate, int cooldown) {}
    public static final Map<UUID, Info> PLAYERS = new HashMap<>();
}
