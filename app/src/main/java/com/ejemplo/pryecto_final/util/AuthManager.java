package com.ejemplo.pryecto_final.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.ejemplo.pryecto_final.model.User;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestor de Autenticación, Sesiones y Sincronización con Carrera y Tiendas en Firebase
 */
public class AuthManager {

    private static final String TAG = "AuthManager";
    public static final String COLLECTION_USUARIOS = "usuarios";

    private static final String PREF_NAME = "FastEatAuthPrefs";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_ROLE = "role";
    private static final String KEY_CARRERA = "carrera";
    private static final String KEY_TIENDA_ID = "tienda_id";

    private static final List<User> userMemoryList = new ArrayList<>();
    private static FirebaseFirestore firestoreDb;
    private static boolean isFirestoreAvailable = false;

    static {
        try {
            firestoreDb = FirebaseFirestore.getInstance();
            isFirestoreAvailable = true;
            Log.d(TAG, "Firebase Firestore disponible para Usuarios.");
        } catch (Exception e) {
            Log.w(TAG, "Firestore no está disponible aún. Usando memoria de respaldo.");
            isFirestoreAvailable = false;
        }

        // Cuentas semilla por defecto
        userMemoryList.add(new User("usr_admin", "admin", "admin123", "Administrador General", User.ROLE_ADMIN, "Administración", "todas"));
        userMemoryList.add(new User("usr_personal_1", "cafeteria1", "1234", "Encargado Tienda 1 (Centro)", User.ROLE_PERSONAL, "Gastronomía", "tienda_1"));
        userMemoryList.add(new User("usr_personal_2", "cafeteria2", "1234", "Encargado Tienda 2 (Norte)", User.ROLE_PERSONAL, "Gastronomía", "tienda_2"));
        userMemoryList.add(new User("usr_estudiante_1", "estudiante", "1234", "Carlos Alumno", User.ROLE_ESTUDIANTE, "Ing. Sistemas Computacionales", "tienda_1"));
    }

    public interface OnAuthListener {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface OnUsersLoadedListener {
        void onUsersLoaded(List<User> users);
    }

    public static void saveUserToFirestore(User user) {
        if (isFirestoreAvailable && firestoreDb != null && user != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("password", user.getPassword());
            userMap.put("nombre", user.getNombre());
            userMap.put("role", user.getRole());
            userMap.put("carrera", user.getCarrera());
            userMap.put("tiendaId", user.getTiendaId());

            firestoreDb.collection(COLLECTION_USUARIOS)
                    .document(user.getUsername())
                    .set(userMap)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Usuario " + user.getUsername() + " guardado en Firestore."))
                    .addOnFailureListener(e -> Log.e(TAG, "Error al guardar usuario en Firestore", e));
        }
    }

    public static void login(Context context, String username, String password, String selectedRole, OnAuthListener listener) {
        if (username == null || username.trim().isEmpty()) {
            listener.onError("Ingresa tu nombre de usuario.");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            listener.onError("Ingresa tu contraseña.");
            return;
        }

        final String cleanUsername = username.trim();

        if (isFirestoreAvailable && firestoreDb != null) {
            firestoreDb.collection(COLLECTION_USUARIOS)
                    .document(cleanUsername)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            User user = doc.toObject(User.class);
                            if (user != null && password.equals(user.getPassword())) {
                                updateMemoryUser(user);
                                saveSession(context, user);
                                listener.onSuccess(user);
                                return;
                            } else {
                                listener.onError("Contraseña incorrecta.");
                                return;
                            }
                        }

                        loginLocalOrRegister(context, cleanUsername, password, selectedRole, listener);
                    })
                    .addOnFailureListener(e -> loginLocalOrRegister(context, cleanUsername, password, selectedRole, listener));
        } else {
            loginLocalOrRegister(context, cleanUsername, password, selectedRole, listener);
        }
    }

    private static void loginLocalOrRegister(Context context, String username, String password, String selectedRole, OnAuthListener listener) {
        for (User u : userMemoryList) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (u.getPassword().equals(password)) {
                    saveSession(context, u);
                    saveUserToFirestore(u);
                    listener.onSuccess(u);
                    return;
                } else {
                    listener.onError("Contraseña incorrecta.");
                    return;
                }
            }
        }

        String role = selectedRole != null ? selectedRole : User.ROLE_ESTUDIANTE;
        String nombreVisible = User.ROLE_ADMIN.equalsIgnoreCase(role) ? "Admin (" + username + ")" :
                (User.ROLE_PERSONAL.equalsIgnoreCase(role) ? "Personal (" + username + ")" : "Estudiante (" + username + ")");
        User newUser = new User("usr_" + System.currentTimeMillis() % 10000, username, password, nombreVisible, role, "Ing. Sistemas Computacionales", "tienda_1");
        userMemoryList.add(newUser);
        saveSession(context, newUser);
        saveUserToFirestore(newUser);
        listener.onSuccess(newUser);
    }

    public static void loginWithGoogle(Context context, String googleEmail, String googleName, String selectedRole, OnAuthListener listener) {
        if (googleEmail == null || googleEmail.trim().isEmpty()) {
            listener.onError("No se pudo obtener el correo de Google.");
            return;
        }

        String username = googleEmail.split("@")[0];
        String nombre = (googleName != null && !googleName.trim().isEmpty()) ? googleName : "Usuario Google (" + username + ")";

        for (User u : userMemoryList) {
            if (u.getUsername().equalsIgnoreCase(username) || u.getUsername().equalsIgnoreCase(googleEmail)) {
                saveSession(context, u);
                saveUserToFirestore(u);
                listener.onSuccess(u);
                return;
            }
        }

        String role = selectedRole != null ? selectedRole : User.ROLE_ESTUDIANTE;
        User newUser = new User("usr_g_" + System.currentTimeMillis() % 10000, username, "google_auth", nombre, role, "Ing. Industrial", "tienda_1");
        userMemoryList.add(newUser);
        saveSession(context, newUser);
        saveUserToFirestore(newUser);
        listener.onSuccess(newUser);
    }

    public static void fetchRegisteredUsers(OnUsersLoadedListener listener) {
        if (isFirestoreAvailable && firestoreDb != null) {
            firestoreDb.collection(COLLECTION_USUARIOS)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<User> list = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            User u = doc.toObject(User.class);
                            if (u != null) {
                                list.add(u);
                                updateMemoryUser(u);
                            }
                        }
                        listener.onUsersLoaded(list.isEmpty() ? getRegisteredUsers() : list);
                    })
                    .addOnFailureListener(e -> listener.onUsersLoaded(getRegisteredUsers()));
        } else {
            listener.onUsersLoaded(getRegisteredUsers());
        }
    }

    public static List<User> getRegisteredUsers() {
        return new ArrayList<>(userMemoryList);
    }

    public static void createUser(Context context, String username, String password, String nombre, String role, OnAuthListener listener) {
        createUser(context, username, password, nombre, role, "Ing. Sistemas Computacionales", "tienda_1", listener);
    }

    public static void createUser(Context context, String username, String password, String nombre, String role, String carrera, String tiendaId, OnAuthListener listener) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            listener.onError("Ingresa un usuario y contraseña válidos.");
            return;
        }

        for (User u : userMemoryList) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                listener.onError("El nombre de usuario ya existe.");
                return;
            }
        }

        User newUser = new User("usr_" + System.currentTimeMillis() % 10000, username.trim(), password.trim(), nombre, role, carrera, tiendaId);
        userMemoryList.add(newUser);
        saveUserToFirestore(newUser);
        listener.onSuccess(newUser);
    }

    public static void changePassword(String username, String newPassword, OnAuthListener listener) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            listener.onError("La contraseña no puede estar vacía.");
            return;
        }

        for (User u : userMemoryList) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                u.setPassword(newPassword.trim());
                saveUserToFirestore(u);
                listener.onSuccess(u);
                return;
            }
        }

        if (isFirestoreAvailable && firestoreDb != null) {
            firestoreDb.collection(COLLECTION_USUARIOS)
                    .document(username)
                    .update("password", newPassword.trim())
                    .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                    .addOnFailureListener(e -> listener.onError("Error actualizando contraseña en Firebase."));
        } else {
            listener.onError("Usuario no encontrado.");
        }
    }

    public static void deleteUser(String username, OnAuthListener listener) {
        if ("admin".equalsIgnoreCase(username)) {
            listener.onError("No se puede eliminar la cuenta de Administrador Principal.");
            return;
        }

        userMemoryList.removeIf(u -> u.getUsername().equalsIgnoreCase(username));

        if (isFirestoreAvailable && firestoreDb != null) {
            firestoreDb.collection(COLLECTION_USUARIOS)
                    .document(username)
                    .delete()
                    .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                    .addOnFailureListener(e -> listener.onError("Error al eliminar usuario en Firebase."));
        } else {
            listener.onSuccess(null);
        }
    }

    private static void updateMemoryUser(User user) {
        for (int i = 0; i < userMemoryList.size(); i++) {
            if (userMemoryList.get(i).getUsername().equalsIgnoreCase(user.getUsername())) {
                userMemoryList.set(i, user);
                return;
            }
        }
        userMemoryList.add(user);
    }

    public static void saveSession(Context context, User user) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_ID, user.getId())
                .putString(KEY_USERNAME, user.getUsername())
                .putString(KEY_NOMBRE, user.getNombre())
                .putString(KEY_ROLE, user.getRole())
                .putString(KEY_CARRERA, user.getCarrera())
                .putString(KEY_TIENDA_ID, user.getTiendaId())
                .apply();
    }

    public static User getCurrentUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(KEY_LOGGED_IN, false);
        if (!isLoggedIn) return null;

        String username = prefs.getString(KEY_USERNAME, "usuario");
        for (User u : userMemoryList) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }

        return new User(
                prefs.getString(KEY_USER_ID, "usr_anon"),
                username,
                "",
                prefs.getString(KEY_NOMBRE, "Usuario Campus"),
                prefs.getString(KEY_ROLE, User.ROLE_ESTUDIANTE),
                prefs.getString(KEY_CARRERA, "Ing. Sistemas Computacionales"),
                prefs.getString(KEY_TIENDA_ID, "tienda_1")
        );
    }

    public static boolean isLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public static void logout(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
