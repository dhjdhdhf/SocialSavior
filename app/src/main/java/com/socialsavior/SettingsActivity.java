package com.socialsavior;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsActivity extends AppCompatActivity {

    private TextInputEditText edtApiUrl, edtApiKey, edtModel;
    private Button btnSave, btnCustomPrompt;
    private ApiManager apiManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        apiManager = new ApiManager(this);
        
        Toolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("SETTINGS");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        initViews();
        loadSavedSettings();
        setupListeners();
    }

    private void initViews() {
        edtApiUrl = findViewById(R.id.edtApiUrl);
        edtApiKey = findViewById(R.id.edtApiKey);
        edtModel = findViewById(R.id.edtModel);
        btnSave = findViewById(R.id.btnSave);
        btnCustomPrompt = findViewById(R.id.btnCustomPrompt);
    }

    private void loadSavedSettings() {
        edtApiUrl.setText(apiManager.getApiUrl());
        String savedKey = apiManager.getApiKey();
        if (!TextUtils.isEmpty(savedKey) && savedKey.length() > 8) {
            edtApiKey.setText(savedKey.substring(0, 8) + "..." + savedKey.substring(savedKey.length() - 4));
        }
        edtModel.setText(apiManager.getModel());
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveSettings());
        btnCustomPrompt.setOnClickListener(v -> showCustomPromptDialog());
    }

    private void showCustomPromptDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_custom_prompt, null);
        builder.setView(dialogView);

        RadioGroup rgPromptRole = dialogView.findViewById(R.id.rgPromptRole);
        EditText edtCustomPrompt = dialogView.findViewById(R.id.edtCustomPrompt);

        String currentRole = apiManager.getRole();
        switch (currentRole) {
            case "colleague": rgPromptRole.check(R.id.rbPromptColleague); break;
            case "lover": rgPromptRole.check(R.id.rbPromptLover); break;
            case "friend": rgPromptRole.check(R.id.rbPromptFriend); break;
            default: rgPromptRole.check(R.id.rbPromptDefault); break;
        }

        String roleKey = currentRole;
        if (roleKey == null) roleKey = "default";
        String currentPrompt = apiManager.getPrompt(roleKey);
        if (currentPrompt != null) {
            edtCustomPrompt.setText(currentPrompt);
        }

        rgPromptRole.setOnCheckedChangeListener((group, checkedId) -> {
            String selectedRole;
            if (checkedId == R.id.rbPromptColleague) selectedRole = "colleague";
            else if (checkedId == R.id.rbPromptLover) selectedRole = "lover";
            else if (checkedId == R.id.rbPromptFriend) selectedRole = "friend";
            else selectedRole = "default";
            String prompt = apiManager.getPrompt(selectedRole);
            edtCustomPrompt.setText(prompt != null ? prompt : "");
        });

        builder.setTitle("自定义角色 Prompt")
                .setPositiveButton("保存", (dialog, which) -> {
                    String selectedRole;
                    if (rgPromptRole.getCheckedRadioButtonId() == R.id.rbPromptColleague) selectedRole = "colleague";
                    else if (rgPromptRole.getCheckedRadioButtonId() == R.id.rbPromptLover) selectedRole = "lover";
                    else if (rgPromptRole.getCheckedRadioButtonId() == R.id.rbPromptFriend) selectedRole = "friend";
                    else selectedRole = "default";
                    apiManager.savePrompt(selectedRole, edtCustomPrompt.getText().toString());
                    Toast.makeText(this, "Prompt 已保存", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void saveSettings() {
        String apiUrl = edtApiUrl.getText().toString().trim();
        String apiKey = edtApiKey.getText().toString().trim();
        String model = edtModel.getText().toString().trim();
        
        if (TextUtils.isEmpty(apiUrl)) {
            Toast.makeText(this, "请输入API地址", Toast.LENGTH_SHORT).show();
            return;
        }

        apiManager.saveApiUrl(apiUrl);
        apiManager.saveModel(model);
        apiManager.saveRole(apiManager.getRole());
        if (!apiKey.contains("...")) {
            apiManager.saveApiKey(apiKey);
        }
        
        Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show();
    }
}
