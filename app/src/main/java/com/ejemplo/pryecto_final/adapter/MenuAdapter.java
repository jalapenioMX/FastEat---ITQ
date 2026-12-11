package com.ejemplo.pryecto_final.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ejemplo.pryecto_final.R;
import com.ejemplo.pryecto_final.databinding.ItemMenuCardBinding;
import com.ejemplo.pryecto_final.model.MenuItem;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.util.AuthManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para el Menú Dinámico con controles adaptativos dinámicos según Rol activo
 */
public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private final Context context;
    private final List<MenuItem> items = new ArrayList<>();
    private final OnItemAddToCartClickListener addToCartClickListener;
    private final OnMenuAdminActionListener adminActionListener;

    public interface OnItemAddToCartClickListener {
        void onAddToCart(MenuItem item);
    }

    public interface OnMenuAdminActionListener {
        void onToggleAvailability(MenuItem item);
        void onDeleteItem(MenuItem item);
    }

    public MenuAdapter(Context context, OnItemAddToCartClickListener addToCartClickListener) {
        this(context, addToCartClickListener, null);
    }

    public MenuAdapter(Context context, OnItemAddToCartClickListener addToCartClickListener, OnMenuAdminActionListener adminActionListener) {
        this.context = context;
        this.addToCartClickListener = addToCartClickListener;
        this.adminActionListener = adminActionListener;
    }

    public void setItems(List<MenuItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuCardBinding binding = ItemMenuCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new MenuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class MenuViewHolder extends RecyclerView.ViewHolder {
        private final ItemMenuCardBinding binding;

        public MenuViewHolder(@NonNull ItemMenuCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MenuItem item) {
            binding.tvNombrePlatillo.setText(item.getNombre());
            binding.tvDescripcionPlatillo.setText(item.getDescripcion());
            binding.tvPrecioPlatillo.setText(String.format(Locale.getDefault(), "$%.2f", item.getPrecio()));
            binding.tvCategoriaBadge.setText(item.getCategoria());

            if (item.getIngredientes() != null && !item.getIngredientes().isEmpty()) {
                binding.tvIngredientes.setVisibility(View.VISIBLE);
                binding.tvIngredientes.setText("Ingredientes: " + TextUtils.join(", ", item.getIngredientes()));
            } else {
                binding.tvIngredientes.setVisibility(View.GONE);
            }

            if (item.isDisponible()) {
                binding.tvDisponibleBadge.setText("Disponible");
                binding.tvDisponibleBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(context, R.color.status_listo_bg));
                binding.tvDisponibleBadge.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.status_listo_text));
                binding.btnAgregarCarrito.setEnabled(true);
            } else {
                binding.tvDisponibleBadge.setText("Agotado");
                binding.tvDisponibleBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(context, R.color.status_entregado_bg));
                binding.tvDisponibleBadge.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.status_entregado_text));
                binding.btnAgregarCarrito.setEnabled(false);
            }

            // Cargar imagen con Glide
            Glide.with(context)
                    .load(item.getFotoUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.imgPlatillo);

            binding.btnAgregarCarrito.setOnClickListener(v -> {
                if (addToCartClickListener != null) {
                    addToCartClickListener.onAddToCart(item);
                }
            });

            // Comprobación dinámica del rol activo en cada enlace de vista
            User currentUser = AuthManager.getCurrentUser(context);
            boolean isStaffOrAdmin = currentUser != null && currentUser.isPersonal();

            if (isStaffOrAdmin) {
                // Personal de Cafetería / Admin: NO ordena productos, SÍ administra el menú
                binding.btnAgregarCarrito.setVisibility(View.GONE);
                binding.llAdminActions.setVisibility(View.VISIBLE);

                binding.btnToggleDisponibilidad.setOnClickListener(v -> {
                    if (adminActionListener != null) {
                        adminActionListener.onToggleAvailability(item);
                    }
                });

                binding.btnEliminarAlimento.setOnClickListener(v -> {
                    if (adminActionListener != null) {
                        adminActionListener.onDeleteItem(item);
                    }
                });
            } else {
                // Estudiante / Alumno: SÍ ordena productos, NUNCA administra el menú
                binding.btnAgregarCarrito.setVisibility(View.VISIBLE);
                binding.llAdminActions.setVisibility(View.GONE);
            }
        }
    }
}
