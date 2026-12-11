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

import com.ejemplo.pryecto_final.R;
import com.ejemplo.pryecto_final.adapter.MenuAdapter;
import com.ejemplo.pryecto_final.databinding.FragmentStudentMenuBinding;
import com.ejemplo.pryecto_final.model.MenuItem;
import com.ejemplo.pryecto_final.model.OrderItem;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.repository.FastEatRepository;
import com.ejemplo.pryecto_final.util.AuthManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Vista de Menú Dinámico con doble validación estricta de roles
 */
public class StudentMenuFragment extends Fragment {

    private FragmentStudentMenuBinding binding;
    private MenuAdapter menuAdapter;
    private User currentUser;
    private final List<MenuItem> fullMenuList = new ArrayList<>();
    private final List<OrderItem> currentCart = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUser = AuthManager.getCurrentUser(requireContext());

        setupRolePermissions();
        setupRecyclerView();
        setupCategoryFilters();
        loadMenuData();

        // Botón exclusivo para Personal/Admin: Agregar Platillo (Con doble validación de seguridad)
        binding.chipAddPlatillo.setOnClickListener(v -> {
            User activeUser = AuthManager.getCurrentUser(requireContext());
            if (activeUser == null || !activeUser.isPersonal()) {
                Toast.makeText(requireContext(), "Acceso denegado: Los alumnos no pueden agregar platillos.", Toast.LENGTH_LONG).show();
                binding.chipAddPlatillo.setVisibility(View.GONE);
                return;
            }

            AddEditMenuItemDialog dialog = new AddEditMenuItemDialog(this::loadMenuData);
            dialog.show(getParentFragmentManager(), "AddEditMenuItemDialog");
        });

        // Botón Chat Directo con Cafetería
        binding.chipChatCafeteria.setOnClickListener(v -> {
            ChatBottomSheetDialog chatDialog = new ChatBottomSheetDialog("");
            chatDialog.show(getParentFragmentManager(), "ChatBottomSheetDialog");
        });

        // Clic en Barra de Carrito para abrir checkout dialog
        binding.btnVerCarrito.setOnClickListener(v -> openCartCheckoutDialog());
    }

    private void setupRolePermissions() {
        boolean isStaffOrAdmin = currentUser != null && currentUser.isPersonal();
        if (isStaffOrAdmin) {
            binding.chipAddPlatillo.setVisibility(View.VISIBLE);
            binding.cardBarraCarrito.setVisibility(View.GONE);
        } else {
            // Estricto: El alumno NUNCA ve el botón de agregar platillos
            binding.chipAddPlatillo.setVisibility(View.GONE);
            binding.cardBarraCarrito.setVisibility(View.VISIBLE);
        }
    }

    private void setupRecyclerView() {
        menuAdapter = new MenuAdapter(
                requireContext(),
                item -> {
                    // Doble validación: Estudiante SÍ ordena, Personal NO
                    User activeUser = AuthManager.getCurrentUser(requireContext());
                    if (activeUser != null && activeUser.isPersonal()) {
                        Toast.makeText(requireContext(), "El personal de cafetería no realiza pedidos.", Toast.LENGTH_SHORT).show();
                    } else {
                        addItemToCart(item);
                        Toast.makeText(requireContext(), item.getNombre() + " agregado al carrito", Toast.LENGTH_SHORT).show();
                    }
                },
                new MenuAdapter.OnMenuAdminActionListener() {
                    @Override
                    public void onToggleAvailability(MenuItem item) {
                        User activeUser = AuthManager.getCurrentUser(requireContext());
                        if (activeUser == null || !activeUser.isPersonal()) {
                            Toast.makeText(requireContext(), "Acceso denegado.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        FastEatRepository.getInstance().toggleMenuItemAvailability(item.getId(), !item.isDisponible(), new FastEatRepository.OnActionResultListener() {
                            @Override
                            public void onSuccess(String message) {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                                loadMenuData();
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onDeleteItem(MenuItem item) {
                        User activeUser = AuthManager.getCurrentUser(requireContext());
                        if (activeUser == null || !activeUser.isPersonal()) {
                            Toast.makeText(requireContext(), "Acceso denegado.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        FastEatRepository.getInstance().deleteMenuItem(item.getId(), new FastEatRepository.OnActionResultListener() {
                            @Override
                            public void onSuccess(String message) {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                                loadMenuData();
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
        );

        binding.rvStudentMenu.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStudentMenu.setAdapter(menuAdapter);
    }

    private void setupCategoryFilters() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int selectedId = checkedIds.get(0);

            if (selectedId == R.id.chipTodos) {
                filterMenuByCategory("Todos");
            } else if (selectedId == R.id.chipPlatillos) {
                filterMenuByCategory("Platillos");
            } else if (selectedId == R.id.chipBebidas) {
                filterMenuByCategory("Bebidas");
            } else if (selectedId == R.id.chipSnacks) {
                filterMenuByCategory("Snacks");
            }
        });
    }

    private void loadMenuData() {
        String tiendaId = "tienda_1";
        if (currentUser != null && currentUser.isPersonal() && !currentUser.isAdmin()) {
            tiendaId = currentUser.getTiendaId();
        } else {
            tiendaId = com.ejemplo.pryecto_final.util.GeofenceHelper.getSelectedCafeteria().getId();
        }

        FastEatRepository.getInstance().fetchMenuItems(tiendaId, items -> {
            fullMenuList.clear();
            if (items != null) {
                fullMenuList.addAll(items);
            }
            filterMenuByCategory("Todos");
        });
    }

    private void filterMenuByCategory(String category) {
        if ("Todos".equalsIgnoreCase(category)) {
            menuAdapter.setItems(fullMenuList);
        } else {
            List<MenuItem> filtered = new ArrayList<>();
            for (MenuItem item : fullMenuList) {
                if (category.equalsIgnoreCase(item.getCategoria())) {
                    filtered.add(item);
                }
            }
            menuAdapter.setItems(filtered);
        }
    }

    private void addItemToCart(MenuItem menuItem) {
        boolean exists = false;
        for (OrderItem orderItem : currentCart) {
            if (orderItem.getMenuItemId().equals(menuItem.getId())) {
                orderItem.setCantidad(orderItem.getCantidad() + 1);
                exists = true;
                break;
            }
        }
        if (!exists) {
            currentCart.add(new OrderItem(
                    menuItem.getId(),
                    menuItem.getNombre(),
                    menuItem.getPrecio(),
                    1
            ));
        }
        updateCartFloatingBar();
    }

    private void updateCartFloatingBar() {
        if (currentUser != null && currentUser.isPersonal()) {
            binding.cardBarraCarrito.setVisibility(View.GONE);
            return;
        }

        if (currentCart.isEmpty()) {
            binding.cardBarraCarrito.setVisibility(View.GONE);
            return;
        }

        binding.cardBarraCarrito.setVisibility(View.VISIBLE);

        int totalCount = 0;
        double totalAmount = 0.0;
        for (OrderItem item : currentCart) {
            totalCount += item.getCantidad();
            totalAmount += item.getSubtotal();
        }

        binding.tvCantidadItemsCarrito.setText(String.valueOf(totalCount));
        binding.tvMontoTotalBarra.setText(String.format(Locale.getDefault(), "$%.2f", totalAmount));
    }

    private void openCartCheckoutDialog() {
        if (currentCart.isEmpty()) return;

        CartBottomSheetDialog dialog = new CartBottomSheetDialog(currentCart, () -> {
            currentCart.clear();
            updateCartFloatingBar();
        });
        dialog.show(getParentFragmentManager(), "CartBottomSheetDialog");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
