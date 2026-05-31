package com.example.numberbook;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.numberbook.adapter.ContactAdapter;
import com.example.numberbook.model.ApiResponse;
import com.example.numberbook.model.Contact;
import com.example.numberbook.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_READ_CONTACTS = 100;

    private RecyclerView    recyclerView;
    private ContactAdapter  adapter;
    private List<Contact>   contactList = new ArrayList<>();
    private EditText        etSearch;
    private Button          btnSync;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        etSearch     = findViewById(R.id.etSearch);
        btnSync      = findViewById(R.id.btnSync);

        adapter = new ContactAdapter(contactList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        checkContactPermission();

        btnSync.setOnClickListener(v -> syncContacts());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                String kw = s.toString().trim();
                if (kw.isEmpty()) loadLocalContacts();
                else searchRemote(kw);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ── Permissions ──────────────────────────────────────────────────────────

    private void checkContactPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadLocalContacts();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS}, PERMISSION_READ_CONTACTS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms, @NonNull int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        if (req == PERMISSION_READ_CONTACTS && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            loadLocalContacts();
        } else {
            Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Lecture des contacts du téléphone ────────────────────────────────────

    private void loadLocalContacts() {
        contactList.clear();
        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                }, null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name  = cursor.getString(0);
                String phone = cursor.getString(1);
                contactList.add(new Contact(name, phone));
            }
            cursor.close();
        }
        adapter.updateList(contactList);
    }

    // ── Synchronisation vers le serveur ──────────────────────────────────────

    private void syncContacts() {
        if (contactList.isEmpty()) {
            Toast.makeText(this, "Aucun contact à synchroniser", Toast.LENGTH_SHORT).show();
            return;
        }
        btnSync.setEnabled(false);
        final int[] sent = {0};

        for (Contact c : contactList) {
            RetrofitClient.getInstance().getApiService()
                    .insertContact(c)
                    .enqueue(new Callback<ApiResponse>() {
                        @Override public void onResponse(Call<ApiResponse> call, Response<ApiResponse> r) {
                            sent[0]++;
                            if (sent[0] == contactList.size()) {
                                runOnUiThread(() -> {
                                    btnSync.setEnabled(true);
                                    Toast.makeText(MainActivity.this,
                                            sent[0] + " contacts synchronisés ✓",
                                            Toast.LENGTH_SHORT).show();
                                });
                            }
                        }
                        @Override public void onFailure(Call<ApiResponse> call, Throwable t) {
                            sent[0]++;
                            if (sent[0] == contactList.size()) {
                                runOnUiThread(() -> {
                                    btnSync.setEnabled(true);
                                    Toast.makeText(MainActivity.this,
                                            "Erreur réseau : " + t.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                });
                            }
                        }
                    });
        }
    }

    // ── Recherche distante ───────────────────────────────────────────────────

    private void searchRemote(String keyword) {
        RetrofitClient.getInstance().getApiService()
                .searchContacts(keyword)
                .enqueue(new Callback<List<Contact>>() {
                    @Override public void onResponse(Call<List<Contact>> call, Response<List<Contact>> r) {
                        if (r.isSuccessful() && r.body() != null) {
                            adapter.updateList(r.body());
                        }
                    }
                    @Override public void onFailure(Call<List<Contact>> call, Throwable t) {
                        Toast.makeText(MainActivity.this, "Erreur recherche", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
