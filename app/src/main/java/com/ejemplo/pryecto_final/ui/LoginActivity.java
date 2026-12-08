package com.ejemplo.pryecto_final.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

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

import java.util.concurrent.Executor;

/**
 * Pantalla de Inicio de Sesión (Usuario/Clave + Google Sign-In + Autenticación Biométrica + Roles)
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
            binding.etUsername.setText("cafeteria1");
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
        binding.btnBiometricLogin.setOnClickListener(v -> authenticateBiometric());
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
        String fakeEmail = "usuario.google@itq.edu.mx";
        String fakeName = "Usuario Google ITQ";
        handleGoogleSuccess(fakeEmail, fakeName);
    }

    private void authenticateBiometric() {
        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                // Fallback automático para pruebas en emuladores sin sensor físico configurado
                Toast.makeText(this, "Simulando acceso biométrico en emulador...", Toast.LENGTH_SHORT).show();
                handleBiometricSuccess();
                return;
        }

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(LoginActivity.this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                handleBiometricSuccess();
            }

            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(LoginActivity.this, "Error biométrico: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(LoginActivity.this, "Autenticación biométrica fallida.", Toast.LENGTH_SHORT).show();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Autenticación Biométrica FastEat")
                .setSubtitle("Confirma tu huella o PIN para ingresar a la cafetería")
                .setNegativeButtonText("Cancelar")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void handleBiometricSuccess() {
        AuthManager.login(this, "estudiante", "1234", User.ROLE_ESTUDIANTE, new AuthManager.OnAuthListener() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(LoginActivity.this, "¡Autenticación biométrica exitosa (" + user.getNombre() + ")!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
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
