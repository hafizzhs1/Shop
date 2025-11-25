package com.example.shop;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Paint;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ViewHolder> {

    private final ArrayList<ShoppingItem> items;
    private final Context context;
    private final OnItemCheckedChanged listener;

    public interface OnItemCheckedChanged {
        void onDataChanged();
    }

    public ShoppingAdapter(Context context, ArrayList<ShoppingItem> items, OnItemCheckedChanged listener) {
        this.items = items;
        this.context = context;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        CheckBox cb;
        TextView tvName, tvQty, tvPrice;
        ImageView btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_item);
            cb = itemView.findViewById(R.id.cb_is_checked);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvQty = itemView.findViewById(R.id.tv_item_qty);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            btnEdit = itemView.findViewById(R.id.iv_edit);
            btnDelete = itemView.findViewById(R.id.iv_delete);
        }
    }

    @NonNull
    @Override
    public ShoppingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_row, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ShoppingAdapter.ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);

        double totalItemPrice = item.getQuantity() * item.getPrice();
        holder.tvName.setText(item.getName());
        holder.tvQty.setText("x " + item.getQuantity());
        holder.tvPrice.setText(formatRupiah(totalItemPrice));

        holder.cb.setOnCheckedChangeListener(null);
        holder.cb.setChecked(item.isChecked());

        if (item.isChecked()) {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.cardView.setAlpha(0.6f);
        } else {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.cardView.setAlpha(1.0f);
        }

        holder.cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            item.setChecked(isChecked);
            notifyItemChanged(pos);
            listener.onDataChanged();
        });

        holder.btnEdit.setOnClickListener(v -> showEditDialog(item, holder.getAdapterPosition()));

        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                items.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, items.size());
                listener.onDataChanged();
            }
        });
    }

    private void showEditDialog(ShoppingItem item, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Item");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 10, 30, 10);

        EditText etName = new EditText(context);
        etName.setHint("Nama");
        etName.setText(item.getName());
        layout.addView(etName);

        EditText etQty = new EditText(context);
        etQty.setHint("Qty");
        etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        etQty.setText(String.valueOf(item.getQuantity()));
        layout.addView(etQty);

        EditText etPrice = new EditText(context);
        etPrice.setHint("Harga Satuan");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etPrice.setText(String.valueOf(item.getPrice()));
        layout.addView(etPrice);

        builder.setView(layout);
        builder.setPositiveButton("Simpan", (dialog, which) -> {
            try {
                String newName = etName.getText().toString().trim();
                int newQty = Integer.parseInt(etQty.getText().toString().trim());
                double newPrice = Double.parseDouble(etPrice.getText().toString().trim());

                if (newName.isEmpty() || newQty <= 0 || newPrice <= 0) {
                    Toast.makeText(context, "Input tidak valid", Toast.LENGTH_SHORT).show();
                    return;
                }

                item.setName(newName);
                item.setQuantity(newQty);
                item.setPrice(newPrice);
                notifyItemChanged(position);
                listener.onDataChanged();
            } catch (NumberFormatException e) {
                Toast.makeText(context, "Masukkan angka yang benar", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private String formatRupiah(double number) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        String formatted = format.format(number);
        return "Rp " + formatted.replaceAll("[Rp\\s]", "").trim();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // FITUR HAPUS SEMUA YANG DICENTANG
    public void deleteCheckedItems() {
        items.removeIf(ShoppingItem::isChecked);
        notifyDataSetChanged();
        listener.onDataChanged();
    }

    // FITUR SELECT ALL / UNSELECT ALL (opsional)
    public void markAll(boolean check) {
        for (ShoppingItem it : items) {
            it.setChecked(check);
        }
        notifyDataSetChanged();
        listener.onDataChanged();
    }
}
