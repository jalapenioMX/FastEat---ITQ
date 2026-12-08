package com.ejemplo.pryecto_final.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ejemplo.pryecto_final.databinding.ItemCartProductBinding;
import com.ejemplo.pryecto_final.model.OrderItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para los Productos dentro del Carrito de Compras
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<OrderItem> items = new ArrayList<>();
    private final OnCartQuantityChangeListener listener;

    public interface OnCartQuantityChangeListener {
        void onQuantityChanged(OrderItem item, int newQuantity);
    }

    public CartAdapter(OnCartQuantityChangeListener listener) {
        this.listener = listener;
    }

    public void setItems(List<OrderItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartProductBinding binding = ItemCartProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        OrderItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartProductBinding binding;

        public CartViewHolder(@NonNull ItemCartProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(OrderItem item) {
            binding.tvCartNombre.setText(item.getNombre());
            binding.tvCartPrecioUnitario.setText(String.format(Locale.getDefault(), "$%.2f c/u", item.getPrecioUnitario()));
            binding.tvCartCantidad.setText(String.valueOf(item.getCantidad()));
            binding.tvCartSubtotal.setText(String.format(Locale.getDefault(), "$%.2f", item.getSubtotal()));

            binding.btnSumar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChanged(item, item.getCantidad() + 1);
                }
            });

            binding.btnRestar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChanged(item, item.getCantidad() - 1);
                }
            });
        }
    }
}
