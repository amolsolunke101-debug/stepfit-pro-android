package com.amolsolunke.stepfitpro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class AdminActivity extends Activity {
    private static final int PAGE_SIZE = 25;
    private LinearLayout rows;
    private EditText searchInput;
    private Button moreButton;
    private String ownerUid;
    private DocumentSnapshot lastVisible;
    private boolean loading;
    private boolean searching;
    private String activeSearch = "";
    private int requestGeneration;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        com.google.firebase.auth.FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        ownerUid = current == null ? null : current.getUid();
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("StepFit PRO — Admin Panel");
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setHint("Search users by name (case-sensitive)");
        root.addView(searchInput);
        Button searchButton = new Button(this);
        searchButton.setText("Search");
        searchButton.setOnClickListener(v -> startSearch());
        root.addView(searchButton);

        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        root.addView(rows);
        moreButton = new Button(this);
        moreButton.setText("Load more users");
        moreButton.setVisibility(View.GONE);
        moreButton.setOnClickListener(v -> loadUsers(false));
        root.addView(moreButton);
        verifyAndLoad();
    }

    private boolean activityUsable() {
        return !isFinishing() && !isDestroyed();
    }

    private boolean sameAccount() {
        com.google.firebase.auth.FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        return current != null && AdminActionPolicy.isSameAccount(ownerUid, current.getUid());
    }

    private void verifyAndLoad() {
        if (!sameAccount()) { deny(); return; }
        // loadUsers refreshes the custom claim before every list/search page.
        loadUsers(true);
    }

    private void deny() {
        Toast.makeText(this, "Admin access denied.", Toast.LENGTH_LONG).show();
        finish();
    }

    private void startSearch() {
        activeSearch = searchInput.getText().toString().trim();
        requestGeneration++;
        searching = !activeSearch.isEmpty();
        lastVisible = null;
        rows.removeAllViews();
        moreButton.setVisibility(View.GONE);
        loadUsers(true);
    }

    private void loadUsers(boolean reset) {
        if (!sameAccount()) { deny(); return; }
        if (loading) return;
        loading = true;
        moreButton.setEnabled(false);

        // A custom claim can be revoked while this screen is open. Refresh it
        // before every page request, including pagination and name searches;
        // Firestore rules remain the authoritative access-control boundary.
        StepFitCloud.isAdmin((allowed, message) -> runOnUiThread(() -> {
            if (!activityUsable()) {
                loading = false;
                return;
            }
            if (!allowed || !sameAccount()) {
                loading = false;
                deny();
                return;
            }
            performLoadUsers(reset);
        }));
    }

    private void performLoadUsers(boolean reset) {
        final int requestId = requestGeneration;
        if (reset) {
            lastVisible = null;
            rows.removeAllViews();
        }

        Query query;
        if (searching) {
            query = FirebaseFirestore.getInstance().collection("users")
                .orderBy("name")
                .whereGreaterThanOrEqualTo("name", activeSearch)
                .whereLessThanOrEqualTo("name", activeSearch + "\uf8ff")
                .limit(PAGE_SIZE);
        } else {
            query = FirebaseFirestore.getInstance().collection("users")
                .orderBy(com.google.firebase.firestore.FieldPath.documentId())
                .limit(PAGE_SIZE);
        }
        if (lastVisible != null) query = query.startAfter(lastVisible);

        query.get().addOnSuccessListener(snapshot -> {
            loading = false;
            if (requestId != requestGeneration) {
                loadUsers(true);
                return;
            }
            if (!activityUsable() || !sameAccount()) { deny(); return; }
            if (!snapshot.isEmpty()) lastVisible = snapshot.getDocuments().get(snapshot.size() - 1);
            boolean hasMore = snapshot.size() == PAGE_SIZE;
            for (DocumentSnapshot doc : snapshot.getDocuments()) addUserRow(doc);
            moreButton.setVisibility(hasMore ? View.VISIBLE : View.GONE);
            moreButton.setEnabled(true);
            if (snapshot.isEmpty() && reset) {
                TextView empty = new TextView(this);
                empty.setText(searching ? "No matching users found." : "No registered users found.");
                rows.addView(empty);
            }
        }).addOnFailureListener(error -> {
            loading = false;
            moreButton.setEnabled(true);
            if (requestId != requestGeneration) {
                loadUsers(true);
                return;
            }
            if (!activityUsable()) return;
            if (!sameAccount()) { deny(); return; }
            Toast.makeText(this,
                "Could not load users: " + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void addUserRow(DocumentSnapshot doc) {
        String uid = doc.getId();
        String name = doc.getString("name");
        String email = doc.getString("email");
        boolean blocked = Boolean.TRUE.equals(doc.getBoolean("blocked"));
        TextView details = new TextView(this);
        details.setPadding(0, 18, 0, 6);
        details.setText((name == null || name.trim().isEmpty() ? "Unnamed user" : name)
            + "\n" + (email == null ? "No email" : email)
            + "\nUID: " + uid + "\nStatus: " + (blocked ? "Blocked" : "Active"));
        details.setTextSize(14);
        rows.addView(details);
        if (!uid.equals(ownerUid)) {
            Button action = new Button(this);
            action.setText(blocked ? "Unblock user" : "Block user");
            action.setOnClickListener(v -> confirmBlock(uid, blocked));
            rows.addView(action);
        } else {
            TextView self = new TextView(this);
            self.setText("Current admin account — protected from self-blocking");
            rows.addView(self);
        }
    }

    private void confirmBlock(String targetUid, boolean currentlyBlocked) {
        if (!sameAccount()) { deny(); return; }
        new AlertDialog.Builder(this)
            .setTitle(currentlyBlocked ? "Unblock account?" : "Block account?")
            .setMessage(currentlyBlocked
                ? "This user will regain access to protected cloud features."
                : "This user will lose access to protected cloud features.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm", (dialog, which) -> {
                if (!sameAccount() || !AdminActionPolicy.canManageTarget(ownerUid, targetUid)) {
                    Toast.makeText(this, "You cannot change your own administrator account.", Toast.LENGTH_LONG).show();
                    return;
                }
                StepFitCloud.setUserBlocked(targetUid, !currentlyBlocked, (ok, message) ->
                    runOnUiThread(() -> {
                        if (!activityUsable()) return;
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        if (ok && sameAccount()) loadUsers(true);
                    }));
            }).show();
    }
}
