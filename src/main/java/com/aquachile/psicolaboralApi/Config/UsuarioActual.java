package com.aquachile.psicolaboralApi.Config;

import org.springframework.security.oauth2.jwt.Jwt;

public final class UsuarioActual {
    public static Integer id(Jwt jwt) { return Integer.valueOf(jwt.getClaimAsString("uid")); }
    public static boolean esEvaluador(Jwt jwt) { return "EVALUADOR".equals(jwt.getClaimAsString("rol")); }
    private UsuarioActual() {}
}