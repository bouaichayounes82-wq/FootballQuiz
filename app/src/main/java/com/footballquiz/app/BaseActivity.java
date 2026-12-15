package com.footballquiz.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.footballquiz.app.data.ProgressManager;
import com.footballquiz.app.util.Fx;

/**
 * Base commune : accès à la progression, retours son/vibration,
 * transitions d'écran homogènes et boîtes de dialogue.
 */
public abstract class BaseActivity extends Activity {

    protected ProgressManager progress;
    protected Fx fx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        progress = new ProgressManager(this);
        fx = new Fx(this, progress);
    }

    @Override
    public void startActivity(Intent intent) {
        super.startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    /** Remplace l'écran courant par un autre (transition « avant »). */
    protected void replaceWith(Intent intent) {
        super.startActivity(intent);
        super.finish();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    protected void open(Class<?> target) {
        startActivity(new Intent(this, target));
    }

    protected void bindBack(int viewId) {
        View back = findViewById(viewId);
        if (back != null) back.setOnClickListener(v -> finish());
    }

    protected void confirm(int titleRes, int messageRes, int positiveRes, Runnable onConfirm) {
        confirm(titleRes, messageRes, positiveRes, onConfirm, null);
    }

    /** Boîte de confirmation ; {@code onDismiss} est appelé si l'utilisateur annule. */
    protected void confirm(int titleRes, int messageRes, int positiveRes, Runnable onConfirm, Runnable onDismiss) {
        final boolean[] confirmed = {false};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titleRes)
                .setMessage(messageRes)
                .setPositiveButton(positiveRes, (d, w) -> {
                    confirmed[0] = true;
                    onConfirm.run();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .create();
        dialog.setOnDismissListener(d -> {
            if (!confirmed[0] && onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }

    protected void toast(int res) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
    }

    protected void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (fx != null) fx.release();
        super.onDestroy();
    }
}
