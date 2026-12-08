package com.ejemplo.pryecto_final.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ejemplo.pryecto_final.R;
import com.ejemplo.pryecto_final.databinding.ItemUserCardBinding;
import com.ejemplo.pryecto_final.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para la lista de usuarios en el Panel de Administrador
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private final Context context;
    private final List<User> userList = new ArrayList<>();
    private final OnUserActionListener listener;

    public interface OnUserActionListener {
        void onChangePassword(User user);
        void onDeleteUser(User user);
    }

    public UserAdapter(Context context, OnUserActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setUsers(List<User> newUsers) {
        this.userList.clear();
        if (newUsers != null) {
            this.userList.addAll(newUsers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserCardBinding binding = ItemUserCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new UserViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        private final ItemUserCardBinding binding;

        public UserViewHolder(@NonNull ItemUserCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user) {
            binding.tvUserNombre.setText(user.getNombre());
            binding.tvUserUsername.setText("Usuario: " + user.getUsername());

            String role = user.getRole() != null ? user.getRole().toUpperCase() : "ESTUDIANTE";
            binding.tvUserRoleBadge.setText(role);

            if (User.ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
                binding.tvUserRoleBadge.setBackgroundColor(Color.parseColor("#7B1FA2")); // Morado Admin
                binding.tvUserRoleBadge.setTextColor(Color.WHITE);
                binding.btnEliminarUsuario.setEnabled(false); // No eliminar admin principal
            } else if (User.ROLE_PERSONAL.equalsIgnoreCase(user.getRole())) {
                binding.tvUserRoleBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.primary_brand));
                binding.tvUserRoleBadge.setTextColor(Color.WHITE);
                binding.btnEliminarUsuario.setEnabled(true);
            } else {
                binding.tvUserRoleBadge.setBackgroundColor(Color.parseColor("#0288D1")); // Azul Estudiante
                binding.tvUserRoleBadge.setTextColor(Color.WHITE);
                binding.btnEliminarUsuario.setEnabled(true);
            }

            binding.btnCambiarPassword.setOnClickListener(v -> {
                if (listener != null) listener.onChangePassword(user);
            });

            binding.btnEliminarUsuario.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteUser(user);
            });
        }
    }
}
