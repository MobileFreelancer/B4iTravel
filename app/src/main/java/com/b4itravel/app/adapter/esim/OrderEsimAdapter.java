package com.b4itravel.app.adapter.esim;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.b4itravel.app.R;
import com.b4itravel.app.model.esim.EsimModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderEsimAdapter extends RecyclerView.Adapter<OrderEsimAdapter.OrderViewHolder> {

    private final Activity activity;
    private List<OrderGroup> orderGroups = new ArrayList<>();

    public static class OrderGroup {
        public String orderId;
        public String orderDate;
        public List<EsimModel> esims = new ArrayList<>();
        public boolean isExpanded = true;

        public OrderGroup(String orderId, String orderDate) {
            this.orderId = orderId;
            this.orderDate = orderDate;
        }
    }

    public OrderEsimAdapter(Activity activity) {
        this.activity = activity;
    }

    public void setEsimList(List<EsimModel> esims) {
        if (esims == null) esims = new ArrayList<>();

        Map<String, OrderGroup> map = new HashMap<>();
        List<OrderGroup> groups = new ArrayList<>();

        for (EsimModel esim : esims) {
            String key = esim.orderId != null ? esim.orderId : "Order";
            OrderGroup group = map.get(key);
            if (group == null) {
                group = new OrderGroup(key, esim.orderDate != null ? esim.orderDate : "");
                map.put(key, group);
                groups.add(group);
            }
            group.esims.add(esim);
        }

        this.orderGroups = groups;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_esim, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderGroup group = orderGroups.get(position);

        String title = activity.getString(R.string.order_title_format, group.orderId, group.orderDate);
        holder.tvOrderTitle.setText(title);

        holder.llEsimContainer.setVisibility(group.isExpanded ? View.VISIBLE : View.GONE);
        holder.ivExpandToggle.setRotation(group.isExpanded ? 180f : 0f);

        holder.llOrderHeader.setOnClickListener(v -> {
            group.isExpanded = !group.isExpanded;
            notifyItemChanged(position);
        });

        InnerEsimAdapter innerAdapter = new InnerEsimAdapter(activity);
        holder.rvEsims.setLayoutManager(new LinearLayoutManager(activity));
        holder.rvEsims.setAdapter(innerAdapter);
        innerAdapter.setEsims(group.esims);
    }

    @Override
    public int getItemCount() {
        return orderGroups.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        LinearLayout llOrderHeader, llEsimContainer;
        TextView tvOrderTitle;
        ImageView ivExpandToggle;
        RecyclerView rvEsims;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            llOrderHeader = itemView.findViewById(R.id.llOrderHeader);
            llEsimContainer = itemView.findViewById(R.id.llEsimContainer);
            tvOrderTitle = itemView.findViewById(R.id.tvOrderTitle);
            ivExpandToggle = itemView.findViewById(R.id.ivExpandToggle);
            rvEsims = itemView.findViewById(R.id.rvEsims);
        }
    }
}
