package ui.settings;

import game.Badges;

/**
 * Gambar pixel-art 12x12 untuk tiap kategori lencana.
 * Kode warna: K = garis, W = putih, Y = kuning, O = oranye, R = merah, B = warna lencana, . = kosong.
 */
public final class BadgeSprites {

    private BadgeSprites() { }

    public static String[] spriteFor(Badges.Icon icon) {
        switch (icon) {
            case QUEST: // Bintang quest 8-bit
                return new String[]{
                    ".....KK.....",
                    ".....KY.....",
                    "....KYYK....",
                    ".KKKKYYKKKK.",
                    "KYYYYWWYYYYK",
                    ".KYYYYYYYYK.",
                    "..KYYYYYYK..",
                    "..KYYKKYYK..",
                    ".KYYK..KYYK.",
                    ".KKK....KKK.",
                    "............",
                    "............"
                };
            case STREAK: // Api 8-bit (merah-oranye-kuning-putih)
                return new String[]{
                    "......K.....",
                    ".....KRK....",
                    "....KRORK...",
                    "...KROORK.K.",
                    "..KROYORKRK.",
                    "..KROYYKRORK",
                    ".KROYYYROYYK",
                    ".KROYYYYYYYK",
                    ".KROYYWWYYOK",
                    "..KROYYYYOK.",
                    "...KROOOOK..",
                    "....KKKKK..."
                };
            case LEVEL: // Mahkota 8-bit dengan permata
                return new String[]{
                    "............",
                    ".K...KK...K.",
                    "KYK.KYYK.KYK",
                    "KYYKKYYKKYYK",
                    "KYYYYYYYYYYK",
                    "KYYBYYYYBYYK",
                    "KYYYYYYYYYYK",
                    "KOOOOOOOOOOK",
                    "KYYYYYYYYYYK",
                    ".KKKKKKKKKK.",
                    "............",
                    "............"
                };
            case FOCUS: // Jam pasir 8-bit
                return new String[]{
                    ".KKKKKKKKKK.",
                    ".KYYYYYYYYK.",
                    "..KBBBBBBK..",
                    "...KBBBBK...",
                    "....KBBK....",
                    ".....KK.....",
                    "....K..K....",
                    "...K.BB.K...",
                    "..KBBBBBBK..",
                    ".KYYYYYYYYK.",
                    ".KKKKKKKKKK.",
                    "............"
                };
            case COIN: // Koin emas 8-bit
                return new String[]{
                    "...KKKKKK...",
                    "..KYYYYYYK..",
                    ".KYYWWWWYYK.",
                    ".KYWYYYYOYK.",
                    ".KYWYKKYOYK.",
                    ".KYWYKKYOYK.",
                    ".KYWYYYYOYK.",
                    ".KYWYYYYOYK.",
                    ".KYYOOOOYYK.",
                    "..KYYYYYYK..",
                    "...KKKKKK...",
                    "............"
                };
            case MONSTER: // Pedang RPG 8-bit
            default:
                return new String[]{
                    "........KKK.",
                    ".......KWWK.",
                    "......KWWK..",
                    ".....KWWK...",
                    ".K..KWWK....",
                    ".KKKWWK.....",
                    "..KKYK......",
                    ".KYYKK......",
                    "KORK.K......",
                    "KKK.........",
                    "............",
                    "............"
                };
        }
    }
}
