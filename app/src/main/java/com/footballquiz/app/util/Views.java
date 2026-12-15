package com.footballquiz.app.util;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.footballquiz.app.R;
import com.footballquiz.app.model.Clue;

/** Construction des petites vues répétitives. */
public final class Views {

    private Views() {
    }

    public static View addClue(LinearLayout container, Clue clue) {
        View row = LayoutInflater.from(container.getContext()).inflate(R.layout.item_clue, container, false);
        ((ImageView) row.findViewById(R.id.ivClueIcon)).setImageResource(clue.iconRes);
        ((TextView) row.findViewById(R.id.tvClueLabel)).setText(clue.label);
        ((TextView) row.findViewById(R.id.tvClueValue)).setText(clue.value);
        container.addView(row);
        return row;
    }

    /** Bandeau de message : type 0 = info, 1 = succès, 2 = erreur. */
    public static void feedback(TextView view, String text, int type) {
        int bg;
        int color;
        switch (type) {
            case 1:
                bg = R.drawable.bg_feedback_success;
                color = R.color.accent;
                break;
            case 2:
                bg = R.drawable.bg_feedback_error;
                color = R.color.danger;
                break;
            default:
                bg = R.drawable.bg_feedback_info;
                color = R.color.gold;
                break;
        }
        view.setBackgroundResource(bg);
        view.setTextColor(Ui.color(view.getContext(), color));
        view.setText(text);
        if (view.getVisibility() != View.VISIBLE) {
            Anim.fadeIn(view);
        } else {
            Anim.pop(view);
        }
    }

    public static final int INFO = 0;
    public static final int SUCCESS = 1;
    public static final int ERROR = 2;
}
