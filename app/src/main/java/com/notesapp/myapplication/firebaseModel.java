package com.notesapp.myapplication;

public class firebaseModel {
    private String title;
    private String content;

    public firebaseModel() {
        // Needed for Firebase deserialization
    }

    public firebaseModel(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() {

        return title;
    }

    public String getContent() {

        return content;
    }
}
