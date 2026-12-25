package com.b4itravel.app.activity.esim;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.b4itravel.app.R;
import com.b4itravel.app.activity.LogInActivity;
import com.b4itravel.app.adapter.esim.OrderEsimAdapter;
import com.b4itravel.app.databinding.ActivityMyEsimsBinding;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.repository.esim.EsimRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.RequestParamUtils;

import java.util.List;

public class MyEsimsActivity extends BaseActivity {

    private ActivityMyEsimsBinding binding;
    private OrderEsimAdapter adapter;
    private EsimRepository repository;
    private String customerId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyEsimsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(getString(R.string.my_esims));
        showBackButton();

        repository = EsimRepositoryProvider.getEsimRepository();
        customerId = getPreferences().getString(RequestParamUtils.ID, "");

        // Section 6: Authentication & Guest check
        String authKey = getPreferences().getString(RequestParamUtils.AUTH_KEY, "");
        if (customerId == null || customerId.isEmpty() || authKey == null || authKey.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_login_to_view_esims), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LogInActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setupRecyclerView();

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadMyEsims);

        loadMyEsims();
    }

    private void setupRecyclerView() {
        adapter = new OrderEsimAdapter(this);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(adapter);
    }

    private void loadMyEsims() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.llEmptyState.setVisibility(View.GONE);

        repository.getMyEsims(customerId, new EsimRepository.Callback<List<EsimModel>>() {
            @Override
            public void onSuccess(List<EsimModel> result) {
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefreshLayout.setRefreshing(false);

                if (result == null || result.isEmpty()) {
                    binding.llEmptyState.setVisibility(View.VISIBLE);
                    binding.rvOrders.setVisibility(View.GONE);
                } else {
                    binding.llEmptyState.setVisibility(View.GONE);
                    binding.rvOrders.setVisibility(View.VISIBLE);
                    adapter.setEsimList(result);
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefreshLayout.setRefreshing(false);
                binding.llEmptyState.setVisibility(View.VISIBLE);
                Toast.makeText(MyEsimsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                if ("b4i_auth_required".equals(errorCode)) {
                    startActivity(new Intent(MyEsimsActivity.this, LogInActivity.class));
                    finish();
                }
            }
        });
    }
}
