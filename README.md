# Football Quiz — v2.1 (Android, Java/XML)

Quiz football hors ligne : six modes de jeu, progression, collection de cartes et succès.
Aucune dépendance externe — uniquement le framework Android.

## Ouvrir le projet
1. Décompresser l'archive et ouvrir le dossier `FootballQuizFull` dans Android Studio (`File > Open`).
2. Laisser Gradle se synchroniser, puis lancer sur un émulateur ou un appareil (Android 6.0+, API 23).

## Modes de jeu
| Mode | Principe |
|---|---|
| **Joueur Mystère** | 10 joueurs, 45 s chacun, 3 vies. Indices progressifs (1 gratuit, puis 10 et 20 pièces), bouton « Passer » (coûte une vie), bonus de série et de temps. |
| **Enquête Carrière** | Retrouver le joueur à partir de son parcours. 3 paliers d'indices : 300, 200 puis 100 points. Une erreur débloque l'indice suivant. |
| **Qui suis-je ?** | QCM à 4 propositions, 15 s par question. Les mauvaises réponses sont choisies parmi des joueurs au même poste. |
| **Club Mystère** | QCM sur le club actuel ou les anciens clubs d'un joueur. |
| **Contre-la-montre** | 60 s, questions mélangées, −3 s par erreur. |
| **Duel** | 2 joueurs sur le même téléphone, écran de passage de relais entre chaque manche. |

## Cartes de joueurs et packs (v2.1)
- **Cartes dessinées en code** (`ui/PlayerCardView`) : écusson, note globale, poste, drapeau, code du club,
  buste stylisé au maillot du club, nom et 6 statistiques (VIT, TIR, PAS, DRI, DEF, PHY ;
  PLO, ARR, DÉG, RÉF, VIT, PLA pour les gardiens). Reflet lumineux animé.
- **3 niveaux** : Or (14 cartes), Élite — note ≥ 89 (11), Icône — légendes retraitées (30).
- **Collection** : album en grille, filtres par niveau, tri par note ou par nom, valeur de la collection.
- **Fiche carte** : grande carte qui s'incline en 3D sous le doigt, rayons lumineux, barres de stats, parcours.
- **Packs** : Bienvenue (offert), Or (150), Élite (400), Icône (900 pièces). Probabilités affichées,
  doublons convertis en pièces (40 / 100 / 250).
- **Ouverture animée** : le pack tremble, flash, puis révélation drapeau → poste → club pour les cartes
  Élite et Icône, la carte se retourne sous les confettis.
- **Photos facultatives** : voir `PHOTOS_JOUEURS.md`. Sans photo, la carte affiche le buste stylisé.

## Progression
- XP et niveaux (500 XP/niveau) avec titres : Débutant → Légende.
- Pièces : gagnées en jouant, dépensées pour les indices.
- **Bonus quotidien** avec série de jours (25 à 115 pièces).
- **Records** par mode, **12 succès** (+50 pièces chacun).
- **Collection** : chaque joueur trouvé débloque sa carte (rareté Commun / Rare / Épique).
- Pseudo modifiable, réglages son et vibration, réinitialisation avec confirmation.

## Architecture
```
app/src/main/java/com/footballquiz/app/
├── BaseActivity.java        Transitions, dialogues, accès progression/effets
├── MainActivity.java        Accueil
├── GameModeActivity.java    Liste des modes + routage vers le bon écran
├── MysteryPlayerActivity.java
├── QuizActivity.java        Carrière, Qui suis-je ?, Club, Contre-la-montre, Duel
├── ResultActivity.java      Bilan, étoiles, récompenses, succès, partage
├── CollectionActivity.java  Album filtrable
├── CardDetailActivity.java  Fiche d'une carte (inclinaison 3D)
├── PacksActivity.java       Boutique de packs
├── PackOpenActivity.java    Ouverture animée
├── ProfileActivity.java     Statistiques, records, succès
├── SettingsActivity.java
├── data/    PlayerRepository (55 joueurs), CardRepository (notes, drapeaux, maillots),
│            PackManager, ProgressManager, Achievement
├── game/    AnswerMatcher (tolérance fautes/surnoms), QuestionFactory (QCM)
├── model/   Player, Question, Clue, GameMode, GameResult, CardTier
├── ui/      PlayerCardView, PackView, RaysView, ConfettiView
└── util/    Anim, Fx (son + vibration), Ui, Views
```
Ressources : design system dans `values/colors.xml` et `values/styles.xml`, textes dans
`values/strings.xml`, icônes vectorielles dans `drawable/ic_*.xml`.

## Ajouter un joueur
Dans `PlayerRepository`, ajouter une entrée :
```java
new Player("p56", "Nom Complet", "Nationalité", "Poste", "Club actuel ou RET",
        c("Ancien club 1", "Ancien club 2"), 1995, 2,
        "Indice de carrière.", "Surnom 1", "Surnom 2"),
```
puis sa note et ses 6 statistiques dans `CardRepository` (`r("p56", 85, ...)`).
Garder exactement la même orthographe des clubs d'un joueur à l'autre (les QCM s'en servent).
Les clubs actuels sont à vérifier à chaque mercato.

## Backend Supabase
Le dossier `backend/sql` contient un schéma initial. L'application fonctionne sans backend ;
une synchronisation devra garder les opérations sensibles côté serveur, avec des politiques RLS.

## Données et droits
Aucun logo ni photo fournis. Les notes sont propres au jeu. Pour ajouter des photos, n'utiliser
que des images dont vous avez les droits (voir `PHOTOS_JOUEURS.md`).
