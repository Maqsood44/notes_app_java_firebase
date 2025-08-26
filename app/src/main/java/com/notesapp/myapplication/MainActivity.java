package com.notesapp.myapplication;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private TextView nforegePassNav, nbtnSignUp, nbtnLogin;
    private EditText nloginEmail, nloginPassword;
    private FirebaseAuth firebaseAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
//        user defiane functions
        intiliazeFields();
        handleClicks();

//        firebase access
        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();

        if (firebaseUser != null){
            finish();
            startActivity(new Intent(MainActivity.this, Notes_Activity.class));
        }
    }

//    fetch fields from frontend Design
    private void intiliazeFields(){
        nloginEmail = findViewById(R.id.loginEmail);
        nloginPassword = findViewById(R.id.loginPassword);
        nbtnLogin = findViewById(R.id.btnLogIn);
        nbtnSignUp = findViewById(R.id.btnSignUp);
        nforegePassNav = findViewById(R.id.foregePassNav);
    }

    private void handleClicks(){

//        navigate to forget password page
        nforegePassNav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this,forgetpassword.class));
            }
        });
//        Navigate to Signup Page
        nbtnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this,signup.class));
            }
        });
        //        Login in user
        nbtnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = nloginEmail.getText().toString().trim();
                String password = nloginPassword.getText().toString().trim();

//                chect for empty validation
                if (email.isEmpty() || password.isEmpty()){
                    Toast.makeText(MainActivity.this, "Fields are required", Toast.LENGTH_SHORT).show();
                }
                else {
//                    code to login user in firebase
                    firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()){
                                checkMailVerification();
                            }
                            else {
                                Toast.makeText(MainActivity.this, "Invalid credentioals", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                }
            }
        });
    }

    private void checkMailVerification() {
        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
        if (firebaseUser != null) {
            firebaseUser.reload().addOnCompleteListener(task -> {
                if (firebaseUser.isEmailVerified()) {
                    Toast.makeText(getApplicationContext(), "Logged In", Toast.LENGTH_SHORT).show();
                    finish();
                    startActivity(new Intent(MainActivity.this, Notes_Activity.class));
                } else {
                    Toast.makeText(getApplicationContext(), "Email is not verified", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

}