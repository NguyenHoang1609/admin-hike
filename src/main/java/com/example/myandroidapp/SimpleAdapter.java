package com.example.myandroidapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class SimpleAdapter extends RecyclerView.Adapter<SimpleAdapter.VH> {
    public interface OnItemAction { void onAction(int position); }

    private final List<Map<String, Object>> data;
    private final Function<Map<String, Object>, String> titleMapper;
    private final BiConsumer<Map<String, Object>, VH> bindDetails;
    private OnItemAction onEditClick = null;
    private OnItemAction onDeleteClick = null;

    public SimpleAdapter(List<Map<String, Object>> data,
                         Function<Map<String, Object>, String> titleMapper) {
        this.data = data;
        this.titleMapper = titleMapper;
        this.bindDetails = null;
    }

    public SimpleAdapter(List<Map<String, Object>> data,
                         Function<Map<String, Object>, String> titleMapper,
                         BiConsumer<Map<String, Object>, VH> bindDetails) {
        this.data = data;
        this.titleMapper = titleMapper;
        this.bindDetails = bindDetails;
    }

    public void setOnEditClick(OnItemAction onEditClick) { this.onEditClick = onEditClick; }
    public void setOnDeleteClick(OnItemAction onDeleteClick) { this.onDeleteClick = onDeleteClick; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Map<String, Object> item = data.get(position);
        holder.tvTitle.setText(titleMapper.apply(item));
        if (bindDetails != null) {
            bindDetails.accept(item, holder);
        }
        holder.btnEdit.setOnClickListener(v -> { if (onEditClick != null) onEditClick.onAction(holder.getBindingAdapterPosition()); });
        holder.btnDelete.setOnClickListener(v -> { if (onDeleteClick != null) onDeleteClick.onAction(holder.getBindingAdapterPosition()); });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvDetails;
        final Button btnEdit;
        final Button btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}



