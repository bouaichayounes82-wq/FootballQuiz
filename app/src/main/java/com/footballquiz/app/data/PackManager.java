package com.footballquiz.app.data;

import com.footballquiz.app.R;
import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Boutique de packs : tirage d'une carte, gestion des doublons. */
public final class PackManager {

    public enum Pack {
        WELCOME("welcome", R.string.pack_welcome, R.string.pack_welcome_desc, 0, new int[]{100, 0, 0}),
        GOLD("gold", R.string.pack_gold, R.string.pack_gold_desc, 150, new int[]{80, 17, 3}),
        ELITE("elite", R.string.pack_elite, R.string.pack_elite_desc, 400, new int[]{15, 70, 15}),
        ICON("icon", R.string.pack_icon, R.string.pack_icon_desc, 900, new int[]{0, 0, 100});

        public final String id;
        public final int nameRes;
        public final int descRes;
        public final int price;
        /** Probabilités en % pour OR, ÉLITE, ICÔNE. */
        public final int[] odds;

        Pack(String id, int nameRes, int descRes, int price, int[] odds) {
            this.id = id;
            this.nameRes = nameRes;
            this.descRes = descRes;
            this.price = price;
            this.odds = odds;
        }

        public static Pack fromId(String id) {
            for (Pack p : values()) if (p.id.equals(id)) return p;
            return null;
        }
    }

    /** Pièces rendues pour un doublon, selon le niveau de la carte. */
    public static int duplicateRefund(CardTier tier) {
        switch (tier) {
            case ICON: return 250;
            case ELITE: return 100;
            default: return 40;
        }
    }

    public static final class Result {
        public final Pack pack;
        public final Player player;
        public final boolean duplicate;
        public final int refund;

        Result(Pack pack, Player player, boolean duplicate, int refund) {
            this.pack = pack;
            this.player = player;
            this.duplicate = duplicate;
            this.refund = refund;
        }
    }

    private PackManager() {
    }

    /** Tirage pur (testable) : choisit un niveau selon les probabilités puis une carte de ce niveau. */
    public static Player draw(Pack pack, Set<String> owned, Random random) {
        CardTier tier = rollTier(pack, random);
        List<Player> pool = new ArrayList<>();
        List<Player> fresh = new ArrayList<>();
        for (Player p : PlayerRepository.getPlayers()) {
            if (CardRepository.tier(p) != tier) continue;
            pool.add(p);
            if (!owned.contains(p.id)) fresh.add(p);
        }
        if (pool.isEmpty()) pool = PlayerRepository.getPlayers();
        // Le pack de bienvenue garantit une nouvelle carte ; les autres favorisent légèrement les nouveautés.
        boolean preferFresh = pack == Pack.WELCOME || random.nextInt(100) < 35;
        List<Player> source = (preferFresh && !fresh.isEmpty()) ? fresh : pool;
        return source.get(random.nextInt(source.size()));
    }

    static CardTier rollTier(Pack pack, Random random) {
        int roll = random.nextInt(100);
        if (roll < pack.odds[0]) return CardTier.GOLD;
        if (roll < pack.odds[0] + pack.odds[1]) return CardTier.ELITE;
        return CardTier.ICON;
    }

    /**
     * Achète et ouvre un pack : débite les pièces, ajoute la carte ou rembourse le doublon.
     * Le résultat est enregistré avant l'animation, pour qu'on ne puisse pas relancer le tirage.
     *
     * @return null si le pack n'est pas disponible (pièces insuffisantes, bienvenue déjà pris).
     */
    public static Result open(Pack pack, ProgressManager progress, Random random) {
        if (pack == Pack.WELCOME) {
            if (!progress.isWelcomePackAvailable()) return null;
            progress.consumeWelcomePack();
        } else if (!progress.spendCoins(pack.price)) {
            return null;
        }
        Player player = draw(pack, progress.getCollection(), random);
        boolean added = progress.addToCollection(player.id);
        int refund = 0;
        if (!added) {
            refund = duplicateRefund(CardRepository.tier(player));
            progress.addCoins(refund);
        }
        progress.recordPackOpened();
        return new Result(pack, player, !added, refund);
    }
}
