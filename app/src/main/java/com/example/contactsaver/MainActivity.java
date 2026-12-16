package com.example.contactsaver;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText etField1, etField2;
    private Button btnSave, btnLoad;
    private ListView listView;

    private DatabaseReference databaseReference;
    private ArrayList<String> list;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("contacts");

        etField1 = findViewById(R.id.etField1);
        etField2 = findViewById(R.id.etField2);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        listView = findViewById(R.id.listView);

        list = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        btnSave.setOnClickListener(v -> saveRecord());
        btnLoad.setOnClickListener(v -> loadRecords());
    }

    private void saveRecord() {
        String val1 = etField1.getText().toString().trim();
        String val2 = etField2.getText().toString().trim();

        if (TextUtils.isEmpty(val1) || TextUtils.isEmpty(val2)) {
            Toast.makeText(this, "Error: Both fields must not be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = databaseReference.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Error generating record ID", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, String> contactData = new HashMap<>();
        contactData.put("field1", val1);
        contactData.put("field2", val2);

        databaseReference.child(id).setValue(contactData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
                    etField1.setText("");
                    etField2.setText("");
                    loadRecords(); // Automatically refresh list after saving
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to save record: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadRecords() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        String f1 = dataSnapshot.child("field1").getValue(String.class);
                        String f2 = dataSnapshot.child("field2").getValue(String.class);
                        if (f1 != null && f2 != null) {
                            list.add(f1 + " - " + f2);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if (list.isEmpty()) {
                        Toast.makeText(MainActivity.this, "No records found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    adapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "No records found in database.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load records: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
