package com.ejemplo.pryecto_final.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ejemplo.pryecto_final.adapter.ChatAdapter;
import com.ejemplo.pryecto_final.databinding.DialogChatBinding;
import com.ejemplo.pryecto_final.model.ChatMessage;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.repository.FastEatRepository;
import com.ejemplo.pryecto_final.util.AuthManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * Diálogo de Chat en Tiempo Real entre Estudiante y Cafetería
 */
public class ChatBottomSheetDialog extends BottomSheetDialogFragment {

    private DialogChatBinding binding;
    private ChatAdapter chatAdapter;
    private String orderId;

    public ChatBottomSheetDialog() {
        this.orderId = "";
    }

    public ChatBottomSheetDialog(String orderId) {
        this.orderId = orderId != null ? orderId : "";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        chatAdapter = new ChatAdapter(requireContext());
        binding.rvChatMessages.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChatMessages.setAdapter(chatAdapter);

        if (!TextUtils.isEmpty(orderId)) {
            binding.tvChatTitle.setText("Chat del Pedido #" + orderId.substring(Math.max(0, orderId.length() - 5)));
        }

        observeMessages();

        binding.btnEnviarMensaje.setOnClickListener(v -> sendMessage());
    }

    private void observeMessages() {
        FastEatRepository.getInstance().observeChatMessages(orderId, messages -> {
            if (binding != null) {
                chatAdapter.setMessages(messages);
                if (messages != null && !messages.isEmpty()) {
                    binding.rvChatMessages.smoothScrollToPosition(messages.size() - 1);
                }
            }
        });
    }

    private void sendMessage() {
        String texto = binding.etMensajeChat.getText() != null ? binding.etMensajeChat.getText().toString().trim() : "";
        if (TextUtils.isEmpty(texto)) return;

        User currentUser = AuthManager.getCurrentUser(requireContext());
        if (currentUser == null) {
            Toast.makeText(requireContext(), "Inicia sesión para enviar mensajes.", Toast.LENGTH_SHORT).show();
            return;
        }

        ChatMessage message = new ChatMessage(
                "",
                orderId,
                currentUser.getUsername(),
                currentUser.getRole(),
                texto,
                System.currentTimeMillis()
        );

        FastEatRepository.getInstance().sendChatMessage(message, new FastEatRepository.OnActionResultListener() {
            @Override
            public void onSuccess(String msg) {
                if (binding != null) {
                    binding.etMensajeChat.setText("");
                    observeMessages();
                }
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
