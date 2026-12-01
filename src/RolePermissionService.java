package kz.platonus.security;

import kz.platonus.model.UserRole;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Central role-based access policy (RBAC). This class evaluates permissions;
 * it does not authenticate users or replace a login/session mechanism.
 */
public class RolePermissionService {
    private final Map<UserRole, Set<SystemPermission>> permissions;

    public RolePermissionService() {
        Map<UserRole, Set<SystemPermission>> map = new EnumMap<>(UserRole.class);
        map.put(UserRole.STUDENT, EnumSet.of(
                SystemPermission.VIEW_OWN_RECORDS));
        map.put(UserRole.TEACHER, EnumSet.of(
                SystemPermission.VIEW_LESSONS,
                SystemPermission.MANAGE_ATTENDANCE,
                SystemPermission.MANAGE_GRADES,
                SystemPermission.EXPORT_REPORTS));
        map.put(UserRole.ADMIN, EnumSet.allOf(SystemPermission.class));
        map.put(UserRole.DEAN_OFFICE_STAFF, EnumSet.of(
                SystemPermission.VIEW_STUDENT_RECORDS,
                SystemPermission.VIEW_STATISTICS,
                SystemPermission.EXPORT_REPORTS));
        map.put(UserRole.DEPARTMENT_HEAD, EnumSet.of(
                SystemPermission.VIEW_TEACHER_RECORDS,
                SystemPermission.VIEW_LESSONS,
                SystemPermission.MANAGE_LESSONS,
                SystemPermission.VIEW_STATISTICS,
                SystemPermission.EXPORT_REPORTS));
        map.put(UserRole.IT_ADMINISTRATOR, EnumSet.of(
                SystemPermission.MANAGE_DATABASE,
                SystemPermission.VIEW_SYSTEM_STATUS));
        this.permissions = Collections.unmodifiableMap(map);
    }

    public boolean hasPermission(UserRole role, SystemPermission permission) {
        if (role == null || permission == null) {
            return false;
        }
        return permissions.getOrDefault(role, Collections.emptySet())
                .contains(permission);
    }

    public void requirePermission(UserRole role, SystemPermission permission) {
        if (!hasPermission(role, permission)) {
            throw new SecurityException("Access denied: " + role
                    + " cannot perform " + permission);
        }
    }

    public Set<SystemPermission> getPermissions(UserRole role) {
        if (role == null) {
            return Collections.emptySet();
        }
        Set<SystemPermission> result = permissions.get(role);
        return result == null ? Collections.emptySet() : result;
    }
}
