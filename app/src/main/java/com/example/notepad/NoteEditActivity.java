package com.example.notepad;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class NoteEditActivity extends AppCompatActivity {
    private EditText noteTitleEditText;
    private EditText noteContentEditText;
    private Spinner noteTagSpinner;
    private Button saveNoteButton;
    private NoteDatabaseHelper dbHelper;
    private Note existingNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        dbHelper = new NoteDatabaseHelper(this);
        noteTitleEditText = findViewById(R.id.noteTitleEditText);
        noteContentEditText = findViewById(R.id.noteContentEditText);
        noteTagSpinner = findViewById(R.id.noteTagSpinner);
        saveNoteButton = findViewById(R.id.saveNoteButton);

        // 设置Spinner默认选中"无"
        noteTagSpinner.setSelection(0);

        // 检查是否是编辑模式
        Intent intent = getIntent();
        if (intent.hasExtra("note")) {
            existingNote = (Note) intent.getSerializableExtra("note");
            noteTitleEditText.setText(existingNote.getTitle());
            noteContentEditText.setText(existingNote.getContent());
            
            // 设置标签Spinner选中状态
            String tag = existingNote.getTag();
            if (tag != null) {
                switch (tag) {
                    case "工作":
                        noteTagSpinner.setSelection(1);
                        break;
                    case "生活":
                        noteTagSpinner.setSelection(2);
                        break;
                    case "学习":
                        noteTagSpinner.setSelection(3);
                        break;
                    case "其他":
                        noteTagSpinner.setSelection(4);
                        break;
                    default:
                        noteTagSpinner.setSelection(0);
                }
            }
        }

        // 保存按钮点击事件
        saveNoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });
    }

    private void saveNote() {
        String title = noteTitleEditText.getText().toString().trim();
        String content = noteContentEditText.getText().toString().trim();
        String tag = null;
        
        // 获取选中的标签，如果是"无"则设为null
        int selectedTagIndex = noteTagSpinner.getSelectedItemPosition();
        switch (selectedTagIndex) {
            case 1:
                tag = "工作";
                break;
            case 2:
                tag = "生活";
                break;
            case 3:
                tag = "学习";
                break;
            case 4:
                tag = "其他";
                break;
            default:
                tag = null; // "无"选项
        }
        
        long timestamp = System.currentTimeMillis();

        if (existingNote != null) {
            // 更新现有笔记
            existingNote.setTitle(title);
            existingNote.setContent(content);
            existingNote.setTag(tag);
            existingNote.setTimestamp(timestamp);
            dbHelper.updateNote(existingNote);
        } else {
            // 创建新笔记
            Note newNote = new Note(title, content, timestamp, tag);
            dbHelper.addNote(newNote);
        }

        // 返回主界面，并设置结果为OK
        setResult(RESULT_OK);
        finish();
    }
}