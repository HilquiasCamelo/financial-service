package com.barberflow.financial.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ResourceAccess {
  public Principal current() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (!(authentication instanceof JwtAuthenticationToken jwt) || !authentication.isAuthenticated())
      throw new AccessDeniedException("Authenticated JWT required");
    try {
      var roles = authentication.getAuthorities().stream().map(Object::toString)
        .filter(value -> value.startsWith("ROLE_")).map(value -> value.substring(5)).collect(Collectors.toUnmodifiableSet());
      return new Principal(UUID.fromString(jwt.getToken().getSubject()), jwt.getToken().getClaimAsString("tenant_id"), roles);
    } catch (RuntimeException exception) { throw new AccessDeniedException("Invalid authenticated identity", exception); }
  }
  public record Principal(UUID userId, String tenantId, Set<String> roles) {
    public boolean systemAdmin() { return roles.contains("SYSTEM_ADMIN"); }
    public boolean tenantAdmin() { return roles.contains("TENANT_ADMIN"); }
    public boolean sameTenant(String resourceTenantId) { return tenantId != null && tenantId.equals(resourceTenantId); }
    public boolean canManage(String resourceTenantId) { return systemAdmin() || (tenantAdmin() && sameTenant(resourceTenantId)); }
    public String requiredTenant() {
      if (tenantId == null || tenantId.isBlank()) throw new AccessDeniedException("Tenant assignment required");
      return tenantId;
    }
  }
}
