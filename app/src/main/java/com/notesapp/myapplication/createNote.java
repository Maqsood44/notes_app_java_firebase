package com.notesapp.myapplication;

import android.content.Intent;
import android.os.Bundle;

import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class createNote extends AppCompatActivity {
    private EditText createTitle, writeNote;
    private FloatingActionButton saveNote;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser firebaseUser;
    private FirebaseFirestore firebaseFirestore;
    private boolean isEdit = true;
    private String noteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_note);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbarofcreatenote);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);




        FirebaseApp.initializeApp(this);
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        initializeFields();
        handleClick();

        Intent data = getIntent();
        if (data != null && data.hasExtra("title") && data.hasExtra("noteId")) {
            createTitle.setText(data.getStringExtra("title"));
            writeNote.setText(data.getStringExtra("content"));
            saveNote.setImageResource(R.drawable.save);

             noteId = data.getStringExtra("noteId");
        }
        else {
            isEdit = false;
        }


    }

    private void initializeFields() {
        createTitle = findViewById(R.id.createtitle);
        writeNote = findViewById(R.id.content);
        saveNote = findViewById(R.id.savenote);
    }

    private void handleClick(){
        saveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            if (isEdit) {
                DocumentReference docRef = firebaseFirestore.collection("notes")
                        .document(firebaseUser.getUid()).collection("MyNotes").document(noteId);
                Map<String, Object> note = new HashMap<>();
                note.put("title", createTitle.getText().toString());
                note.put("content", writeNote.getText().toString());
                docRef.set(note).addOnSuccessListener(task -> {
                    Toast.makeText(createNote.this, "Note Updated", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
            else {
                String title = createTitle.getText().toString().trim();
                String content = writeNote.getText().toString().trim();

                if (title.isEmpty() && content.isEmpty()){
                    Toast.makeText(createNote.this, "can't save empty note", Toast.LENGTH_SHORT).show();
                    return;
                }
                else {
                    Map<String, Object> note = new HashMap<>();
                    note.put("title", title);
                    note.put("content", content);

//            save under user specific path
                    DocumentReference documentReference = firebaseFirestore.collection("notes")
                            .document(firebaseUser.getUid()).collection("MyNotes").document();
                    documentReference.set(note).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(createNote.this, "saved", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(createNote.this, Notes_Activity.class));
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(createNote.this, "can't saved", Toast.LENGTH_SHORT).show();
                        }
                    });}
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


}