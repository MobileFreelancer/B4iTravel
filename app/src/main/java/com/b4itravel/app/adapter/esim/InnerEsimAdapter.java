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
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.b4itravel.app.R;
import com.b4itravel.app.activity.esim.EsimDetailActivity;
import com.b4itravel.app.activity.esim.EsimUsageActivity;
import com.b4itravel.app.activity.esim.TopUpDetailActivity;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

import java.util.ArrayList;
import java.util.List;

public class InnerEsimAdapter extends RecyclerView.Adapter<InnerEsimAdapter.EsimViewHolder> {

    private List<EsimModel> esims = new ArrayList<>();
    private final Activity activity;

    public InnerEsimAdapter(Activity activity) {
        this.activity = activity;
    }

    public void setEsims(List<EsimModel> esims) {
        this.esims = esims != null ? esims : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EsimViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_esim_card, parent, false);
        return new EsimViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EsimViewHolder holder, int position) {
        EsimModel esim = esims.get(position);

        int secondColor = Color.parseColor(((BaseActivity) activity).getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        holder.tvSimTitle.setText(activity.getString(R.string.sim_title_format, position + 1));
        holder.tvPackageName.setText(esim.packageName);

        if (esim.getDisplayIccid() != null && !esim.getDisplayIccid().isEmpty()) {
            holder.tvIccid.setVisibility(View.VISIBLE);
            holder.tvIccid.setText(esim.getDisplayIccid());
            holder.tvIccid.setTextColor(secondColor);
        } else {
            holder.tvIccid.setVisibility(View.GONE);
        }

        if (esim.dataAllowance != null && !esim.dataAllowance.isEmpty()) {
            holder.tvDataAllowance.setVisibility(View.VISIBLE);
            holder.tvDataAllowance.setText(activity.getString(R.string.data_label_format, esim.dataAllowance));
        } else {
            holder.tvDataAllowance.setVisibility(View.GONE);
        }

        if (esim.validity != null && !esim.validity.isEmpty()) {
            holder.tvValidity.setVisibility(View.VISIBLE);
            holder.tvValidity.setText(activity.getString(R.string.validity_label_format, esim.validity));
        } else {
            holder.tvValidity.setVisibility(View.GONE);
        }

        if (esim.isTopUpEligible) {
            holder.tvStatusBadge.setText(activity.getString(R.string.ready));
            holder.tvStatusBadge.setBackgroundColor(ContextCompat.getColor(activity, R.color.green));
            holder.btnCheckBalance.setVisibility(View.VISIBLE);
        } else {
            holder.tvStatusBadge.setText(activity.getString(R.string.details_not_available_yet));
            holder.tvStatusBadge.setBackgroundColor(ContextCompat.getColor(activity, R.color.gray_dark));
            holder.btnCheckBalance.setVisibility(View.GONE);
        }

        // Tint Action Buttons
        if (holder.btnCheckBalance.getBackground() != null) {
            Drawable wrappedDrawable = DrawableCompat.wrap(holder.btnCheckBalance.getBackground().mutate());
            DrawableCompat.setTint(wrappedDrawable, secondColor);
            holder.btnCheckBalance.setBackground(wrappedDrawable);
        }
        if (holder.btnViewDetails.getBackground() != null) {
            Drawable wrappedDrawable = DrawableCompat.wrap(holder.btnViewDetails.getBackground().mutate());
            DrawableCompat.setTint(wrappedDrawable, secondColor);
            holder.btnViewDetails.setBackground(wrappedDrawable);
        }
        if (holder.btnTopUp.getBackground() != null) {
            Drawable wrappedDrawable = DrawableCompat.wrap(holder.btnTopUp.getBackground().mutate());
            DrawableCompat.setTint(wrappedDrawable, secondColor);
            holder.btnTopUp.setBackground(wrappedDrawable);
        }

        // Check Balance Click
        holder.btnCheckBalance.setOnClickListener(v -> {
            Intent intent = new Intent(activity, EsimUsageActivity.class);
            intent.putExtra("iccid", esim.iccid);
            activity.startActivity(intent);
        });

        // View Details Click
        holder.btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(activity, EsimDetailActivity.class);
            intent.putExtra("esim", esim);
            intent.putExtra("iccid", esim.iccid);
            activity.startActivity(intent);
        });

        // Top Up Click
        if (esim.isTopUpEligible) {
            holder.btnTopUp.setVisibility(View.VISIBLE);
            holder.btnTopUp.setOnClickListener(v -> {
                Intent intent = new Intent(activity, TopUpDetailActivity.class);
                intent.putExtra("iccid", esim.iccid);
                intent.putExtra("esim", esim);
                activity.startActivity(intent);
            });
        } else {
            holder.btnTopUp.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return esims.size();
    }

    static class EsimViewHolder extends RecyclerView.ViewHolder {
        TextView tvSimTitle, tvStatusBadge, tvPackageName, tvIccid, tvDataAllowance, tvValidity;
        TextView btnCheckBalance, btnViewDetails, btnTopUp;

        public EsimViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSimTitle = itemView.findViewById(R.id.tvSimTitle);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvPackageName = itemView.findViewById(R.id.tvPackageName);
            tvIccid = itemView.findViewById(R.id.tvIccid);
            tvDataAllowance = itemView.findViewById(R.id.tvDataAllowance);
            tvValidity = itemView.findViewById(R.id.tvValidity);
            btnCheckBalance = itemView.findViewById(R.id.btnCheckBalance);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            btnTopUp = itemView.findViewById(R.id.btnTopUp);
        }
    }
}
