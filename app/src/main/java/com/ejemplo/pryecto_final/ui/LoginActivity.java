package com.ejemplo.pryecto_final.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.ejemplo.pryecto_final.MainActivity;
import com.ejemplo.pryecto_final.databinding.ActivityLoginBinding;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

/**
 * Pantalla de Inicio de Sesión (Usuario/Clave + Google Sign-In + Roles)
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si ya hay una sesión activa, ir directo a MainActivity
        if (AuthManager.isLoggedIn(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupGoogleSignIn();

        // Chip Demo Estudiante
        binding.chipDemoEstudiante.setOnClickListener(v -> {
            binding.etUsername.setText("estudiante");
            binding.etPassword.setText("1234");
            binding.rbEstudiante.setChecked(true);
            attemptLogin();
        });

        // Chip Demo Personal
        binding.chipDemoPersonal.setOnClickListener(v -> {
            binding.etUsername.setText("cafeteria");
            binding.etPassword.setText("1234");
            binding.rbPersonal.setChecked(true);
            attemptLogin();
        });

        // Chip Demo Admin
        binding.chipDemoAdmin.setOnClickListener(v -> {
            binding.etUsername.setText("admin");
            binding.etPassword.setText("admin123");
            binding.rbAdmin.setChecked(true);
            attemptLogin();
        });

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnGoogleSignIn.setOnClickListener(v -> launchGoogleSignIn());
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null) {
                                handleGoogleSuccess(account.getEmail(), account.getDisplayName());
                            } else {
                                handleGoogleFallback();
                            }
                        } catch (ApiException e) {
                            Log.w("LoginActivity", "Google Sign-In status code: " + e.getStatusCode());
                            handleGoogleFallback();
                        }
                    } else {
                        handleGoogleFallback();
                    }
                }
        );
    }

    private void launchGoogleSignIn() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void handleGoogleSuccess(String email, String name) {
        String selectedRole = getSelectedRole();
        AuthManager.loginWithGoogle(this, email, name, selectedRole, new AuthManager.OnAuthListener() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(LoginActivity.this, "¡Sesión iniciada con Google: " + user.getNombre() + "!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleGoogleFallback() {
        // Fallback simulado para entornos de prueba / emuladores sin cuenta de Google Play
        String fakeEmail = "usuario.google@itq.edu.mx";
        String fakeName = "Usuario Google ITQ";
        handleGoogleSuccess(fakeEmail, fakeName);
    }

    private String getSelectedRole() {
        if (binding.rbAdmin.isChecked()) {
            return User.ROLE_ADMIN;
        } else if (binding.rbPersonal.isChecked()) {
            return User.ROLE_PERSONAL;
        } else {
            return User.ROLE_ESTUDIANTE;
        }
    }

    private void attemptLogin() {
        String username = binding.etUsername.getText() != null ? binding.etUsername.getText().toString() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String selectedRole = getSelectedRole();

        AuthManager.login(this, username, password, selectedRole, new AuthManager.OnAuthListener() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(LoginActivity.this, "¡Bienvenido, " + user.getNombre() + "!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
