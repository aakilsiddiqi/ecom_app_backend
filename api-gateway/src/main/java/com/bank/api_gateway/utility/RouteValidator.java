package com.bank.api_gateway.utility;

import java.util.List;

public class RouteValidator {
    public static final List<String> adminOnlyApis = List.of(
            "/api/product/add",
            "/api/product/delete",
            "/orders/test"
    );


    public static boolean isAdminApi(String path) {
        return adminOnlyApis.stream().anyMatch(path::startsWith);
    }

}
