package com.example.notepad;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NotesAdapter.OnNoteClickListener {
    private static final int REQUEST_CODE_ADD_NOTE = 1;
    private static final int REQUEST_CODE_EDIT_NOTE = 2;

    private NoteDatabaseHelper dbHelper;
    private RecyclerView notesRecyclerView;
    private NotesAdapter notesAdapter;
    private List<Note> notesList;
    private EditText searchEditText;
    private ImageButton searchButton;
    private FloatingActionButton addNoteButton;
    private Spinner tagSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new NoteDatabaseHelper(this);
        notesRecyclerView = findViewById(R.id.notesRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        addNoteButton = findViewById(R.id.addNoteButton);
        tagSpinner = findViewById(R.id.tagSpinner);

        notesList = new ArrayList<>();
        notesAdapter = new NotesAdapter(this, notesList, this);

        notesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notesRecyclerView.setAdapter(notesAdapter);

        loadNotes();

        // 搜索功能
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String keyword = searchEditText.getText().toString().trim();
                if (!keyword.isEmpty()) {
                    searchNotes(keyword);
                } else {
                    loadNotes();
                }
            }
        });

        // 实时搜索
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String keyword = s.toString().trim();
                if (keyword.isEmpty()) {
                    loadNotes();
                }
            }
        });
        
        // 标签筛选
        tagSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedTag = parent.getItemAtPosition(position).toString();
                if (!selectedTag.equals("所有标签")) {
                    filterNotesByTag(selectedTag);
                } else {
                    loadNotes();
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 添加笔记按钮
        addNoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
                startActivityForResult(intent, REQUEST_CODE_ADD_NOTE);
            }
        });
    }

    // 加载所有笔记
    private void loadNotes() {
        notesList.clear();
        notesList.addAll(dbHelper.getAllNotes());
        notesAdapter.notifyDataSetChanged();
    }

    // 搜索笔记
    private void searchNotes(String keyword) {
        notesList.clear();
        notesList.addAll(dbHelper.searchNotes(keyword));
        notesAdapter.notifyDataSetChanged();
    }
    
    // 按标签筛选笔记
    private void filterNotesByTag(String tag) {
        notesList.clear();
        notesList.addAll(dbHelper.getNotesByTag(tag));
        notesAdapter.notifyDataSetChanged();
    }

    // 点击笔记，进入编辑页面
    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
        intent.putExtra("note", note);
        startActivityForResult(intent, REQUEST_CODE_EDIT_NOTE);
    }

    // 长按笔记，删除笔记
    @Override
    public void onNoteLongClick(final Note note) {
        new AlertDialog.Builder(this)
                .setTitle("删除笔记")
                .setMessage("确定要删除这条笔记吗？")
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteNote(note.getId());
                        loadNotes();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    // 分享笔记
    @Override
    public void onShareButtonClick(Note note) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        
        String shareText = "";
        if (!note.getTitle().isEmpty()) {
            shareText += note.getTitle() + "\n\n";
        }
        shareText += note.getContent();
        if (!note.getTag().isEmpty()) {
            shareText += "\n\n标签: " + note.getTag();
        }
        
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "分享笔记"));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            // 无论是添加还是编辑笔记，都重新加载笔记列表
            loadNotes();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}