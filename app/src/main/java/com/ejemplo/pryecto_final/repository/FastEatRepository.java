package com.ejemplo.pryecto_final.repository;

import android.util.Log;

import com.ejemplo.pryecto_final.model.ChatMessage;
import com.ejemplo.pryecto_final.model.MenuItem;
import com.ejemplo.pryecto_final.model.Order;
import com.ejemplo.pryecto_final.model.OrderItem;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio de Datos FastEat con Aislamiento Estricto por Tienda (Tienda 1 y Tienda 2)
 */
public class FastEatRepository {

    private static final String TAG = "FastEatRepository";

    public static final String COLLECTION_MENU = "menu_items";
    public static final String COLLECTION_ORDENES = "ordenes";
    public static final String COLLECTION_CHAT = "chat_messages";

    private static FastEatRepository instance;
    private final List<MenuItem> localMenuItems = new ArrayList<>();
    private final List<Order> localOrders = new ArrayList<>();
    private final List<ChatMessage> localChatMessages = new ArrayList<>();
    private boolean useFirestore = false;
    private FirebaseFirestore db;

    public interface OnMenuLoadedListener {
        void onMenuLoaded(List<MenuItem> items);
    }

    public interface OnOrdersUpdatedListener {
        void onOrdersUpdated(List<Order> orders);
    }

    public interface OnChatMessagesListener {
        void onChatMessagesUpdated(List<ChatMessage> messages);
    }

    public interface OnActionResultListener {
        void onSuccess(String message);
        void onError(String error);
    }

    private FastEatRepository() {
        try {
            db = FirebaseFirestore.getInstance();
            useFirestore = true;
            Log.d(TAG, "Firebase Firestore inicializado exitosamente.");
        } catch (Exception e) {
            Log.w(TAG, "Firebase no está configurado totalmente. Usando almacenamiento local simulado para pruebas.");
            useFirestore = false;
        }
        initSeedMenuData();
    }

    public static synchronized FastEatRepository getInstance() {
        if (instance == null) {
            instance = new FastEatRepository();
        }
        return instance;
    }

    private void initSeedMenuData() {
        localMenuItems.clear();

        // Tienda 1 (Campus Centro)
        localMenuItems.add(new MenuItem(
                "item_1",
                "Chilaquiles Verdes con Pollo",
                "Totopos crujientes bañados en salsa verde casera, crema, queso fresco y pechuga deshebrada.",
                85.00,
                "https://images.unsplash.com/photo-1599785209707-a456fc1337cc?w=400",
                true,
                "Platillos",
                Arrays.asList("Tortilla", "Salsa Verde", "Pollo", "Crema", "Queso"),
                "tienda_1"
        ));

        localMenuItems.add(new MenuItem(
                "item_2",
                "Club Sándwich Universitario",
                "Pan integral de granos, jamón de pavo, tocino, queso gouda, jitomate y mayonesa con papas.",
                95.00,
                "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=400",
                true,
                "Platillos",
                Arrays.asList("Pan Integral", "Jamón", "Tocino", "Queso Gouda", "Papas"),
                "tienda_1"
        ));

        localMenuItems.add(new MenuItem(
                "item_3",
                "Café Capuchino Vainilla (16 oz)",
                "Espresso doble de grano gourmet con leche vaporizada y jarabe de vainilla natural.",
                55.00,
                "https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400",
                true,
                "Bebidas",
                Arrays.asList("Café Espresso", "Leche Vaporizada", "Vainilla"),
                "tienda_1"
        ));

        // Tienda 2 (Campus Norte)
        localMenuItems.add(new MenuItem(
                "item_4",
                "Smoothie Antiox Frutos Rojos",
                "Mezcla helada de fresas, zarzamoras, arándanos, yogur natural y miel de abeja.",
                60.00,
                "https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=400",
                true,
                "Bebidas",
                Arrays.asList("Frutos Rojos", "Yogur", "Miel"),
                "tienda_2"
        ));

        localMenuItems.add(new MenuItem(
                "item_5",
                "Muffin de Chispas de Chocolate",
                "Horneado por la mañana con mantequilla de buena calidad y chispas de chocolate semi-amargo.",
                35.00,
                "https://images.unsplash.com/photo-1607958996333-41aef7caefaa?w=400",
                true,
                "Snacks",
                Arrays.asList("Harina", "Chocolate", "Mantequilla"),
                "tienda_2"
        ));
    }

    /**
     * Carga el Menú filtrado estrictamente por tiendaId (Tienda 1 o Tienda 2)
     */
    public void fetchMenuItems(String tiendaId, OnMenuLoadedListener listener) {
        if (useFirestore && db != null) {
            db.collection(COLLECTION_MENU)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<MenuItem> items = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            if (item != null) {
                                item.setId(doc.getId());
                                if (tiendaId == null || tiendaId.equalsIgnoreCase("todas") || tiendaId.equalsIgnoreCase(item.getTiendaId())) {
                                    items.add(item);
                                }
                            }
                        }
                        if (items.isEmpty()) {
                            listener.onMenuLoaded(filterLocalMenu(tiendaId));
                        } else {
                            listener.onMenuLoaded(items);
                        }
                    })
                    .addOnFailureListener(e -> listener.onMenuLoaded(filterLocalMenu(tiendaId)));
        } else {
            listener.onMenuLoaded(filterLocalMenu(tiendaId));
        }
    }

    private List<MenuItem> filterLocalMenu(String tiendaId) {
        if (tiendaId == null || tiendaId.equalsIgnoreCase("todas")) {
            return new ArrayList<>(localMenuItems);
        }
        List<MenuItem> filtered = new ArrayList<>();
        for (MenuItem m : localMenuItems) {
            if (tiendaId.equalsIgnoreCase(m.getTiendaId())) {
                filtered.add(m);
            }
        }
        return filtered;
    }

    public void addMenuItem(MenuItem item, OnActionResultListener listener) {
        if (item.getId() == null || item.getId().isEmpty()) {
            item.setId("item_" + System.currentTimeMillis() % 10000);
        }
        localMenuItems.add(0, item);

        if (useFirestore && db != null) {
            db.collection(COLLECTION_MENU)
                    .add(item)
                    .addOnSuccessListener(doc -> listener.onSuccess("¡Nuevo alimento agregado a la tienda!"))
                    .addOnFailureListener(e -> listener.onSuccess("Alimento agregado localmente."));
        } else {
            listener.onSuccess("¡Nuevo alimento agregado a la tienda!");
        }
    }

    public void deleteMenuItem(String itemId, OnActionResultListener listener) {
        localMenuItems.removeIf(item -> item.getId().equals(itemId));

        if (useFirestore && db != null && !itemId.startsWith("item_")) {
            db.collection(COLLECTION_MENU)
                    .document(itemId)
                    .delete()
                    .addOnSuccessListener(aVoid -> listener.onSuccess("Alimento eliminado."))
                    .addOnFailureListener(e -> listener.onError("Error al eliminar alimento: " + e.getMessage()));
        } else {
            listener.onSuccess("Alimento eliminado del menú.");
        }
    }

    public void toggleMenuItemAvailability(String itemId, boolean disponible, OnActionResultListener listener) {
        for (MenuItem item : localMenuItems) {
            if (item.getId().equals(itemId)) {
                item.setDisponible(disponible);
                break;
            }
        }

        if (useFirestore && db != null && !itemId.startsWith("item_")) {
            db.collection(COLLECTION_MENU)
                    .document(itemId)
                    .update("disponible", disponible)
                    .addOnSuccessListener(aVoid -> listener.onSuccess("Disponibilidad actualizada."))
                    .addOnFailureListener(e -> listener.onError("Error al actualizar disponibilidad."));
        } else {
            listener.onSuccess("Disponibilidad actualizada.");
        }
    }

    public void submitOrder(Order order, OnActionResultListener listener) {
        if (useFirestore && db != null) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("usuarioId", order.getUsuarioId());
            orderMap.put("carreraUsuario", order.getCarreraUsuario());
            orderMap.put("tiendaId", order.getTiendaId());
            orderMap.put("total", order.getTotal());
            orderMap.put("estatus", order.getEstatus());
            orderMap.put("timestamp", order.getTimestamp());
            orderMap.put("distanciaKm", order.getDistanciaKm());
            orderMap.put("notas", order.getNotas());

            List<Map<String, Object>> itemsList = new ArrayList<>();
            for (OrderItem item : order.getItems()) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("menuItemId", item.getMenuItemId());
                itemMap.put("nombre", item.getNombre());
                itemMap.put("precioUnitario", item.getPrecioUnitario());
                itemMap.put("cantidad", item.getCantidad());
                itemsList.add(itemMap);
            }
            orderMap.put("items", itemsList);

            db.collection(COLLECTION_ORDENES)
                    .add(orderMap)
                    .addOnSuccessListener(documentReference -> {
                        order.setId(documentReference.getId());
                        localOrders.add(0, order);
                        listener.onSuccess("¡Pedido enviado a la tienda correspondiente!");
                    })
                    .addOnFailureListener(e -> {
                        order.setId("ORD-" + System.currentTimeMillis() % 10000);
                        localOrders.add(0, order);
                        listener.onSuccess("¡Pedido registrado localmente!");
                    });
        } else {
            order.setId("ORD-" + System.currentTimeMillis() % 10000);
            localOrders.add(0, order);
            listener.onSuccess("¡Pedido enviado a la tienda (Modo Demostración)!");
        }
    }

    public void cancelOrder(String orderId, OnActionResultListener listener) {
        for (Order o : localOrders) {
            if (o.getId().equals(orderId)) {
                if (Order.STATUS_ENTREGADO.equals(o.getEstatus())) {
                    listener.onError("No se puede cancelar un pedido que ya fue entregado.");
                    return;
                }
                o.setEstatus(Order.STATUS_CANCELADO);
                break;
            }
        }

        if (useFirestore && db != null && !orderId.startsWith("ORD-")) {
            db.collection(COLLECTION_ORDENES)
                    .document(orderId)
                    .update("estatus", Order.STATUS_CANCELADO)
                    .addOnSuccessListener(aVoid -> listener.onSuccess("Pedido cancelado exitosamente."))
                    .addOnFailureListener(e -> listener.onError("Error al cancelar pedido: " + e.getMessage()));
        } else {
            listener.onSuccess("Pedido cancelado exitosamente.");
        }
    }

    /**
     * Observa comandas filtradas estrictamente por tiendaId (El personal solo ve pedidos de su tienda)
     */
    public void observeOrders(String tiendaId, OnOrdersUpdatedListener listener) {
        if (useFirestore && db != null) {
            db.collection(COLLECTION_ORDENES)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .addSnapshotListener((value, error) -> {
                        if (error != null) {
                            listener.onOrdersUpdated(filterLocalOrders(tiendaId));
                            return;
                        }
                        if (value != null) {
                            List<Order> orders = new ArrayList<>();
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                Order o = doc.toObject(Order.class);
                                if (o != null) {
                                    o.setId(doc.getId());
                                    if (tiendaId == null || tiendaId.equalsIgnoreCase("todas") || tiendaId.equalsIgnoreCase(o.getTiendaId())) {
                                        orders.add(o);
                                    }
                                }
                            }
                            listener.onOrdersUpdated(orders.isEmpty() ? filterLocalOrders(tiendaId) : orders);
                        }
                    });
        } else {
            listener.onOrdersUpdated(filterLocalOrders(tiendaId));
        }
    }

    private List<Order> filterLocalOrders(String tiendaId) {
        if (tiendaId == null || tiendaId.equalsIgnoreCase("todas")) {
            return new ArrayList<>(localOrders);
        }
        List<Order> filtered = new ArrayList<>();
        for (Order o : localOrders) {
            if (tiendaId.equalsIgnoreCase(o.getTiendaId())) {
                filtered.add(o);
            }
        }
        return filtered;
    }

    public void updateOrderStatus(String orderId, String newStatus, OnActionResultListener listener) {
        if (useFirestore && db != null && !orderId.startsWith("ORD-")) {
            db.collection(COLLECTION_ORDENES)
                    .document(orderId)
                    .update("estatus", newStatus)
                    .addOnSuccessListener(aVoid -> listener.onSuccess("Estatus actualizado a: " + newStatus))
                    .addOnFailureListener(e -> listener.onError("Error al actualizar estatus: " + e.getMessage()));
        }

        for (Order o : localOrders) {
            if (o.getId().equals(orderId)) {
                o.setEstatus(newStatus);
                break;
            }
        }
        listener.onSuccess("Estatus actualizado a: " + newStatus);
    }

    public void sendChatMessage(ChatMessage message, OnActionResultListener listener) {
        message.setId("msg_" + System.currentTimeMillis());
        localChatMessages.add(message);

        if (useFirestore && db != null) {
            db.collection(COLLECTION_CHAT)
                    .add(message)
                    .addOnSuccessListener(doc -> listener.onSuccess("Mensaje enviado"))
                    .addOnFailureListener(e -> listener.onSuccess("Mensaje enviado"));
        } else {
            listener.onSuccess("Mensaje enviado");
        }
    }

    public void observeChatMessages(String orderId, OnChatMessagesListener listener) {
        if (useFirestore && db != null) {
            db.collection(COLLECTION_CHAT)
                    .whereEqualTo("orderId", orderId)
                    .orderBy("timestamp", Query.Direction.ASCENDING)
                    .addSnapshotListener((value, error) -> {
                        if (error != null) {
                            listener.onChatMessagesUpdated(filterLocalChatMessages(orderId));
                            return;
                        }
                        if (value != null) {
                            List<ChatMessage> list = new ArrayList<>();
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                ChatMessage m = doc.toObject(ChatMessage.class);
                                if (m != null) {
                                    m.setId(doc.getId());
                                    list.add(m);
                                }
                            }
                            listener.onChatMessagesUpdated(list.isEmpty() ? filterLocalChatMessages(orderId) : list);
                        }
                    });
        } else {
            listener.onChatMessagesUpdated(filterLocalChatMessages(orderId));
        }
    }

    private List<ChatMessage> filterLocalChatMessages(String orderId) {
        List<ChatMessage> result = new ArrayList<>();
        for (ChatMessage m : localChatMessages) {
            if (orderId == null || orderId.isEmpty() || orderId.equals(m.getOrderId())) {
                result.add(m);
            }
        }
        return result;
    }
}
