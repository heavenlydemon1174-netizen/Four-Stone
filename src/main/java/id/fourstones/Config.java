package id.fourstones;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static int durationSeconds = 240;
    public static int cooldownSeconds = 60;
    public static int ultimateCooldownSeconds = 30;
    public static double bossDropChance = 0.75;
    public static double miningDropChance = 0.002;

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("fourstones.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path)) { p.load(r); }
                durationSeconds = (int) num(p, "durationSeconds", durationSeconds);
                cooldownSeconds = (int) num(p, "cooldownSeconds", cooldownSeconds);
                ultimateCooldownSeconds = (int) num(p, "ultimateCooldownSeconds", ultimateCooldownSeconds);
                bossDropChance = num(p, "bossDropChance", bossDropChance);
                miningDropChance = num(p, "miningDropChance", miningDropChance);
            } else {
                p.setProperty("durationSeconds", "240");
                p.setProperty("cooldownSeconds", "60");
                p.setProperty("ultimateCooldownSeconds", "30");
                p.setProperty("bossDropChance", "0.75");
                p.setProperty("miningDropChance", "0.002");
                try (Writer w = Files.newBufferedWriter(path)) { p.store(w, "Four Stones of Power"); }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[fourstones] config error: " + e);
        }
    }

    private static double num(Properties p, String key, double def) {
        return Double.parseDouble(p.getProperty(key, String.valueOf(def)).trim());
    }
}
