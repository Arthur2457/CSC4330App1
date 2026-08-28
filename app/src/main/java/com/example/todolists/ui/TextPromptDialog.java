package com.example.todolists.ui;

import android.content.Context;
import android.text.Editable;
import android.view.LayoutInflater;

import androidx.annotation.StringRes;

import com.example.todolists.databinding.DialogTextInputBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * One small dialog reused for four jobs: new list, rename list, new item, edit
 * item. Writing it once keeps those four flows consistent and keeps the
 * Activities short.
 */
public final class TextPromptDialog {

    public interface OnConfirm {
        void onConfirm(String text);
    }

    private TextPromptDialog() {
    }

    public static void show(Context context,
                            @StringRes int titleRes,
                            @StringRes int hintRes,
                            String initialText,
                            OnConfirm callback) {

        DialogTextInputBinding binding =
                DialogTextInputBinding.inflate(LayoutInflater.from(context));
        binding.inputLayout.setHint(hintRes);

        if (initialText != null) {
            binding.input.setText(initialText);
            binding.input.setSelection(initialText.length());
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle(titleRes)
                .setView(binding.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    Editable editable = binding.input.getText();
                    String text = editable == null ? "" : editable.toString().trim();
                    // Silently ignore an empty submission rather than creating
                    // a nameless list the user then has to hunt down.
                    if (!text.isEmpty()) {
                        callback.onConfirm(text);
                    }
                })
                .show();
    }
}