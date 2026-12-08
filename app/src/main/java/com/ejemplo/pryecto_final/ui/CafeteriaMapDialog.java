package com.ejemplo.pryecto_final.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.ejemplo.pryecto_final.databinding.DialogCafeteriaMapBinding;
import com.ejemplo.pryecto_final.model.CafeteriaLocation;
import com.ejemplo.pryecto_final.util.GeofenceHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;
import java.util.Locale;

/**
 * Diálogo Interactivo para Selección de Cafetería ITQ y Mapa de Distancia
 */
public class CafeteriaMapDialog extends BottomSheetDialogFragment {

    private DialogCafeteriaMapBinding binding;
    private FusedLocationProviderClient locationClient;
    private double currentUserLat = GeofenceHelper.getSelectedCafeteria().getLatitud() + 0.003; // Coordenada de prueba por defecto
    private double currentUserLon = GeofenceHelper.getSelectedCafeteria().getLongitud() + 0.003;
    private CafeteriaLocation currentSelection;
    private OnCafeteriaSelectedListener selectionListener;

    public interface OnCafeteriaSelectedListener {
        void onCafeteriaSelected(CafeteriaLocation cafeteria, double distanceKm);
    }

    public CafeteriaMapDialog(OnCafeteriaSelectedListener selectionListener) {
        this.selectionListener = selectionListener;
        this.currentSelection = GeofenceHelper.getSelectedCafeteria();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCafeteriaMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        locationClient = LocationServices.getFusedLocationProviderClient(requireContext());
        setupSpinner();
        fetchCurrentLocation();

        // Botón abrir Google Maps
        binding.btnAbrirGoogleMaps.setOnClickListener(v -> {
            GeofenceHelper.openGoogleMapsNavigation(requireContext(), currentUserLat, currentUserLon, currentSelection);
        });

        // Botón confirmar selección
        binding.btnSeleccionarCafeteria.setOnClickListener(v -> {
            GeofenceHelper.setSelectedCafeteria(currentSelection);
            double distanceKm = GeofenceHelper.calculateDistanceKm(currentUserLat, currentUserLon, currentSelection);
            if (selectionListener != null) {
                selectionListener.onCafeteriaSelected(currentSelection, distanceKm);
            }
            Toast.makeText(requireContext(), "Cafetería seleccionada: " + currentSelection.getNombre(), Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }

    private void setupSpinner() {
        List<CafeteriaLocation> cafeterias = GeofenceHelper.CAFETERIAS_ITQ;
        ArrayAdapter<CafeteriaLocation> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                cafeterias
        );
        binding.spinnerCafeterias.setAdapter(adapter);

        // Seleccionar item actual
        for (int i = 0; i < cafeterias.size(); i++) {
            if (cafeterias.get(i).getId().equals(currentSelection.getId())) {
                binding.spinnerCafeterias.setSelection(i);
                break;
            }
        }

        binding.spinnerCafeterias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSelection = cafeterias.get(position);
                updateMapCardUI();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchCurrentLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    currentUserLat = location.getLatitude();
                    currentUserLon = location.getLongitude();
                }
                updateMapCardUI();
            }).addOnFailureListener(e -> updateMapCardUI());
        } else {
            updateMapCardUI();
        }
    }

    private void updateMapCardUI() {
        if (binding == null || currentSelection == null) return;

        double distanceKm = GeofenceHelper.calculateDistanceKm(currentUserLat, currentUserLon, currentSelection);
        boolean isWithinRange = distanceKm <= currentSelection.getRadioMaximoKm();

        binding.tvNombreCafeteriaMapa.setText(currentSelection.getNombre());
        binding.tvDistanciaGrafica.setText(GeofenceHelper.formatDistance(distanceKm));
        binding.tvCoordenadasDetalle.setText(String.format(
                Locale.getDefault(),
                "Ubicación Cafetería: Lat %.5f, Lon %.5f",
                currentSelection.getLatitud(), currentSelection.getLongitud()
        ));

        if (isWithinRange) {
            binding.tvStatusGeofence.setText(String.format(Locale.getDefault(), "✓ En rango (< %.1f km)", currentSelection.getRadioMaximoKm()));
            binding.tvStatusGeofence.setTextColor(Color.parseColor("#2E7D32"));
            binding.tvMapBadge.setText("📍 DENTRO DEL RANGO CAMPUS");
            binding.tvMapBadge.setBackgroundColor(Color.parseColor("#E8F5E9"));
            binding.tvMapBadge.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            binding.tvStatusGeofence.setText(String.format(Locale.getDefault(), "✗ Fuera de rango (> %.1f km)", currentSelection.getRadioMaximoKm()));
            binding.tvStatusGeofence.setTextColor(Color.parseColor("#C62828"));
            binding.tvMapBadge.setText("⚠️ FUERA DEL RANGO PERMITIDO");
            binding.tvMapBadge.setBackgroundColor(Color.parseColor("#FFEBEE"));
            binding.tvMapBadge.setTextColor(Color.parseColor("#C62828"));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
