package com.ejemplo.pryecto_final.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ejemplo.pryecto_final.adapter.KitchenOrderAdapter;
import com.ejemplo.pryecto_final.databinding.FragmentKitchenPanelBinding;
import com.ejemplo.pryecto_final.model.Order;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.repository.FastEatRepository;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.ejemplo.pryecto_final.util.NotificationHelper;

/**
 * Vista de Personal de Cafetería: Panel de Comandas por Tienda (Tienda 1 o Tienda 2)
 */
public class KitchenPanelFragment extends Fragment {

    private FragmentKitchenPanelBinding binding;
    private KitchenOrderAdapter kitchenAdapter;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentKitchenPanelBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUser = AuthManager.getCurrentUser(requireContext());

        setupRecyclerView();
        observeOrders();

        // Botón para Agregar Platillo con Foto y Precio
        binding.btnAddPlatillo.setOnClickListener(v -> {
            AddEditMenuItemDialog dialog = new AddEditMenuItemDialog(() -> {
                Toast.makeText(requireContext(), "Menú actualizado para tu tienda.", Toast.LENGTH_SHORT).show();
            });
            dialog.show(getParentFragmentManager(), "AddEditMenuItemDialog");
        });

        binding.btnRefreshKitchen.setOnClickListener(v -> observeOrders());
    }

    private void setupRecyclerView() {
        kitchenAdapter = new KitchenOrderAdapter(requireContext(), (order, newStatus) -> {
            FastEatRepository.getInstance().updateOrderStatus(order.getId(), newStatus, new FastEatRepository.OnActionResultListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();

                    if (Order.STATUS_LISTO.equals(newStatus)) {
                        NotificationHelper.showOrderReadyNotification(requireContext(), order.getId());
                    }

                    observeOrders();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.rvKitchenOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvKitchenOrders.setAdapter(kitchenAdapter);
    }

    private void observeOrders() {
        String tiendaId = (currentUser != null && currentUser.isAdmin()) ? "todas" : (currentUser != null ? currentUser.getTiendaId() : "tienda_1");

        FastEatRepository.getInstance().observeOrders(tiendaId, orders -> {
            if (binding != null) {
                kitchenAdapter.setOrders(orders);
                if (orders != null) {
                    String tiendaNombre = "tienda_2".equals(tiendaId) ? "Tienda 2 (Norte)" : ("tienda_1".equals(tiendaId) ? "Tienda 1 (Centro)" : "Todas las Tiendas");
                    binding.tvKitchenSubtitle.setText("Comandas activas: " + orders.size() + " • " + tiendaNombre);
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
