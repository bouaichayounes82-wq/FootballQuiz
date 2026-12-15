package com.footballquiz.app;

import android.app.AlertDialog;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

/** Réglages : son, vibration, pseudo, réinitialisation et informations. */
public class SettingsActivity extends BaseActivity {

    private TextView tvNameValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        bindBack(R.id.btnBack);
        ((TextView) findViewById(R.id.tvScreenEyebrow)).setText(R.string.settings_eyebrow);
        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.settings_title);

        Switch sound = findViewById(R.id.switchSound);
        sound.setChecked(progress.isSoundEnabled());
        sound.setOnCheckedChangeListener((b, checked) -> {
            progress.setSoundEnabled(checked);
            if (checked) fx.correct();
        });
        findViewById(R.id.rowSound).setOnClickListener(v -> sound.toggle());

        Switch vibration = findViewById(R.id.switchVibration);
        vibration.setChecked(progress.isVibrationEnabled());
        vibration.setOnCheckedChangeListener((b, checked) -> {
            progress.setVibrationEnabled(checked);
            if (checked) fx.tap();
        });
        findViewById(R.id.rowVibration).setOnClickListener(v -> vibration.toggle());

        tvNameValue = findViewById(R.id.tvNameValue);
        tvNameValue.setText(progress.getUsername());
        findViewById(R.id.rowName).setOnClickListener(v -> editName());

        findViewById(R.id.rowReset).setOnClickListener(v ->
                confirm(R.string.reset_title, R.string.reset_message, R.string.action_reset, () -> {
                    progress.resetProgress();
                    toast(R.string.reset_done);
                    sound.setChecked(true);
                    vibration.setChecked(true);
                    tvNameValue.setText(progress.getUsername());
                }));

        ((TextView) findViewById(R.id.tvVersion)).setText(getString(R.string.settings_version, versionName()));
    }

    private void editName() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_name, null);
        EditText input = content.findViewById(R.id.etName);
        input.setText(progress.getUsername());
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_edit_name)
                .setView(content)
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String value = input.getText().toString().trim();
                    if (value.isEmpty()) {
                        toast(R.string.profile_name_empty);
                    } else {
                        progress.setUsername(value);
                        tvNameValue.setText(progress.getUsername());
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }
}
