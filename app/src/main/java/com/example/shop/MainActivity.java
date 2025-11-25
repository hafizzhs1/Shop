package com.example.shop;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ShoppingAdapter.OnItemCheckedChanged {

    private EditText etNamaBarang, etJumlah, etHarga;
    private Button btnTambahItem, btnDeleteChecked;
    private TextView tvTotal;
    private RecyclerView rvList;

    private ArrayList<ShoppingItem> items;
    private ShoppingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNamaBarang = findViewById(R.id.et_nama_barang);
        etJumlah = findViewById(R.id.et_jumlah);
        etHarga = findViewById(R.id.et_harga);

        btnTambahItem = findViewById(R.id.btn_tambah_item);
        btnDeleteChecked = findViewById(R.id.btn_delete_checked); // ⬅ DITAMBAHKAN
        tvTotal = findViewById(R.id.tv_total_price);
        rvList = findViewById(R.id.rv_shopping_list);

        items = new ArrayList<>();
        adapter = new ShoppingAdapter(this, items, this);

        rvList.setLayoutManager(new LinearLayoutManager(this));
        rvList.setAdapter(adapter);

        updateTotal();

        btnTambahItem.setOnClickListener(v -> addItem());

        btnDeleteChecked.setOnClickListener(v -> {   // ⬅ FITUR HAPUS YANG DICENTANG
            adapter.deleteCheckedItems();
        });
    }

    private void addItem() {
        String name = etNamaBarang.getText().toString().trim();
        String qtyStr = etJumlah.getText().toString().trim();
        String priceStr = etHarga.getText().toString().trim();

        if (name.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi semua input.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int quantity = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);

            if (quantity <= 0 || price <= 0) {
                Toast.makeText(this, "Jumlah dan Harga harus positif.", Toast.LENGTH_SHORT).show();
                return;
            }

            ShoppingItem newItem = new ShoppingItem(name, quantity, price, false);
            items.add(0, newItem);

            adapter.notifyItemInserted(0);
            rvList.scrollToPosition(0);

            etNamaBarang.setText("");
            etJumlah.setText("");
            etHarga.setText("");

            updateTotal();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Jumlah dan Harga harus berupa angka.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDataChanged() {
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (ShoppingItem item : items) {
            if (!item.isChecked()) {
                total += item.getQuantity() * item.getPrice();
            }
        }
        tvTotal.setText(formatRupiah(total));
    }

    private String formatRupiah(double number) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        String formatted = format.format(number);
        return "Rp " + formatted.replaceAll("[Rp\\s]", "").trim();
    }
}
