package com.b4itravel.app.activity.esim;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.core.graphics.drawable.DrawableCompat;

import com.b4itravel.app.R;
import com.b4itravel.app.activity.CartActivity;
import com.b4itravel.app.databinding.ActivityTopupDetailBinding;
import com.b4itravel.app.helper.DatabaseHelper;
import com.b4itravel.app.model.Cart;
import com.b4itravel.app.model.CategoryList;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.repository.esim.TopUpRepository;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class TopUpDetailActivity extends BaseActivity {

    private ActivityTopupDetailBinding binding;
    private TopUpRepository topUpRepository;
    private TopUpPackageModel packageModel;
    private EsimModel esimModel;
    private String iccid = "";
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopupDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        topUpRepository = EsimRepositoryProvider.getTopUpRepository();

        if (getIntent().hasExtra("package")) {
            packageModel = (TopUpPackageModel) getIntent().getSerializableExtra("package");
        }
        if (getIntent().hasExtra("esim")) {
            esimModel = (EsimModel) getIntent().getSerializableExtra("esim");
        }
        if (getIntent().hasExtra("iccid")) {
            iccid = getIntent().getStringExtra("iccid");
        }

        if (packageModel == null) {
            packageModel = new TopUpPackageModel("topup_102", 802, "Top up: 2 GB – 15 days", "2 GB", "15 days", "N/A", "N/A", "$7.00", "$", true);
        }

        if (iccid == null || iccid.isEmpty()) {
            iccid = esimModel != null ? esimModel.iccid : "89852350925012399483";
        }

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(packageModel.packageName != null ? packageModel.packageName : getString(R.string.top_up));
        showBackButton();

        displayProductDetails();

        binding.btnAddToCart.setOnClickListener(v -> addTopUpToCart());
    }

    private void displayProductDetails() {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        binding.tvTargetIccid.setText(iccid);
        binding.tvTargetIccid.setTextColor(secondColor);

        binding.ivProductGraphic.setColorFilter(secondColor);

        binding.tvProductTitle.setText(packageModel.packageName);

        binding.tvProductPrice.setText(displayPrice());
        binding.tvProductPrice.setTextColor(secondColor);

        binding.tvSummaryData.setText(packageModel.dataAllowance);
        binding.tvSummaryValidity.setText(packageModel.validity);

        updateTotalAmount();
        binding.tvSummaryTotal.setTextColor(secondColor);

        if (binding.btnAddToCart.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnAddToCart.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnAddToCart.setBackground(wrapped);
        }
    }

    private String displayPrice() {
        String price = packageModel.price != null ? packageModel.price : "";
        String currency = packageModel.currency != null ? packageModel.currency : "";
        if (!currency.isEmpty() && !price.contains(currency) && !price.startsWith("$")) {
            return price + " " + currency;
        }
        return price;
    }

    private void updateTotalAmount() {
        binding.tvSummaryTotal.setText(displayTotalPrice());
    }

    private String displayTotalPrice() {
        double unitPrice = parsePrice(packageModel.price);
        double total = unitPrice * quantity;
        String formatted = String.format(Locale.US, "%.2f", total);
        String original = displayPrice();
        if (original.startsWith("$")) {
            return "$" + formatted;
        }
        String currency = packageModel.currency != null ? packageModel.currency : "";
        if (!currency.isEmpty() && !"$".equals(currency)) {
            return formatted + " " + currency;
        }
        return formatted;
    }

    private double parsePrice(String price) {
        if (price == null || price.trim().isEmpty()) return 0;
        String numeric = price.replaceAll("[^0-9.]", "");
        if (numeric.isEmpty()) return 0;
        try {
            return Double.parseDouble(numeric);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void addTopUpToCart() {
        showProgress("");
        final String rawPrice = packageModel.price != null ? packageModel.price.replace("$", "").trim() : "";
        String selectedCurrency = packageModel.currency != null ? packageModel.currency : "";
        if ("$".equals(selectedCurrency) || selectedCurrency.isEmpty()) selectedCurrency = "USD";
        final String currency = selectedCurrency;
        topUpRepository.prepareTopUpCart(iccid, packageModel.productId, packageModel.packageId, rawPrice, currency, new TopUpRepository.Callback<String>() {
            @Override
            public void onSuccess(String response) {
                dismissProgress();
                try {
                    JSONObject obj = new JSONObject(response);
                    JSONObject checkout = obj.optJSONObject("checkout");
                    if (checkout == null) {
                        Toast.makeText(TopUpDetailActivity.this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    JSONObject body = checkout.optJSONObject("body");
                    JSONArray cartItems = body != null ? body.optJSONArray("cart_items") : null;
                    if (cartItems == null || cartItems.length() == 0) {
                        Toast.makeText(TopUpDetailActivity.this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    JSONObject firstItem = cartItems.getJSONObject(0);
                    String productId = firstItem.optString("product_id");
                    JSONObject cartItemData = firstItem.optJSONObject("cart_item_data");

                    JSONObject offer = obj.optJSONObject("offer");
                    String name = offer != null ? offer.optString("name", packageModel.packageName) : packageModel.packageName;
                    String price = offer != null ? offer.optString("price", rawPrice) : rawPrice;
                    String offerCurrency = offer != null ? offer.optString("currency", currency) : currency;

                    CategoryList product = new CategoryList();
                    product.id = Integer.parseInt(productId);
                    product.name = name;
                    product.price = price;
                    product.priceHtml = price + " " + offerCurrency;
                    product.type = "simple";
                    product.inStock = true;
                    product.averageRating = "";
                    product.appthumbnail = "";

                    Cart cart = new Cart();
                    cart.setQuantity(quantity);
                    cart.setVariation(cartItemData != null ? cartItemData.toString() : "{}");
                    cart.setProduct(new Gson().toJson(product));
                    cart.setVariationid(0);
                    cart.setProductid(productId);
                    cart.setBuyNow(0);
                    cart.setManageStock(false);

                    new DatabaseHelper(TopUpDetailActivity.this).addToCart(cart);
                    Toast.makeText(TopUpDetailActivity.this, getString(R.string.item_added_to_your_cart), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(TopUpDetailActivity.this, CartActivity.class);
                    intent.putExtra("buynow", 0);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(TopUpDetailActivity.this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                dismissProgress();
                Toast.makeText(TopUpDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
