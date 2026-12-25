package com.b4itravel.app.adapter.esim;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.b4itravel.app.R;
import com.b4itravel.app.activity.esim.TopUpDetailActivity;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TopUpPackageAdapter extends RecyclerView.Adapter<TopUpPackageAdapter.TopUpViewHolder> {

    private List<TopUpPackageModel> packages = new ArrayList<>();
    private final Activity activity;
    private final String targetIccid;

    public TopUpPackageAdapter(Activity activity, String targetIccid) {
        this.activity = activity;
        this.targetIccid = targetIccid;
    }

    public void setPackages(List<TopUpPackageModel> packages) {
        this.packages = packages != null ? packages : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TopUpViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_topup_package, parent, false);
        return new TopUpViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopUpViewHolder holder, int position) {
        TopUpPackageModel pkg = packages.get(position);

        int secondColor = Color.parseColor(((BaseActivity) activity).getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        holder.tvTopUpData.setText(pkg.dataAllowance != null ? pkg.dataAllowance : "N/A");
        holder.tvTopUpValidity.setText(pkg.validity != null ? pkg.validity : "N/A");
        holder.tvTopUpVoice.setText(pkg.voice != null ? pkg.voice : "N/A");
        holder.tvTopUpText.setText(pkg.text != null ? pkg.text : "N/A");
        holder.tvTopUpPrice.setText(formatPrice(pkg));

        if (holder.btnBuyNow.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(holder.btnBuyNow.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            holder.btnBuyNow.setBackground(wrapped);
        }

        holder.btnBuyNow.setOnClickListener(v -> {
            Intent intent = new Intent(activity, TopUpDetailActivity.class);
            intent.putExtra("package", pkg);
            intent.putExtra("iccid", targetIccid);
            activity.startActivity(intent);
        });
    }

    private String formatPrice(TopUpPackageModel pkg) {
        String price = pkg.price != null ? pkg.price.trim() : "";
        String currency = pkg.currency != null ? pkg.currency.trim() : "";
        if (price.startsWith("$")) {
            return price;
        }
        try {
            double amount = Double.parseDouble(price.replaceAll("[^0-9.]", ""));
            String formatted = String.format(Locale.US, "%.2f", amount);
            if (currency.isEmpty() || "USD".equalsIgnoreCase(currency) || "$".equals(currency)) {
                return "$" + formatted;
            }
            return formatted + " " + currency;
        } catch (Exception e) {
            return price;
        }
    }

    @Override
    public int getItemCount() {
        return packages.size();
    }

    static class TopUpViewHolder extends RecyclerView.ViewHolder {
        View vTopAccentBar;
        TextView tvTopUpData, tvTopUpValidity, tvTopUpVoice, tvTopUpText, tvTopUpPrice;
        TextView btnBuyNow;

        public TopUpViewHolder(@NonNull View itemView) {
            super(itemView);
            vTopAccentBar = itemView.findViewById(R.id.vTopAccentBar);
            tvTopUpData = itemView.findViewById(R.id.tvTopUpData);
            tvTopUpValidity = itemView.findViewById(R.id.tvTopUpValidity);
            tvTopUpVoice = itemView.findViewById(R.id.tvTopUpVoice);
            tvTopUpText = itemView.findViewById(R.id.tvTopUpText);
            tvTopUpPrice = itemView.findViewById(R.id.tvTopUpPrice);
            btnBuyNow = itemView.findViewById(R.id.btnBuyNow);
        }
    }
}
