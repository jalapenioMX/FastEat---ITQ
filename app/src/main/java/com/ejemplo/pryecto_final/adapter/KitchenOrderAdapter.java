package com.ejemplo.pryecto_final.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ejemplo.pryecto_final.R;
import com.ejemplo.pryecto_final.databinding.ItemKitchenOrderBinding;
import com.ejemplo.pryecto_final.model.Order;
import com.ejemplo.pryecto_final.model.OrderItem;
import com.ejemplo.pryecto_final.util.GeofenceHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para el Panel de Comandas del Personal de Cafetería
 */
public class KitchenOrderAdapter extends RecyclerView.Adapter<KitchenOrderAdapter.KitchenViewHolder> {

    private final Context context;
    private final List<Order> orders = new ArrayList<>();
    private final OnOrderStatusUpdateListener statusUpdateListener;

    public interface OnOrderStatusUpdateListener {
        void onUpdateStatus(Order order, String newStatus);
    }

    public KitchenOrderAdapter(Context context, OnOrderStatusUpdateListener statusUpdateListener) {
        this.context = context;
        this.statusUpdateListener = statusUpdateListener;
    }

    public void setOrders(List<Order> newOrders) {
        this.orders.clear();
        if (newOrders != null) {
            this.orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KitchenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemKitchenOrderBinding binding = ItemKitchenOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new KitchenViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull KitchenViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class KitchenViewHolder extends RecyclerView.ViewHolder {
        private final ItemKitchenOrderBinding binding;

        public KitchenViewHolder(@NonNull ItemKitchenOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Order order) {
            binding.tvKitchenOrderId.setText("Orden #" + order.getId());

            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String timeStr = order.getTimestamp() > 0 ? sdf.format(new Date(order.getTimestamp())) : "Reciente";
            binding.tvKitchenDetallesEnvio.setText("Usuario: " + order.getUsuarioId() + " • " + timeStr + " • Proximidad: " + GeofenceHelper.formatDistance(order.getDistanciaKm()));

            // Construir resumen de ítems
            StringBuilder summaryBuilder = new StringBuilder();
            for (OrderItem item : order.getItems()) {
                summaryBuilder.append("• ")
                        .append(item.getCantidad())
                        .append("x ")
                        .append(item.getNombre())
                        .append(" ($")
                        .append(String.format(Locale.getDefault(), "%.2f", item.getSubtotal()))
                        .append(")\n");
            }
            binding.tvKitchenItemsSummary.setText(summaryBuilder.toString().trim());
            binding.tvKitchenTotal.setText(String.format(Locale.getDefault(), "$%.2f", order.getTotal()));

            // Notas del Alumno
            if (order.getNotas() != null && !order.getNotas().trim().isEmpty()) {
                binding.tvKitchenNotas.setVisibility(android.view.View.VISIBLE);
                binding.tvKitchenNotas.setText("📝 Nota del alumno: " + order.getNotas());
            } else {
                binding.tvKitchenNotas.setVisibility(android.view.View.GONE);
            }

            // Estatus & Colores
            String estatus = order.getEstatus() != null ? order.getEstatus() : Order.STATUS_RECIBIDO;
            switch (estatus) {
                case Order.STATUS_PREPARANDO:
                    binding.tvKitchenStatusBadge.setText("EN PREPARACIÓN");
                    binding.tvKitchenStatusBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_preparando_bg));
                    binding.tvKitchenStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_preparando_text));
                    binding.btnAccionPreparar.setEnabled(false);
                    binding.btnAccionListo.setEnabled(true);
                    binding.btnKitchenCancelar.setEnabled(true);
                    break;

                case Order.STATUS_LISTO:
                    binding.tvKitchenStatusBadge.setText("LISTO PARA RETIRAR");
                    binding.tvKitchenStatusBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_listo_bg));
                    binding.tvKitchenStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_listo_text));
                    binding.btnAccionPreparar.setEnabled(false);
                    binding.btnAccionListo.setText("Marcar Entregado");
                    binding.btnAccionListo.setEnabled(true);
                    binding.btnKitchenCancelar.setEnabled(false);
                    break;

                case Order.STATUS_CANCELADO:
                    binding.tvKitchenStatusBadge.setText("CANCELADO");
                    binding.tvKitchenStatusBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_entregado_bg));
                    binding.tvKitchenStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_entregado_text));
                    binding.btnAccionPreparar.setEnabled(false);
                    binding.btnAccionListo.setEnabled(false);
                    binding.btnAccionListo.setText("Pedido Cancelado");
                    binding.btnKitchenCancelar.setEnabled(false);
                    break;

                case Order.STATUS_ENTREGADO:
                    binding.tvKitchenStatusBadge.setText("ENTREGADO");
                    binding.tvKitchenStatusBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_entregado_bg));
                    binding.tvKitchenStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_entregado_text));
                    binding.btnAccionPreparar.setEnabled(false);
                    binding.btnAccionListo.setEnabled(false);
                    binding.btnAccionListo.setText("Entregado en Caja");
                    binding.btnKitchenCancelar.setEnabled(false);
                    break;

                case Order.STATUS_RECIBIDO:
                default:
                    binding.tvKitchenStatusBadge.setText("RECIBIDO");
                    binding.tvKitchenStatusBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_recibido_bg));
                    binding.tvKitchenStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_recibido_text));
                    binding.btnAccionPreparar.setEnabled(true);
                    binding.btnAccionListo.setEnabled(true);
                    binding.btnAccionListo.setText("¡Listo para Retirar!");
                    binding.btnKitchenCancelar.setEnabled(true);
                    break;
            }

            binding.btnAccionPreparar.setOnClickListener(v -> {
                if (statusUpdateListener != null) {
                    statusUpdateListener.onUpdateStatus(order, Order.STATUS_PREPARANDO);
                }
            });

            binding.btnAccionListo.setOnClickListener(v -> {
                if (statusUpdateListener != null) {
                    if (Order.STATUS_LISTO.equals(order.getEstatus())) {
                        statusUpdateListener.onUpdateStatus(order, Order.STATUS_ENTREGADO);
                    } else {
                        statusUpdateListener.onUpdateStatus(order, Order.STATUS_LISTO);
                    }
                }
            });

            binding.btnKitchenCancelar.setOnClickListener(v -> {
                if (statusUpdateListener != null) {
                    statusUpdateListener.onUpdateStatus(order, Order.STATUS_CANCELADO);
                }
            });

            binding.btnKitchenChat.setOnClickListener(v -> {
                if (context instanceof androidx.fragment.app.FragmentActivity) {
                    com.ejemplo.pryecto_final.ui.ChatBottomSheetDialog chatDialog = new com.ejemplo.pryecto_final.ui.ChatBottomSheetDialog(order.getId());
                    chatDialog.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(), "ChatBottomSheetDialog");
                }
            });
        }
    }
}
