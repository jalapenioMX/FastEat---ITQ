package com.ejemplo.pryecto_final.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ejemplo.pryecto_final.R;
import com.ejemplo.pryecto_final.databinding.ItemChatMessageBinding;
import com.ejemplo.pryecto_final.model.ChatMessage;
import com.ejemplo.pryecto_final.model.User;
import com.ejemplo.pryecto_final.util.AuthManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para los mensajes del Chat entre Usuario y Cafetería
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final Context context;
    private final List<ChatMessage> messages = new ArrayList<>();
    private final User currentUser;

    public ChatAdapter(Context context) {
        this.context = context;
        this.currentUser = AuthManager.getCurrentUser(context);
    }

    public void setMessages(List<ChatMessage> newMessages) {
        this.messages.clear();
        if (newMessages != null) {
            this.messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatMessageBinding binding = ItemChatMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ChatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    class ChatViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatMessageBinding binding;

        public ChatViewHolder(@NonNull ItemChatMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ChatMessage message) {
            boolean isMine = currentUser != null && currentUser.getUsername().equalsIgnoreCase(message.getSenderUsername());

            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String timeStr = message.getTimestamp() > 0 ? sdf.format(new Date(message.getTimestamp())) : "";
            String roleTag = User.ROLE_PERSONAL.equalsIgnoreCase(message.getSenderRole()) ? "[Personal Cafetería]" : "[Alumno]";

            binding.tvChatSender.setText(message.getSenderUsername() + " " + roleTag + " • " + timeStr);
            binding.tvChatMessageText.setText(message.getMensaje());

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.cardMessageBubble.getLayoutParams();
            if (isMine) {
                params.gravity = Gravity.END;
                binding.cardMessageBubble.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary_brand));
                binding.tvChatSender.setTextColor(Color.parseColor("#FFE0B2"));
                binding.tvChatMessageText.setTextColor(Color.WHITE);
            } else {
                params.gravity = Gravity.START;
                binding.cardMessageBubble.setCardBackgroundColor(Color.parseColor("#E0E0E0"));
                binding.tvChatSender.setTextColor(Color.parseColor("#616161"));
                binding.tvChatMessageText.setTextColor(Color.parseColor("#212121"));
            }
            binding.cardMessageBubble.setLayoutParams(params);
        }
    }
}
