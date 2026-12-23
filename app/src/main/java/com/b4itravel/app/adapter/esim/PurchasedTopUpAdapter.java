package com.b4itravel.app.adapter.esim;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.b4itravel.app.R;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

import java.util.ArrayList;
import java.util.List;

public class PurchasedTopUpAdapter extends RecyclerView.Adapter<PurchasedTopUpAdapter.PurchasedViewHolder> {

    private List<PurchasedTopUpModel> items = new ArrayList<>();
    private final Activity activity;

    public PurchasedTopUpAdapter(Activity activity) {
        this.activity = activity;
    }

    public void setItems(List<PurchasedTopUpModel> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PurchasedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_purchased_topup, parent, false);
        return new PurchasedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PurchasedViewHolder holder, int position) {
        PurchasedTopUpModel item = items.get(position);

        int secondColor = Color.parseColor(((BaseActivity) activity).getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        holder.tvPurchasedPackageName.setText(item.packageName);
        holder.tvPurchasedStatus.setText(item.status);
        holder.tvPurchasedDate.setText(activity.getString(R.string.purchased_date_format, item.purchaseDate));
        holder.tvPurchasedOrderNo.setText(activity.getString(R.string.purchased_order_format, item.orderNumber));

        if ("Completed".equalsIgnoreCase(item.status) || "Active".equalsIgnoreCase(item.status)) {
            holder.tvPurchasedStatus.setBackgroundColor(ContextCompat.getColor(activity, R.color.green));
        } else if ("Provisioning".equalsIgnoreCase(item.status) || "Pending".equalsIgnoreCase(item.status)) {
            holder.tvPurchasedStatus.setBackgroundColor(ContextCompat.getColor(activity, R.color.yello));
        } else if ("Failed".equalsIgnoreCase(item.status)) {
            holder.tvPurchasedStatus.setBackgroundColor(ContextCompat.getColor(activity, R.color.red));
        } else {
            holder.tvPurchasedStatus.setBackgroundColor(secondColor);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PurchasedViewHolder extends RecyclerView.ViewHolder {
        TextView tvPurchasedPackageName, tvPurchasedStatus, tvPurchasedDate, tvPurchasedOrderNo;

        public PurchasedViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPurchasedPackageName = itemView.findViewById(R.id.tvPurchasedPackageName);
            tvPurchasedStatus = itemView.findViewById(R.id.tvPurchasedStatus);
            tvPurchasedDate = itemView.findViewById(R.id.tvPurchasedDate);
            tvPurchasedOrderNo = itemView.findViewById(R.id.tvPurchasedOrderNo);
        }
    }
}
