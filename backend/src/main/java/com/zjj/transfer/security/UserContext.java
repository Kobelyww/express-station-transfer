package com.zjj.transfer.security;

import lombok.Data;

@Data
public class UserContext {
    private Long userId;
    private String username;
    private String role;
    private Long stationId;

    private static final ThreadLocal<UserContext> HOLDER = new ThreadLocal<>();

    public static void set(UserContext ctx) { HOLDER.set(ctx); }
    public static UserContext get() { return HOLDER.get(); }
    public static void clear() { HOLDER.remove(); }
}
