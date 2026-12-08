package com.ejemplo.pryecto_final.model;

import java.io.Serializable;

/**
 * Modelo de Datos: Mensaje de Chat entre Estudiante y Cafetería
 */
public class ChatMessage implements Serializable {

    private String id;
    private String orderId;
    private String senderUsername;
    private String senderRole; // "estudiante" o "personal"
    private String mensaje;
    private long timestamp;

    public ChatMessage() {}

    public ChatMessage(String id, String orderId, String senderUsername, String senderRole, String mensaje, long timestamp) {
        this.id = id;
        this.orderId = orderId;
        this.senderUsername = senderUsername;
        this.senderRole = senderRole;
        this.mensaje = mensaje;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }

    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
