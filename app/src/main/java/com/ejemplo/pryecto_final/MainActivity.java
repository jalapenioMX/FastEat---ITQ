package com.ejemplo.pryecto_final;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.ejemplo.pryecto_final.databinding.ActivityMainBinding;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.ui.AdminUserManagementDialog;
import com.ejemplo.pryecto_final.ui.CafeteriaMapDialog;
import com.ejemplo.pryecto_final.ui.KitchenPanelFragment;
import com.ejemplo.pryecto_final.ui.LoginActivity;
import com.ejemplo.pryecto_final.ui.StudentMenuFragment;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.google.android.material.tabs.TabLayout;

/**
 * Actividad Principal Cafetería ITQ - Control Estricto de Roles y Funcionalidades
 */

public class MainActivity extends
        AppCompatActivity {

    private ActivityMainBinding binding;
    private User currentUser;
    private static final int PERMISSION_REQUEST_CODE = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Verificar sesión activa
        if (!AuthManager.isLoggedIn(this)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        currentUser = AuthManager.getCurrentUser(this);

        WindowCompat.enableEdgeToEdge(getWindow());

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupUserProfileHeader();
        requestAppPermissions();
        setupTabLayout();

        // Botón de Mapa y Selección de Cafetería ITQ
        binding.btnHeaderUbicacionMapa.setOnClickListener(v -> {
            CafeteriaMapDialog mapDialog = new CafeteriaMapDialog((cafeteria, distanceKm) -> {});
            mapDialog.show(getSupportFragmentManager(), "CafeteriaMapDialog");
        });

        // Botón Admin Usuarios (Solo visible para Administrador)
        binding.btnAdminUsersHeader.setOnClickListener(v -> {
            AdminUserManagementDialog adminDialog = new AdminUserManagementDialog();
            adminDialog.show(getSupportFragmentManager(), "AdminUserManagementDialog");
        });

        // Botón Cerrar Sesión
        binding.btnLogoutHeader.setOnClickListener(v -> {
            AuthManager.logout(MainActivity.this);
            Toast.makeText(MainActivity.this, "Sesión cerrada.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        // Cargar vista inicial según rol
        if (savedInstanceState == null) {
            if (currentUser != null && currentUser.isPersonal()) {
                loadFragment(new KitchenPanelFragment());
            } else {
                loadFragment(new StudentMenuFragment());
            }
        }
    }

    private void setupUserProfileHeader() {
        if (currentUser != null) {
            String roleStr = currentUser.isAdmin() ? "ADMIN" : (currentUser.isPersonal() ? "PERSONAL" : "ESTUDIANTE");
            binding.tvUserProfileHeader.setText(currentUser.getNombre() + " (" + roleStr + ")");

            if (currentUser.isAdmin()) {
                binding.btnAdminUsersHeader.setVisibility(View.VISIBLE);
            } else {
                binding.btnAdminUsersHeader.setVisibility(View.GONE);
            }
        }
    }

    private void setupTabLayout() {
        binding.tabLayoutRoles.removeAllTabs();

        if (currentUser != null && currentUser.isPersonal()) {
            // Personal de Cafetería / Admin
            binding.tabLayoutRoles.addTab(binding.tabLayoutRoles.newTab().setText("🍳 Comandas de Cocina"));
            binding.tabLayoutRoles.addTab(binding.tabLayoutRoles.newTab().setText("📖 Gestión de Menú"));

            binding.tabLayoutRoles.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getPosition() == 0) {
                        loadFragment(new KitchenPanelFragment());
                    } else if (tab.getPosition() == 1) {
                        loadFragment(new StudentMenuFragment());
                    }
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });
        } else {
            // Estudiante / Cliente
            binding.tabLayoutRoles.addTab(binding.tabLayoutRoles.newTab().setText("🍔 Menú de Cafetería"));
            binding.tabLayoutRoles.addTab(binding.tabLayoutRoles.newTab().setText("📋 Historial & Pedidos"));

            binding.tabLayoutRoles.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getPosition() == 0) {
                        loadFragment(new StudentMenuFragment());
                    } else if (tab.getPosition() == 1) {
                        loadFragment(new KitchenPanelFragment());
                    }
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.containerMain, fragment)
                .commit();
    }

    private void requestAppPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS,
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        PERMISSION_REQUEST_CODE
                );
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        PERMISSION_REQUEST_CODE
                );
            }
        }
    }
}
