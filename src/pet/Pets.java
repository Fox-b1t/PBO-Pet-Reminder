package pet;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Pabrik pet: membuat pet dari kunci (dipakai penyimpanan dan pengaturan).
 * Daftar pet hanya ditulis SEKALI di REGISTRY, jadi KEYS dan create() selalu cocok.
 * Menambah pet baru cukup dengan satu baris register(...).
 */
public final class Pets {

    private static final Map<String, Supplier<Pet>> REGISTRY = new LinkedHashMap<>();
    static {
        register("cat", Cat::new);      // pet pertama = bawaan
        register("dog", Dog::new);
        register("bunny", Bunny::new);
        register("slime", Slime::new);
    }

    // urutan kunci sesuai urutan register (dipakai kartu pilih pet & tombol ganti pet)
    public static final String[] KEYS = REGISTRY.keySet().toArray(new String[0]);

    private Pets() { }

    private static void register(String key, Supplier<Pet> factory) {
        REGISTRY.put(key, factory);
    }

    // kunci tidak dikenal (atau null) menghasilkan pet bawaan
    public static Pet create(String key) {
        Supplier<Pet> factory = REGISTRY.get(key);
        if (factory == null) factory = REGISTRY.get(KEYS[0]);
        return factory.get();
    }
}
