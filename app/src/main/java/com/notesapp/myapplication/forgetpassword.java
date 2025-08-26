package com.notesapp.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class forgetpassword extends AppCompatActivity {

    private TextView nbtnSentEmail, nsignEpNav;
    private EditText nfinputEmail;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgetpassword);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        firebaseAuth = FirebaseAuth.getInstance();
        initiliazeFields();
        handleClicks();
    }

    private void initiliazeFields(){
        nfinputEmail = findViewById(R.id.finputEmail);
        nsignEpNav = findViewById(R.id.signUpNav);
        nbtnSentEmail = findViewById(R.id.btnSentEmail);
    };

    private void handleClicks(){

//        navigate to forget password page
        nsignEpNav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(forgetpassword.this,signup.class));
            }
        });


        //        Login in user
        nbtnSentEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = nfinputEmail.getText().toString().trim();
//                chect for empty validation
               if(email.isEmpty()){
                   Toast.makeText(forgetpassword.this, "Enter valid email", Toast.LENGTH_SHORT).show();
               }
                else{
//                    fireBAse code
                   firebaseAuth.sendPasswordResetEmail(email).addOnCompleteListener(new OnCompleteListener<Void>() {
                       @Override
                       public void onComplete(@NonNull Task<Void> task) {
                           if (task.isSuccessful()){
                               Toast.makeText(forgetpassword.this, "Pssword recouvery email sent to your Email", Toast.LENGTH_SHORT).show();
                                finish();
                                startActivity(new Intent(forgetpassword.this, MainActivity.class));
                           }
                           else {
                               Exception exception = task.getException();
                               String errorMsg = "Account doesn't exixt on this email";
                               if (exception != null){
                                   errorMsg = exception.getMessage();
                               }

                               Toast.makeText(forgetpassword.this, errorMsg, Toast.LENGTH_LONG   ).show();
                           }
                       }
                   });

               }
            }
        });
    }

}