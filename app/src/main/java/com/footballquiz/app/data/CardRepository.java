package com.footballquiz.app.data;

import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Données des cartes : note globale, 6 statistiques, niveau, drapeau, code et couleurs du club.
 * Les notes sont propres à Football Quiz (joueurs en activité : niveau actuel ;
 * icônes : niveau au sommet de leur carrière).
 */
public final class CardRepository {

    private CardRepository() {
    }

    /** Joueurs de champ : VIT, TIR, PAS, DRI, DEF, PHY. Gardiens : PLO, ARR, DÉG, RÉF, VIT, PLA. */
    private static final Map<String, int[]> RATINGS = new HashMap<>();

    private static void r(String id, int ovr, int a, int b, int c, int d, int e, int f) {
        RATINGS.put(id, new int[]{ovr, a, b, c, d, e, f});
    }

    static {
        // En activité
        r("p01", 88, 80, 87, 90, 92, 33, 64);   // Messi
        r("p02", 86, 80, 90, 77, 82, 34, 76);   // Ronaldo
        r("p03", 91, 97, 90, 80, 92, 36, 78);   // Mbappé
        r("p04", 91, 89, 93, 66, 80, 45, 88);   // Haaland
        r("p05", 86, 66, 85, 93, 84, 63, 72);   // De Bruyne
        r("p06", 84, 80, 82, 85, 90, 35, 60);   // Neymar
        r("p07", 89, 89, 88, 84, 88, 45, 75);   // Salah
        r("p08", 90, 80, 86, 83, 87, 78, 85);   // Bellingham
        r("p09", 85, 70, 75, 89, 87, 72, 66);   // Modrić
        r("p10", 82, 65, 68, 72, 70, 85, 82);   // Ramos
        r("p11", 86, 86, 85, 90, 88, 55, 84);   // Neuer (G)
        r("p12", 84, 86, 82, 77, 85, 44, 75);   // Mané
        r("p13", 82, 78, 80, 83, 87, 35, 63);   // Mahrez
        r("p14", 84, 83, 80, 78, 87, 52, 82);   // Bounou (G)
        r("p15", 90, 95, 85, 81, 91, 29, 69);   // Vinícius
        r("p16", 89, 88, 82, 86, 91, 37, 62);   // Yamal
        r("p17", 90, 68, 93, 84, 83, 49, 82);   // Kane
        r("p18", 89, 77, 60, 72, 72, 90, 86);   // Van Dijk
        r("p19", 87, 92, 74, 80, 82, 77, 78);   // Hakimi
        r("p20", 91, 92, 88, 84, 91, 40, 70);   // Dembélé
        r("p21", 90, 64, 79, 86, 84, 85, 85);   // Rodri
        r("p22", 88, 74, 72, 88, 89, 68, 70);   // Pedri
        r("p23", 87, 87, 82, 81, 89, 35, 70);   // Kvaratskhelia
        r("p24", 88, 82, 80, 83, 92, 60, 64);   // Musiala
        r("p25", 90, 85, 89, 76, 90, 48, 90);   // Courtois (G)
        // Icônes
        r("p26", 96, 80, 88, 95, 96, 72, 84);   // Zidane
        r("p27", 94, 89, 88, 90, 97, 40, 75);   // Ronaldinho
        r("p28", 93, 78, 76, 93, 95, 65, 65);   // Iniesta
        r("p29", 91, 85, 91, 72, 82, 44, 91);   // Drogba
        r("p30", 95, 82, 60, 78, 76, 96, 85);   // Maldini
        r("p31", 95, 94, 92, 83, 92, 40, 80);   // Henry
        r("p32", 98, 95, 96, 93, 96, 60, 76);   // Pelé
        r("p33", 97, 92, 93, 92, 98, 40, 76);   // Maradona
        r("p34", 96, 91, 91, 92, 95, 45, 73);   // Cruyff
        r("p35", 95, 78, 73, 88, 85, 94, 83);   // Beckenbauer
        r("p36", 96, 97, 95, 81, 95, 45, 85);   // Ronaldo Nazário
        r("p37", 92, 90, 87, 88, 91, 45, 74);   // Kaká
        r("p38", 92, 66, 82, 96, 88, 70, 68);   // Pirlo
        r("p39", 95, 90, 94, 81, 95, 60, 92);   // Buffon (G)
        r("p40", 93, 72, 75, 96, 92, 70, 66);   // Xavi
        r("p41", 91, 83, 90, 85, 86, 55, 84);   // Rooney
        r("p42", 92, 80, 89, 90, 84, 74, 85);   // Gerrard
        r("p43", 91, 76, 90, 88, 84, 72, 82);   // Lampard
        r("p44", 92, 92, 91, 77, 88, 45, 80);   // Eto'o
        r("p45", 91, 94, 85, 82, 85, 86, 84);   // Roberto Carlos
        r("p46", 93, 88, 90, 75, 95, 62, 88);   // Casillas (G)
        r("p47", 93, 80, 94, 82, 90, 45, 92);   // Zlatan
        r("p48", 92, 93, 88, 82, 93, 38, 70);   // Robben
        r("p49", 91, 90, 82, 86, 94, 35, 70);   // Hazard
        r("p50", 89, 86, 87, 80, 90, 38, 72);   // Madjer
        r("p51", 93, 92, 92, 78, 90, 40, 86);   // Weah
        r("p52", 91, 83, 65, 86, 85, 90, 72);   // Lahm
        r("p53", 93, 85, 55, 72, 74, 95, 82);   // Cannavaro
        r("p54", 95, 77, 92, 95, 92, 55, 72);   // Platini
        r("p55", 91, 88, 92, 80, 90, 30, 75);   // Agüero
    }

    private static final String[] FIELD_LABELS = {"VIT", "TIR", "PAS", "DRI", "DEF", "PHY"};
    private static final String[] KEEPER_LABELS = {"PLO", "ARR", "DÉG", "RÉF", "VIT", "PLA"};

    private static final Map<String, String> FLAGS = new HashMap<>();

    static {
        FLAGS.put("Argentin", "AR");
        FLAGS.put("Portugais", "PT");
        FLAGS.put("Français", "FR");
        FLAGS.put("Norvégien", "NO");
        FLAGS.put("Belge", "BE");
        FLAGS.put("Brésilien", "BR");
        FLAGS.put("Égyptien", "EG");
        FLAGS.put("Croate", "HR");
        FLAGS.put("Espagnol", "ES");
        FLAGS.put("Allemand", "DE");
        FLAGS.put("Sénégalais", "SN");
        FLAGS.put("Algérien", "DZ");
        FLAGS.put("Marocain", "MA");
        FLAGS.put("Néerlandais", "NL");
        FLAGS.put("Géorgien", "GE");
        FLAGS.put("Italien", "IT");
        FLAGS.put("Ivoirien", "CI");
        FLAGS.put("Camerounais", "CM");
        FLAGS.put("Suédois", "SE");
        FLAGS.put("Libérien", "LR");
    }

    /** Couleurs de maillot : {principale, secondaire, motif (0 uni, 1 rayé, 2 bande centrale)}. */
    private static final Map<String, int[]> KITS = new HashMap<>();

    static {
        KITS.put("Inter Miami", new int[]{0xFFF7B5CD, 0xFF231F20, 0});
        KITS.put("Al Nassr", new int[]{0xFFFFD200, 0xFF1D3E8F, 0});
        KITS.put("Real Madrid", new int[]{0xFFF4F4F4, 0xFF00529F, 0});
        KITS.put("Manchester City", new int[]{0xFF6CABDD, 0xFF1C2C5B, 0});
        KITS.put("Naples", new int[]{0xFF12A0D7, 0xFFFFFFFF, 0});
        KITS.put("Santos", new int[]{0xFFF4F4F4, 0xFF111111, 0});
        KITS.put("Liverpool", new int[]{0xFFC8102E, 0xFFF6EB61, 0});
        KITS.put("AC Milan", new int[]{0xFFE30613, 0xFF111111, 1});
        KITS.put("Monterrey", new int[]{0xFF0A2240, 0xFFF4F4F4, 1});
        KITS.put("Bayern Munich", new int[]{0xFFDC052D, 0xFFFFFFFF, 0});
        KITS.put("Al Ahli", new int[]{0xFF00843D, 0xFFFFFFFF, 0});
        KITS.put("Al Hilal", new int[]{0xFF1A4FA3, 0xFFFFFFFF, 0});
        KITS.put("FC Barcelone", new int[]{0xFFA50044, 0xFF004D98, 1});
        KITS.put("Paris Saint-Germain", new int[]{0xFF0B2A5B, 0xFFDA291C, 2});
    }

    /** Codes officieux usuels des clubs actuels. */
    private static final Map<String, String> CLUB_CODES = new HashMap<>();

    static {
        CLUB_CODES.put("Inter Miami", "MIA");
        CLUB_CODES.put("Al Nassr", "NAS");
        CLUB_CODES.put("Real Madrid", "RMA");
        CLUB_CODES.put("Manchester City", "MCI");
        CLUB_CODES.put("Naples", "NAP");
        CLUB_CODES.put("Santos", "SAN");
        CLUB_CODES.put("Liverpool", "LIV");
        CLUB_CODES.put("AC Milan", "MIL");
        CLUB_CODES.put("Monterrey", "MTY");
        CLUB_CODES.put("Bayern Munich", "FCB");
        CLUB_CODES.put("Al Ahli", "AHL");
        CLUB_CODES.put("Al Hilal", "HIL");
        CLUB_CODES.put("FC Barcelone", "BAR");
        CLUB_CODES.put("Paris Saint-Germain", "PSG");
    }

    private static final int[] ICON_KIT = {0xFFD9C38A, 0xFF7A5A1E, 0};

    public static int[] ratings(Player p) {
        int[] r = RATINGS.get(p.id);
        return r != null ? r : new int[]{75, 70, 70, 70, 70, 70, 70};
    }

    public static int overall(Player p) {
        return ratings(p)[0];
    }

    public static boolean isKeeper(Player p) {
        return "Gardien".equals(p.position);
    }

    public static String[] statLabels(Player p) {
        return isKeeper(p) ? KEEPER_LABELS : FIELD_LABELS;
    }

    public static CardTier tier(Player p) {
        if (p.isRetired()) return CardTier.ICON;
        return overall(p) >= 89 ? CardTier.ELITE : CardTier.GOLD;
    }

    public static String positionCode(Player p) {
        switch (p.position) {
            case "Gardien": return "G";
            case "Défenseur": return "DC";
            case "Milieu": return "MC";
            case "Milieu offensif": return "MOC";
            case "Ailier": return "AIL";
            default: return "BU";
        }
    }

    /** Drapeau en emoji (indicateurs régionaux), ou chaîne vide si inconnu. */
    public static String flag(Player p) {
        String code = FLAGS.get(p.nationality);
        if (code == null) {
            if ("Anglais".equals(p.nationality)) {
                // Drapeau de l'Angleterre (séquence de sous-division).
                return "🏴󠁧󠁢󠁥󠁮󠁧󠁿";
            }
            return "";
        }
        int first = Character.codePointAt(code, 0) - 'A' + 0x1F1E6;
        int second = Character.codePointAt(code, 1) - 'A' + 0x1F1E6;
        return new String(Character.toChars(first)) + new String(Character.toChars(second));
    }

    /** Code court du club : « Paris Saint-Germain » → PSG, « Liverpool » → LIV. */
    public static String clubCode(String club) {
        if (club == null || club.isEmpty()) return "";
        String known = CLUB_CODES.get(club);
        if (known != null) return known;
        List<String> words = new ArrayList<>();
        for (String w : club.split("[\\s-]+")) {
            if (w.isEmpty() || w.equals("FC") || w.equals("AS") || w.equals("SSC")) continue;
            words.add(w);
        }
        if (words.isEmpty()) return club.substring(0, Math.min(3, club.length())).toUpperCase(Locale.FRANCE);
        if (words.size() == 1) {
            String w = words.get(0);
            return w.substring(0, Math.min(3, w.length())).toUpperCase(Locale.FRANCE);
        }
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (sb.length() < 3) sb.append(Character.toUpperCase(w.charAt(0)));
        }
        return sb.toString();
    }

    public static int[] kit(Player p) {
        if (p.isRetired()) return ICON_KIT;
        int[] kit = KITS.get(p.club);
        if (kit != null) return kit;
        // Couleurs dérivées du nom du club pour les clubs non répertoriés.
        int[] palette = {0xFF1E5AA8, 0xFF0F7B4F, 0xFF8A1538, 0xFF2D2D2D, 0xFF6A2C91, 0xFFC4511A};
        return new int[]{palette[Math.abs(p.club.hashCode()) % palette.length], 0xFFFFFFFF, 0};
    }

    /** Valeur de la collection : somme des notes des cartes possédées. */
    public static int collectionValue(Iterable<Player> owned) {
        int sum = 0;
        for (Player p : owned) sum += overall(p);
        return sum;
    }
}
