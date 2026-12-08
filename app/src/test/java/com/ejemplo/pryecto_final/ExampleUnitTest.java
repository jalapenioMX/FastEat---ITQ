package com.ejemplo.pryecto_final;

import com.ejemplo.pryecto_final.model.CafeteriaLocation;
import com.ejemplo.pryecto_final.model.OrderItem;
import com.ejemplo.pryecto_final.util.GeofenceHelper;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas Unitarias Locales (JUnit 4) para la lógica de negocio de FastEat (PRD 4).
 */
public class ExampleUnitTest {

    @Test
    public void testOrderItemSubtotal() {
        OrderItem item = new OrderItem("item_1", "Chilaquiles", 85.00, 2);
        assertEquals(170.00, item.getSubtotal(), 0.001);
    }

    @Test
    public void testCafeteriaStoreRetrieval() {
        CafeteriaLocation store1 = GeofenceHelper.getCafeteriaById("tienda_1");
        assertNotNull(store1);
        assertEquals("tienda_1", store1.getId());

        CafeteriaLocation store2 = GeofenceHelper.getCafeteriaById("tienda_2");
        assertNotNull(store2);
        assertEquals("tienda_2", store2.getId());
    }

    @Test
    public void testGeofenceDistanceCalculation() {
        // Coordenadas de Tienda 1 (Campus Centro)
        double storeLat = 20.590012;
        double storeLon = -100.388145;

        // Distancia a la misma coordenada debe ser 0 km
        double distance = GeofenceHelper.calculateDistanceKm(storeLat, storeLon, GeofenceHelper.getCafeteriaById("tienda_1"));
        assertEquals(0.0, distance, 0.01);
    }
}
