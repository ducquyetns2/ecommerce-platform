package com.ducquyet.ecommerce_platform.modules.auth.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PermissionCode {
    USER_READ("user.read", "View users"),
    USER_STATUS_UPDATE("user.status.update", "Lock or unlock users"),
    ROLE_READ("role.read", "View roles and permissions"),
    ROLE_ASSIGN("role.assign", "Assign roles"),
    ROLE_REVOKE("role.revoke", "Revoke roles"),
    PROFILE_READ("profile.read", "View own profile"),
    PROFILE_UPDATE("profile.update", "Update own profile"),
    ORDER_CREATE("order.create", "Create an order"),
    ORDER_READ_OWN("order.read.own", "View own orders"),
    ORDER_READ_ALL("order.read.all", "View all orders"),
    ORDER_STATUS_UPDATE("order.status.update", "Update order status"),
    ORDER_REFUND("order.refund", "Refund an order"),
    PRODUCT_READ("product.read", "View products"),
    PRODUCT_UPDATE("product.update", "Create or update products");

    private final String code;
    private final String description;
}
