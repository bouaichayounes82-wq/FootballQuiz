package com.footballquiz.app.model;

/** Ligne d'indice affichée dans une carte (icône + libellé + valeur). */
public final class Clue {

    public final int iconRes;
    public final String label;
    public final String value;

    public Clue(int iconRes, String label, String value) {
        this.iconRes = iconRes;
        this.label = label;
        this.value = value;
    }
}
