package com.example.demo.tenant;

public final class TenantContext {
    private static final ThreadLocal<String> TL = new ThreadLocal<>();
    private TenantContext() {}
    public static void set(String tenantId) { TL.set(tenantId); }
    public static String get() { return TL.get(); }
    public static void clear() { TL.remove(); }
}