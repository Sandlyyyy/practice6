package com.example.practice6;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private static final String FILE_NAME = "note.txt";
    private static final String PREFS_NAME = "NoteFormatPrefs";

    private EditText noteEditor;
    private boolean isBold = false;
    private boolean isItalic = false;
    private float currentTextSize = 18f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        noteEditor = findViewById(R.id.note_editor);
        Button btnBold = findViewById(R.id.btn_bold);
        Button btnItalic = findViewById(R.id.btn_italic);
        Button btnSizeUp = findViewById(R.id.btn_size_up);
        Button btnSizeDown = findViewById(R.id.btn_size_down);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnLoad = findViewById(R.id.btn_load);

        btnBold.setOnClickListener(v -> {
            isBold = !isBold;
            applyTextFormat();
        });

        btnItalic.setOnClickListener(v -> {
            isItalic = !isItalic;
            applyTextFormat();
        });

        btnSizeUp.setOnClickListener(v -> {
            if (currentTextSize < 36f) {
                currentTextSize += 2f;
                applyTextFormat();
            }
        });

        btnSizeDown.setOnClickListener(v -> {
            if (currentTextSize > 12f) {
                currentTextSize -= 2f;
                applyTextFormat();
            }
        });
        btnSave.setOnClickListener(v -> saveNote());

        btnLoad.setOnClickListener(v -> loadNote());

        loadNote();
    }

    private void applyTextFormat() {
        int style = Typeface.NORMAL;
        if (isBold && isItalic) {
            style = Typeface.BOLD_ITALIC;
        } else if (isBold) {
            style = Typeface.BOLD;
        } else if (isItalic) {
            style = Typeface.ITALIC;
        }
        noteEditor.setTypeface(null, style);
        noteEditor.setTextSize(TypedValue.COMPLEX_UNIT_SP, currentTextSize);
    }

    private void saveNote() {
        String text = noteEditor.getText().toString();

        try (FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            fos.write(text.getBytes());

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                    .putBoolean("isBold", isBold)
                    .putBoolean("isItalic", isItalic)
                    .putFloat("textSize", currentTextSize)
                    .apply();

            Toast.makeText(this, "Заметка сохранена", Toast.LENGTH_SHORT).show();
        } catch (IOException ex) {
            Toast.makeText(this, "Ошибка сохранения: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadNote() {
        try (FileInputStream fin = openFileInput(FILE_NAME)) {
            byte[] bytes = new byte[fin.available()];
            fin.read(bytes);
            String text = new String(bytes);
            noteEditor.setText(text);
            noteEditor.setSelection(text.length());

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            isBold = prefs.getBoolean("isBold", false);
            isItalic = prefs.getBoolean("isItalic", false);
            currentTextSize = prefs.getFloat("textSize", 18f);
            applyTextFormat();

            Toast.makeText(this, "Заметка загружена", Toast.LENGTH_SHORT).show();
        } catch (IOException ex) {
        }
    }
}