package com.notesapp.myapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;

public class Notes_Activity extends AppCompatActivity {

    private FloatingActionButton addNewNote;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser firebaseUser;

    RecyclerView nrecyclerView;
    FirebaseFirestore firebaseFirestore;
    FirestoreRecyclerAdapter<firebaseModel, noteViewHolder> noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseUser = firebaseAuth.getCurrentUser();
        firebaseFirestore = FirebaseFirestore.getInstance();

        initiliazeFields();
        handleClicks();

        Query query = firebaseFirestore
                .collection("notes")
                .document(firebaseUser.getUid())
                .collection("MyNotes")
                .orderBy("title", Query.Direction.ASCENDING);

        FirestoreRecyclerOptions<firebaseModel> allUserNotes = new FirestoreRecyclerOptions.Builder<firebaseModel>()
                .setQuery(query, firebaseModel.class)
                .build();

        noteAdapter = new FirestoreRecyclerAdapter<firebaseModel, noteViewHolder>(allUserNotes) {
            @Override
            protected void onBindViewHolder(@NonNull noteViewHolder holder, int position, @NonNull firebaseModel model) {
                holder.noteTitle.setText(model.getTitle());
                holder.noteContent.setText(model.getContent());

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(v.getContext(), createNote.class);
                        intent.putExtra("title", model.getTitle());
                        intent.putExtra("content", model.getContent());
                        intent.putExtra("noteId", getSnapshots().getSnapshot(holder.getAdapterPosition()).getId());
                        v.getContext().startActivity(intent);
                    }
                });



                holder.note.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PopupMenu popupMenu = new PopupMenu(v.getContext(), holder.note);
                        popupMenu.getMenuInflater().inflate(R.menu.note_pop_menu, popupMenu.getMenu());

                        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                            @Override
                            public boolean onMenuItemClick(MenuItem item) {
                                int currentPosition = holder.getAbsoluteAdapterPosition();
                                if (currentPosition == RecyclerView.NO_POSITION) return false;
                                String noteId = getSnapshots().getSnapshot(currentPosition).getId();

                                if (item.getItemId() == R.id.popup_copy){
                                    ClipboardManager clipBoard = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                                    ClipData clip = ClipData.newPlainText("note", model.getTitle() +"\n"+model.getContent());
                                    clipBoard.setPrimaryClip(clip);
                                    Toast.makeText(v.getContext(), "copied", Toast.LENGTH_SHORT).show();
                                    return true;
                                }
                                else if (item.getItemId() == R.id.popup_delete) {
                                    firebaseFirestore.collection("notes").document(firebaseUser.getUid()).collection("MyNotes").document(noteId).delete()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(v.getContext(), "Note deleted", Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(v.getContext(), "Failed to delete", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                    return true;
                                }


                                return false;
                            }
                        });
                        popupMenu.show();
                    }
                });
            }

            @NonNull
            @Override
            public noteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.activity_note_item_layout, parent, false);
                return new noteViewHolder(view);
            }

            @Override
            public void onError(@NonNull FirebaseFirestoreException e) {
                super.onError(e);
                Log.e("FirestoreAdapter", "Error: " + e.getMessage());
            }
        };

        nrecyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        nrecyclerView.setAdapter(noteAdapter); // ❗ Important: set adapter
    }

    protected void onStart() {
        super.onStart();
        if (noteAdapter != null) {
            noteAdapter.startListening();
        }
    }

    protected void onStop() {
        super.onStop();
        if (noteAdapter != null) {
            noteAdapter.stopListening();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (noteAdapter != null) {
            noteAdapter.notifyDataSetChanged(); // Ensure the UI is refreshed
        }
    }

    public static class noteViewHolder extends RecyclerView.ViewHolder  {
        private TextView noteTitle, noteContent;
        private ImageView note;

        public noteViewHolder(@NonNull View itemView) {
            super(itemView);
            noteTitle = itemView.findViewById(R.id.viewnotetitle);
            noteContent = itemView.findViewById(R.id.viewnotecontent);
            note = itemView.findViewById(R.id.notemenu);
        }
    }

    private void initiliazeFields() {
        addNewNote = findViewById(R.id.addnewnote);
        nrecyclerView = findViewById(R.id.recyclerview);
    }

    private void handleClicks() {
        addNewNote.setOnClickListener(v -> {
            startActivity(new Intent(Notes_Activity.this, createNote.class));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu); // Make sure res/menu/menu.xml exists
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.logout) {
            firebaseAuth.signOut();
            startActivity(new Intent(Notes_Activity.this, MainActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
