package com.b4itravel.app.utils;

import com.b4itravel.app.model.CategoryList;

import java.util.ArrayList;
import java.util.List;

public class TopUpVisibilityFilter {

    /**
     * Checks if a given product is a top-up product that must be hidden from general catalog.
     */
    public static boolean isTopUpProduct(CategoryList product) {
        if (product == null) return false;

        if (product.name != null && product.name.toLowerCase().contains("top up")) {
            return true;
        }

        if (product.categories != null) {
            for (CategoryList.Category cat : product.categories) {
                if (cat.name != null && (cat.name.equalsIgnoreCase("Topup") || cat.name.equalsIgnoreCase("Top Up") || cat.name.equalsIgnoreCase("eSIM Topup"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Filters out top-up products from general product listing.
     */
    public static List<CategoryList> filterOutTopUpProducts(List<CategoryList> products) {
        if (products == null) return new ArrayList<>();

        List<CategoryList> filtered = new ArrayList<>();
        for (CategoryList product : products) {
            if (!isTopUpProduct(product)) {
                filtered.add(product);
            }
        }
        return filtered;
    }
}
