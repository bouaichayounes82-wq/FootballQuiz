package com.footballquiz.app.data;

import com.footballquiz.app.model.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Base de joueurs locale (hors ligne).
 *
 * Difficulté : 1 = star incontournable, 2 = joueur connu, 3 = pour connaisseurs.
 * Les clubs utilisent toujours la même orthographe pour que les QCM restent cohérents.
 * Les clubs actuels reflètent la situation connue fin 2025 / début 2026 : à vérifier
 * et mettre à jour à chaque mercato.
 */
public final class PlayerRepository {

    private PlayerRepository() {
    }

    private static String[] c(String... clubs) {
        return clubs;
    }

    private static final String RET = Player.RETIRED;

    private static final List<Player> PLAYERS = Collections.unmodifiableList(Arrays.asList(

            // ===== Stars en activité =====
            new Player("p01", "Lionel Messi", "Argentin", "Attaquant", "Inter Miami",
                    c("FC Barcelone", "Paris Saint-Germain"), 1987, 1,
                    "Champion du monde 2022 et huit fois Ballon d'Or.", "Leo Messi", "La Pulga"),
            new Player("p02", "Cristiano Ronaldo", "Portugais", "Attaquant", "Al Nassr",
                    c("Sporting CP", "Manchester United", "Real Madrid", "Juventus"), 1985, 1,
                    "Cinq Ligues des champions et record de buts en sélection.", "CR7"),
            new Player("p03", "Kylian Mbappé", "Français", "Attaquant", "Real Madrid",
                    c("AS Monaco", "Paris Saint-Germain"), 1998, 1,
                    "Champion du monde 2018 à seulement 19 ans.", "Mbappe"),
            new Player("p04", "Erling Haaland", "Norvégien", "Attaquant", "Manchester City",
                    c("Molde", "RB Salzbourg", "Borussia Dortmund"), 2000, 1,
                    "Record de 36 buts sur une saison de Premier League."),
            new Player("p05", "Kevin De Bruyne", "Belge", "Milieu", "Naples",
                    c("KRC Genk", "Chelsea", "VfL Wolfsburg", "Manchester City"), 1991, 2,
                    "Meneur de jeu aux passes millimétrées, ex-capitaine de City.", "KDB"),
            new Player("p06", "Neymar Jr", "Brésilien", "Attaquant", "Santos",
                    c("FC Barcelone", "Paris Saint-Germain", "Al Hilal"), 1992, 1,
                    "Meilleur buteur de l'histoire de la Seleção.", "Neymar"),
            new Player("p07", "Mohamed Salah", "Égyptien", "Attaquant", "Liverpool",
                    c("FC Bâle", "Chelsea", "Fiorentina", "AS Rome"), 1992, 1,
                    "Le « Pharaon », buteur emblématique d'Anfield.", "Mo Salah"),
            new Player("p08", "Jude Bellingham", "Anglais", "Milieu", "Real Madrid",
                    c("Birmingham City", "Borussia Dortmund"), 2003, 1,
                    "Ligue des champions remportée dès sa première saison à Madrid."),
            new Player("p09", "Luka Modrić", "Croate", "Milieu", "AC Milan",
                    c("Dinamo Zagreb", "Tottenham", "Real Madrid"), 1985, 2,
                    "Ballon d'Or 2018 et finaliste du Mondial la même année.", "Modric"),
            new Player("p10", "Sergio Ramos", "Espagnol", "Défenseur", "Monterrey",
                    c("Séville FC", "Real Madrid", "Paris Saint-Germain"), 1986, 2,
                    "Égalisation à la 93e minute en finale de C1 2014."),
            new Player("p11", "Manuel Neuer", "Allemand", "Gardien", "Bayern Munich",
                    c("Schalke 04"), 1986, 2,
                    "Champion du monde 2014, pionnier du gardien-libéro."),
            new Player("p12", "Sadio Mané", "Sénégalais", "Attaquant", "Al Nassr",
                    c("FC Metz", "RB Salzbourg", "Southampton", "Liverpool", "Bayern Munich"), 1992, 2,
                    "Tir au but décisif de la CAN 2021 remportée par le Sénégal.", "Mane"),
            new Player("p13", "Riyad Mahrez", "Algérien", "Ailier", "Al Ahli",
                    c("Le Havre", "Leicester City", "Manchester City"), 1991, 2,
                    "Champion d'Angleterre surprise avec Leicester en 2016."),
            new Player("p14", "Yassine Bounou", "Marocain", "Gardien", "Al Hilal",
                    c("Girona", "Séville FC"), 1991, 2,
                    "Rempart du Maroc demi-finaliste du Mondial 2022.", "Bono"),
            new Player("p15", "Vinícius Júnior", "Brésilien", "Ailier", "Real Madrid",
                    c("Flamengo"), 2000, 1,
                    "Élu FIFA The Best 2024.", "Vinicius Jr", "Vini Jr", "Vinicius"),
            new Player("p16", "Lamine Yamal", "Espagnol", "Ailier", "FC Barcelone",
                    c(), 2007, 1,
                    "Champion d'Europe 2024 avec l'Espagne à 17 ans.", "Yamal"),
            new Player("p17", "Harry Kane", "Anglais", "Attaquant", "Bayern Munich",
                    c("Tottenham"), 1993, 1,
                    "Meilleur buteur de l'histoire de l'équipe d'Angleterre."),
            new Player("p18", "Virgil van Dijk", "Néerlandais", "Défenseur", "Liverpool",
                    c("FC Groningue", "Celtic", "Southampton"), 1991, 2,
                    "Capitaine des Reds, défenseur dominant dans les airs.", "Van Dijk", "VVD"),
            new Player("p19", "Achraf Hakimi", "Marocain", "Défenseur", "Paris Saint-Germain",
                    c("Real Madrid", "Borussia Dortmund", "Inter Milan"), 1998, 2,
                    "Latéral ultra-rapide, vainqueur de la Ligue des champions 2025."),
            new Player("p20", "Ousmane Dembélé", "Français", "Ailier", "Paris Saint-Germain",
                    c("Stade Rennais", "Borussia Dortmund", "FC Barcelone"), 1997, 1,
                    "Ballon d'Or 2025.", "Dembele"),
            new Player("p21", "Rodri", "Espagnol", "Milieu", "Manchester City",
                    c("Villarreal", "Atlético Madrid"), 1996, 2,
                    "Ballon d'Or 2024 et champion d'Europe la même année.", "Rodrigo Hernandez"),
            new Player("p22", "Pedri", "Espagnol", "Milieu", "FC Barcelone",
                    c("UD Las Palmas"), 2002, 2,
                    "Golden Boy 2021, cerveau du milieu barcelonais.", "Pedro Gonzalez"),
            new Player("p23", "Khvicha Kvaratskhelia", "Géorgien", "Ailier", "Paris Saint-Germain",
                    c("Rubin Kazan", "Naples"), 2001, 3,
                    "Champion d'Italie 2023 avec Naples.", "Kvara", "Kvaratskhelia"),
            new Player("p24", "Jamal Musiala", "Allemand", "Milieu offensif", "Bayern Munich",
                    c(), 2003, 2,
                    "Formé en partie à Chelsea avant de choisir l'Allemagne."),
            new Player("p25", "Thibaut Courtois", "Belge", "Gardien", "Real Madrid",
                    c("KRC Genk", "Atlético Madrid", "Chelsea"), 1992, 2,
                    "Homme du match de la finale de Ligue des champions 2022."),

            // ===== Légendes =====
            new Player("p26", "Zinedine Zidane", "Français", "Milieu", RET,
                    c("AS Cannes", "Girondins de Bordeaux", "Juventus", "Real Madrid"), 1972, 1,
                    "Doublé de la tête en finale du Mondial 1998.", "Zizou", "Zidane"),
            new Player("p27", "Ronaldinho", "Brésilien", "Milieu offensif", RET,
                    c("Grêmio", "Paris Saint-Germain", "FC Barcelone", "AC Milan"), 1980, 1,
                    "Ballon d'Or 2005, magicien du dribble."),
            new Player("p28", "Andrés Iniesta", "Espagnol", "Milieu", RET,
                    c("FC Barcelone", "Vissel Kobe"), 1984, 2,
                    "Buteur en finale de la Coupe du monde 2010.", "Iniesta"),
            new Player("p29", "Didier Drogba", "Ivoirien", "Attaquant", RET,
                    c("En Avant Guingamp", "Olympique de Marseille", "Chelsea", "Galatasaray"), 1978, 2,
                    "Héros de la finale de Ligue des champions 2012 avec Chelsea."),
            new Player("p30", "Paolo Maldini", "Italien", "Défenseur", RET,
                    c("AC Milan"), 1968, 2,
                    "A passé toute sa carrière dans un seul club."),
            new Player("p31", "Thierry Henry", "Français", "Attaquant", RET,
                    c("AS Monaco", "Juventus", "Arsenal", "FC Barcelone"), 1977, 1,
                    "Meilleur buteur de l'histoire d'Arsenal.", "Titi"),
            new Player("p32", "Pelé", "Brésilien", "Attaquant", RET,
                    c("Santos", "New York Cosmos"), 1940, 1,
                    "Seul joueur triple champion du monde.", "Pele", "Edson Arantes do Nascimento"),
            new Player("p33", "Diego Maradona", "Argentin", "Milieu offensif", RET,
                    c("Boca Juniors", "FC Barcelone", "Naples"), 1960, 1,
                    "La « main de Dieu » et le but du siècle au Mondial 1986.", "El Pibe de Oro"),
            new Player("p34", "Johan Cruyff", "Néerlandais", "Attaquant", RET,
                    c("Ajax", "FC Barcelone", "Feyenoord"), 1947, 2,
                    "Triple Ballon d'Or, figure du « football total »."),
            new Player("p35", "Franz Beckenbauer", "Allemand", "Défenseur", RET,
                    c("Bayern Munich", "New York Cosmos", "Hambourg SV"), 1945, 2,
                    "« Der Kaiser », champion du monde comme joueur et sélectionneur."),
            new Player("p36", "Ronaldo Nazário", "Brésilien", "Attaquant", RET,
                    c("PSV Eindhoven", "FC Barcelone", "Inter Milan", "Real Madrid", "AC Milan"), 1976, 1,
                    "« O Fenômeno », champion du monde 1994 et 2002.", "Ronaldo", "R9", "Ronaldo Nazario"),
            new Player("p37", "Kaká", "Brésilien", "Milieu offensif", RET,
                    c("São Paulo", "AC Milan", "Real Madrid", "Orlando City"), 1982, 2,
                    "Ballon d'Or 2007.", "Kaka", "Ricardo Kaka"),
            new Player("p38", "Andrea Pirlo", "Italien", "Milieu", RET,
                    c("Inter Milan", "AC Milan", "Juventus", "New York City FC"), 1979, 2,
                    "Champion du monde 2006, maître du tir de la panenka."),
            new Player("p39", "Gianluigi Buffon", "Italien", "Gardien", RET,
                    c("Parme", "Juventus", "Paris Saint-Germain"), 1978, 1,
                    "Gardien champion du monde 2006, légende de la Juventus.", "Gigi Buffon"),
            new Player("p40", "Xavi Hernández", "Espagnol", "Milieu", RET,
                    c("FC Barcelone", "Al Sadd"), 1980, 2,
                    "Métronome de l'Espagne championne du monde 2010.", "Xavi"),
            new Player("p41", "Wayne Rooney", "Anglais", "Attaquant", RET,
                    c("Everton", "Manchester United", "DC United", "Derby County"), 1985, 1,
                    "Meilleur buteur de l'histoire de Manchester United."),
            new Player("p42", "Steven Gerrard", "Anglais", "Milieu", RET,
                    c("Liverpool", "LA Galaxy"), 1980, 2,
                    "Capitaine du « miracle d'Istanbul » en 2005."),
            new Player("p43", "Frank Lampard", "Anglais", "Milieu", RET,
                    c("West Ham", "Chelsea", "Manchester City", "New York City FC"), 1978, 2,
                    "Meilleur buteur de l'histoire de Chelsea."),
            new Player("p44", "Samuel Eto'o", "Camerounais", "Attaquant", RET,
                    c("RCD Majorque", "FC Barcelone", "Inter Milan", "Chelsea"), 1981, 2,
                    "Quatre fois Ballon d'Or africain, triplé historique avec l'Inter.", "Eto'o", "Etoo"),
            new Player("p45", "Roberto Carlos", "Brésilien", "Défenseur", RET,
                    c("Palmeiras", "Inter Milan", "Real Madrid", "Fenerbahçe"), 1973, 2,
                    "Son coup franc « impossible » contre la France en 1997."),
            new Player("p46", "Iker Casillas", "Espagnol", "Gardien", RET,
                    c("Real Madrid", "FC Porto"), 1981, 2,
                    "Capitaine de l'Espagne championne du monde 2010.", "San Iker"),
            new Player("p47", "Zlatan Ibrahimović", "Suédois", "Attaquant", RET,
                    c("Ajax", "Juventus", "Inter Milan", "FC Barcelone", "AC Milan",
                            "Paris Saint-Germain", "Manchester United"), 1981, 1,
                    "Meilleur buteur de l'histoire de la Suède.", "Zlatan", "Ibrahimovic", "Ibra"),
            new Player("p48", "Arjen Robben", "Néerlandais", "Ailier", RET,
                    c("PSV Eindhoven", "Chelsea", "Real Madrid", "Bayern Munich"), 1984, 2,
                    "Buteur en finale de la Ligue des champions 2013."),
            new Player("p49", "Eden Hazard", "Belge", "Ailier", RET,
                    c("Lille", "Chelsea", "Real Madrid"), 1991, 2,
                    "Champion de France avec Lille en 2011."),
            new Player("p50", "Rabah Madjer", "Algérien", "Attaquant", RET,
                    c("NA Hussein Dey", "Racing Paris", "FC Porto", "Valence"), 1958, 3,
                    "Sa talonnade en finale de Coupe des clubs champions 1987."),
            new Player("p51", "George Weah", "Libérien", "Attaquant", RET,
                    c("AS Monaco", "Paris Saint-Germain", "AC Milan", "Chelsea"), 1966, 2,
                    "Seul Ballon d'Or africain de l'histoire (1995)."),
            new Player("p52", "Philipp Lahm", "Allemand", "Défenseur", RET,
                    c("VfB Stuttgart", "Bayern Munich"), 1983, 3,
                    "Capitaine de l'Allemagne championne du monde 2014."),
            new Player("p53", "Fabio Cannavaro", "Italien", "Défenseur", RET,
                    c("Naples", "Parme", "Inter Milan", "Juventus", "Real Madrid"), 1973, 2,
                    "Ballon d'Or 2006, capitaine de l'Italie championne du monde."),
            new Player("p54", "Michel Platini", "Français", "Milieu offensif", RET,
                    c("AS Nancy-Lorraine", "AS Saint-Étienne", "Juventus"), 1955, 2,
                    "Trois Ballons d'Or consécutifs (1983 à 1985)."),
            new Player("p55", "Sergio Agüero", "Argentin", "Attaquant", RET,
                    c("Independiente", "Atlético Madrid", "Manchester City", "FC Barcelone"), 1988, 2,
                    "But du titre à la 94e minute avec City en 2012.", "Aguero", "Kun Aguero")
    ));

    public static List<Player> getPlayers() {
        return new ArrayList<>(PLAYERS);
    }

    public static int getPlayerCount() {
        return PLAYERS.size();
    }

    public static Player findById(String id) {
        if (id == null) {
            return null;
        }
        for (Player player : PLAYERS) {
            if (player.id.equals(id)) {
                return player;
            }
        }
        return null;
    }

    /** Ensemble de tous les clubs cités (pour générer des mauvaises réponses crédibles). */
    public static List<String> getAllClubs() {
        Set<String> clubs = new LinkedHashSet<>();
        for (Player p : PLAYERS) {
            clubs.addAll(p.allClubs());
        }
        return new ArrayList<>(clubs);
    }

    public static List<String> getAllNationalities() {
        Set<String> values = new LinkedHashSet<>();
        for (Player p : PLAYERS) {
            values.add(p.nationality);
        }
        return new ArrayList<>(values);
    }
}
