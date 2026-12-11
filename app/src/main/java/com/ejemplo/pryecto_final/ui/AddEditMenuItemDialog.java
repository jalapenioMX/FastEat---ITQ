package com.ejemplo.pryecto_final.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.ejemplo.pryecto_final.databinding.DialogAddMenuItemBinding;
import com.ejemplo.pryecto_final.model.MenuItem;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.repository.FastEatRepository;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Diálogo seguro con validación estricta de rol para Agregar Alimentos
 */
public class AddEditMenuItemDialog extends BottomSheetDialogFragment {

    private DialogAddMenuItemBinding binding;
    private OnMenuItemAddedListener listener;
    private String selectedPhotoUriString = "";

    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;

    public interface OnMenuItemAddedListener {
        void onItemAdded();
    }

    public AddEditMenuItemDialog(OnMenuItemAddedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddMenuItemBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Validación estricta de seguridad: Si no es personal o admin, rechazar acceso
        User currentUser = AuthManager.getCurrentUser(requireContext());
        if (currentUser == null || !currentUser.isPersonal()) {
            Toast.makeText(requireContext(), "Acceso denegado: Los alumnos no pueden agregar platillos.", Toast.LENGTH_LONG).show();
            dismiss();
            return;
        }

        setupCategorySpinner();
        setupImageLaunchers();

        binding.btnTomarFotoCamara.setOnClickListener(v -> checkCameraPermissionAndLaunch());
        binding.btnElegirGaleria.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        binding.btnGuardarAlimento.setOnClickListener(v -> saveMenuItem());
    }

    private void setupImageLaunchers() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null && extras.get("data") != null) {
                            Bitmap imageBitmap = (Bitmap) extras.get("data");
                            binding.imgFotoPreview.setImageBitmap(imageBitmap);
                            binding.llPlaceholderFoto.setVisibility(View.GONE);

                            String savedPath = MediaStore.Images.Media.insertImage(
                                    requireContext().getContentResolver(),
                                    imageBitmap,
                                    "platillo_" + System.currentTimeMillis(),
                                    "Fotografía de alimento"
                            );
                            if (savedPath != null) {
                                selectedPhotoUriString = savedPath;
                            }
                        }
                    }
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUriString = uri.toString();
                        binding.llPlaceholderFoto.setVisibility(View.GONE);
                        Glide.with(requireContext())
                                .load(uri)
                                .into(binding.imgFotoPreview);
                    }
                }
        );
    }

    private void checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 1003);
            launchCameraIntent();
        } else {
            launchCameraIntent();
        }
    }

    private void launchCameraIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No se pudo abrir la cámara.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupCategorySpinner() {
        String[] categories = new String[]{"Platillos", "Bebidas", "Snacks"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories);
        binding.spCategoria.setAdapter(adapter);
    }

    private void saveMenuItem() {
        User currentUser = AuthManager.getCurrentUser(requireContext());
        if (currentUser == null || !currentUser.isPersonal()) {
            Toast.makeText(requireContext(), "Acceso denegado.", Toast.LENGTH_SHORT).show();
            dismiss();
            return;
        }

        String nombre = binding.etNombre.getText() != null ? binding.etNombre.getText().toString().trim() : "";
        String descripcion = binding.etDescripcion.getText() != null ? binding.etDescripcion.getText().toString().trim() : "";
        String precioStr = binding.etPrecio.getText() != null ? binding.etPrecio.getText().toString().trim() : "";
        String categoria = binding.spCategoria.getSelectedItem() != null ? binding.spCategoria.getSelectedItem().toString() : "Platillos";
        String ingredientesStr = binding.etIngredientes.getText() != null ? binding.etIngredientes.getText().toString().trim() : "";

        if (TextUtils.isEmpty(nombre)) {
            Toast.makeText(requireContext(), "Por favor ingresa el nombre del alimento.", Toast.LENGTH_SHORT).show();
            return;
        }

        double precio = 0.0;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Por favor ingresa un precio válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        String fotoUrl = selectedPhotoUriString;
        if (TextUtils.isEmpty(fotoUrl)) {
            fotoUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400";
        }

        List<String> ingredientes = new ArrayList<>();
        if (!TextUtils.isEmpty(ingredientesStr)) {
            String[] parts = ingredientesStr.split(",");
            for (String p : parts) {
                ingredientes.add(p.trim());
            }
        }

        String tiendaId = currentUser.getTiendaId();

        MenuItem newItem = new MenuItem(
                "",
                nombre,
                descripcion,
                precio,
                fotoUrl,
                binding.cbDisponible.isChecked(),
                categoria,
                ingredientes,
                tiendaId
        );

        FastEatRepository.getInstance().addMenuItem(newItem, new FastEatRepository.OnActionResultListener() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onItemAdded();
                }
                dismiss();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
