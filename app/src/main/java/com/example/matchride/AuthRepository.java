package com.example.matchride;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRepository {

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String message);
    }

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;

    public AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.firestore = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public void signOut() {
        firebaseAuth.signOut();
    }

    public void login(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        callback.onSuccess(firebaseAuth.getCurrentUser());
                    } else {
                        String message = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "שגיאה בהתחברות";
                        callback.onError(message);
                    }
                });
    }

    public void register(String name, String email, String phone,
                         String password, String favoriteTeam, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || firebaseAuth.getCurrentUser() == null) {
                        String message = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "שגיאה בהרשמה";
                        callback.onError(message);
                        return;
                    }

                    FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                    String uid = firebaseUser.getUid();
                    User user = new User(uid, name, email, phone, favoriteTeam);

                    firestore.collection("users")
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener(unused -> callback.onSuccess(firebaseUser))
                            .addOnFailureListener(e -> {
                                // אם השמירה ל-Firestore נכשלה, נמחק את המשתמש מ-Auth
                                // כדי לא להשאיר חשבון ללא פרופיל
                                firebaseUser.delete();
                                callback.onError("שגיאה בשמירת פרטי המשתמש: " + e.getLocalizedMessage());
                            });
                });
    }
}