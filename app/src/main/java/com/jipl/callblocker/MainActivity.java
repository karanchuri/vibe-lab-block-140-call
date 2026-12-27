package com.jipl.callblocker;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private MaterialButton btnEnableRole, btnToggleTheme, btnRestore140, btnClearLogs;
    private MaterialButton btnAppSettings, btnBatterySettings;
    private TextView tvStatus, tvEmptyRegex, tvEmptyLogs;
    private TextInputEditText etRegex;

    private final List<String> regexList = new ArrayList<>();
    private final List<String> logList = new ArrayList<>();
    private RegexAdapter regexAdapter;
    private LogAdapter logAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(StorageHelper.getThemeMode(this));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnEnableRole = findViewById(R.id.btnEnableRole);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnRestore140 = findViewById(R.id.btnRestore140);
        btnClearLogs = findViewById(R.id.btnClearLogs);
        btnAppSettings = findViewById(R.id.btnAppSettings);
        btnBatterySettings = findViewById(R.id.btnBatterySettings);

        tvStatus = findViewById(R.id.tvStatus);
        tvEmptyRegex = findViewById(R.id.tvEmptyRegex);
        tvEmptyLogs = findViewById(R.id.tvEmptyLogs);
        etRegex = findViewById(R.id.etRegex);
        MaterialButton btnAddRegex = findViewById(R.id.btnAddRegex);

        RecyclerView rvRegex = findViewById(R.id.rvRegex);
        RecyclerView rvBlockedLogs = findViewById(R.id.rvBlockedLogs);

        rvRegex.setLayoutManager(new LinearLayoutManager(this));
        rvRegex.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        regexAdapter = new RegexAdapter(regexList, position -> {
            StorageHelper.removeRegex(this, position);
            refreshLists();
        });
        rvRegex.setAdapter(regexAdapter);

        rvBlockedLogs.setLayoutManager(new LinearLayoutManager(this));
        rvBlockedLogs.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        logAdapter = new LogAdapter(logList);
        rvBlockedLogs.setAdapter(logAdapter);

        updateThemeButtonText();
        btnToggleTheme.setOnClickListener(v -> toggleTheme());
        btnEnableRole.setOnClickListener(v -> requestRequiredPermissions());

        // Navigation shortcuts to settings pages
        btnAppSettings.setOnClickListener(v -> openAppSettings());
        btnBatterySettings.setOnClickListener(v -> openBatteryOptimizationSettings());

        btnRestore140.setOnClickListener(v -> {
            StorageHelper.restoreDefault140Regex(this);
            refreshLists();
            Toast.makeText(this, "140 series rule restored", Toast.LENGTH_SHORT).show();
        });

        btnAddRegex.setOnClickListener(v -> {
            String input = etRegex.getText() != null ? etRegex.getText().toString().trim() : "";
            if (input.isEmpty()) return;
            try {
                Pattern.compile(input);
                StorageHelper.addRegex(this, input);
                etRegex.setText("");
                refreshLists();
            } catch (PatternSyntaxException e) {
                Toast.makeText(this, "Invalid regex pattern", Toast.LENGTH_SHORT).show();
            }
        });

        btnClearLogs.setOnClickListener(v -> {
            StorageHelper.clearBlockedLogs(this);
            refreshLists();
        });

        updatePermissionStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStatus();
        refreshLists();
    }

    private void toggleTheme() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        int newMode = (currentNightMode == Configuration.UI_MODE_NIGHT_YES)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES;
        StorageHelper.setThemeMode(this, newMode);
        AppCompatDelegate.setDefaultNightMode(newMode);
    }

    private void updateThemeButtonText() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        btnToggleTheme.setText(currentNightMode == Configuration.UI_MODE_NIGHT_YES ? "Light" : "Dark");
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open Application Settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void openBatteryOptimizationSettings() {
        Intent intent = new Intent();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            // Request direct bypass if supported, otherwise go to broad optimize-list list
            if (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName())) {
                Toast.makeText(this, "Battery optimization already ignored!", Toast.LENGTH_SHORT).show();
                return;
            }
            intent.setAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        } else {
            intent.setAction(Settings.ACTION_SETTINGS);
        }
        try {
            startActivity(intent);
        } catch (Exception e) {
            // Fallback for custom ROMs
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception ignored) {
                Toast.makeText(this, "Unable to open Battery Settings", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void refreshLists() {
        regexList.clear();
        regexList.addAll(StorageHelper.getRegexList(this));
        regexAdapter.notifyDataSetChanged();
        tvEmptyRegex.setVisibility(regexList.isEmpty() ? View.VISIBLE : View.GONE);

        btnRestore140.setVisibility(StorageHelper.hasDefault140Regex(this) ? View.GONE : View.VISIBLE);

        logList.clear();
        logList.addAll(StorageHelper.getBlockedLogs(this));
        logAdapter.notifyDataSetChanged();
        tvEmptyLogs.setVisibility(logList.isEmpty() ? View.VISIBLE : View.GONE);
        btnClearLogs.setVisibility(logList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private String[] getRequiredPermissions() {
        List<String> perms = new ArrayList<>();
        perms.add(Manifest.permission.READ_PHONE_STATE);
        perms.add(Manifest.permission.READ_CALL_LOG);
        perms.add(Manifest.permission.ANSWER_PHONE_CALLS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        return perms.toArray(new String[0]);
    }

    private boolean hasAllPermissions() {
        for (String perm : getRequiredPermissions()) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestRequiredPermissions() {
        ActivityCompat.requestPermissions(this, getRequiredPermissions(), PERMISSION_REQUEST_CODE);
    }

    private void updatePermissionStatus() {
        if (hasAllPermissions()) {
            tvStatus.setText("Active  •  Blocking in background");
            btnEnableRole.setVisibility(View.GONE);
        } else {
            tvStatus.setText("Inactive  •  Permissions required");
            btnEnableRole.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            updatePermissionStatus();
        }
    }

    // --- RecyclerView Adapters ---

    interface OnDeleteClick {
        void onDelete(int position);
    }

    private static class RegexAdapter extends RecyclerView.Adapter<RegexAdapter.ViewHolder> {
        private final List<String> items;
        private final OnDeleteClick listener;

        RegexAdapter(List<String> items, OnDeleteClick listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_regex, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.tvPattern.setText(items.get(position));
            holder.btnDelete.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onDelete(pos);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvPattern;
            MaterialButton btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                tvPattern = itemView.findViewById(R.id.tvRegexPattern);
                btnDelete = itemView.findViewById(R.id.btnDeleteRegex);
            }
        }
    }

    private static class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {
        private final List<String> items;

        LogAdapter(List<String> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String entry = items.get(position);
            String[] parts = entry.split("\\|", 2);
            holder.tvNumber.setText(parts[0]);
            holder.tvTime.setText(parts.length > 1 ? parts[1] : "");
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNumber, tvTime;

            ViewHolder(View itemView) {
                super(itemView);
                tvNumber = itemView.findViewById(R.id.tvBlockedNumber);
                tvTime = itemView.findViewById(R.id.tvBlockedTime);
            }
        }
    }
}