package com.ejemplo.pryecto_final.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ejemplo.pryecto_final.adapter.UserAdapter;
import com.ejemplo.pryecto_final.databinding.DialogAdminUsersBinding;
import com.ejemplo.pryecto_final.databinding.DialogChangePasswordBinding;
import com.ejemplo.pryecto_final.databinding.DialogCreateUserBinding;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

/**
 * Diálogo de Gestión de Usuarios y Control de Administrador
 */
public class AdminUserManagementDialog extends BottomSheetDialogFragment {

    private DialogAdminUsersBinding binding;
    private UserAdapter userAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAdminUsersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadUsers();

        binding.btnCrearNuevoUsuario.setOnClickListener(v -> showCreateUserDialog());
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(requireContext(), new UserAdapter.OnUserActionListener() {
            @Override
            public void onChangePassword(User user) {
                showChangePasswordDialog(user);
            }

            @Override
            public void onDeleteUser(User user) {
                AuthManager.deleteUser(user.getUsername(), new AuthManager.OnAuthListener() {
                    @Override
                    public void onSuccess(User u) {
                        Toast.makeText(requireContext(), "Usuario eliminado.", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        binding.rvUserList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvUserList.setAdapter(userAdapter);
    }

    private void loadUsers() {
        AuthManager.fetchRegisteredUsers(users -> {
            if (binding != null) {
                userAdapter.setUsers(users);
            }
        });
    }

    private void showCreateUserDialog() {
        BottomSheetDialogFragment dialog = new BottomSheetDialogFragment() {
            private DialogCreateUserBinding createBinding;

            @Nullable
            @Override
            public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
                createBinding = DialogCreateUserBinding.inflate(inflater, container, false);
                return createBinding.getRoot();
            }

            @Override
            public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
                super.onViewCreated(view, savedInstanceState);
                String[] roles = new String[]{"Estudiante", "Personal Cafetería", "Administrador"};
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, roles);
                createBinding.spNewRole.setAdapter(adapter);

                createBinding.btnConfirmarCrearUsuario.setOnClickListener(v -> {
                    String nombre = createBinding.etNewNombre.getText() != null ? createBinding.etNewNombre.getText().toString().trim() : "";
                    String user = createBinding.etNewUsername.getText() != null ? createBinding.etNewUsername.getText().toString().trim() : "";
                    String pass = createBinding.etNewPassword.getText() != null ? createBinding.etNewPassword.getText().toString().trim() : "";
                    int selectedRoleIdx = createBinding.spNewRole.getSelectedItemPosition();

                    String roleStr = User.ROLE_ESTUDIANTE;
                    if (selectedRoleIdx == 1) roleStr = User.ROLE_PERSONAL;
                    if (selectedRoleIdx == 2) roleStr = User.ROLE_ADMIN;

                    AuthManager.createUser(requireContext(), user, pass, nombre, roleStr, new AuthManager.OnAuthListener() {
                        @Override
                        public void onSuccess(User newUser) {
                            Toast.makeText(requireContext(), "¡Usuario " + newUser.getUsername() + " creado!", Toast.LENGTH_SHORT).show();
                            loadUsers();
                            dismiss();
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            }
        };
        dialog.show(getParentFragmentManager(), "CreateUserDialog");
    }

    private void showChangePasswordDialog(User user) {
        BottomSheetDialogFragment dialog = new BottomSheetDialogFragment() {
            private DialogChangePasswordBinding passBinding;

            @Nullable
            @Override
            public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
                passBinding = DialogChangePasswordBinding.inflate(inflater, container, false);
                return passBinding.getRoot();
            }

            @Override
            public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
                super.onViewCreated(view, savedInstanceState);
                passBinding.tvChangePassTitle.setText("Cambiar Clave de " + user.getUsername());

                passBinding.btnConfirmarCambioClave.setOnClickListener(v -> {
                    String newPass = passBinding.etNewPasswordChange.getText() != null ? passBinding.etNewPasswordChange.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(newPass)) {
                        Toast.makeText(requireContext(), "Ingresa una nueva contraseña.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AuthManager.changePassword(user.getUsername(), newPass, new AuthManager.OnAuthListener() {
                        @Override
                        public void onSuccess(User updatedUser) {
                            Toast.makeText(requireContext(), "Contraseña de " + updatedUser.getUsername() + " actualizada.", Toast.LENGTH_SHORT).show();
                            loadUsers();
                            dismiss();
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            }
        };
        dialog.show(getParentFragmentManager(), "ChangePasswordDialog");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
