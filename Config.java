package pl.kolory;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    // saturacja, jasnosc, kontrast, temperatura
    public static final String[] NAMES = {"Saturacja", "Jasność", "Kontrast", "Ciepło barw"};
    public static final float[] values = {1f, 1f, 1f, 1f};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kolory.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            for (int i = 0; i < values.length; i++)
                values[i] = Float.parseFloat(p.getProperty("v" + i, "1"));
        } catch (IOException | NumberFormatException e) { reset(); }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < values.length; i++) p.setProperty("v" + i, Float.toString(values[i]));
        try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Kolory"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static void reset() { java.util.Arrays.fill(values, 1f); }
}
