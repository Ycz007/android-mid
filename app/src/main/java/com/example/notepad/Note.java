package com.example.notepad;

import java.io.Serializable;

public class Note implements Serializable {
    private int id;
    private String title;
    private String content;
    private long timestamp;
    private String tag;

    public Note() {
    }

    public Note(String title, String content, long timestamp, String tag) {
        this.title = title;
        this.content = content;
        this.timestamp = timestamp;
        this.tag = tag;
    }

    public Note(int id, String title, String content, long timestamp, String tag) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.timestamp = timestamp;
        this.tag = tag;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }
}