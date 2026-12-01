package kz.platonus.security;

import kz.platonus.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolePermissionServiceTest {
    private final RolePermissionService service = new RolePermissionService();

    @Test
    void allSixRolesAreDefined() {
        assertEquals(6, UserRole.values().length);
    }

    @Test
    void studentCanViewOwnRecordsButCannotManageGrades() {
        assertTrue(service.hasPermission(UserRole.STUDENT, SystemPermission.VIEW_OWN_RECORDS));
        assertFalse(service.hasPermission(UserRole.STUDENT, SystemPermission.MANAGE_GRADES));
    }

    @Test
    void teacherCanRecordAttendanceAndManageGrades() {
        assertTrue(service.hasPermission(UserRole.TEACHER, SystemPermission.MANAGE_ATTENDANCE));
        assertTrue(service.hasPermission(UserRole.TEACHER, SystemPermission.MANAGE_GRADES));
    }

    @Test
    void deanOfficeStaffCanViewAndExportReports() {
        assertTrue(service.hasPermission(UserRole.DEAN_OFFICE_STAFF, SystemPermission.VIEW_STATISTICS));
        assertTrue(service.hasPermission(UserRole.DEAN_OFFICE_STAFF, SystemPermission.EXPORT_REPORTS));
        assertFalse(service.hasPermission(UserRole.DEAN_OFFICE_STAFF, SystemPermission.MANAGE_DATABASE));
    }

    @Test
    void departmentHeadCanManageLessonsButNotDatabase() {
        assertTrue(service.hasPermission(UserRole.DEPARTMENT_HEAD, SystemPermission.MANAGE_LESSONS));
        assertFalse(service.hasPermission(UserRole.DEPARTMENT_HEAD, SystemPermission.MANAGE_DATABASE));
    }

    @Test
    void itAdministratorHasSystemPermissionsOnly() {
        assertTrue(service.hasPermission(UserRole.IT_ADMINISTRATOR, SystemPermission.MANAGE_DATABASE));
        assertTrue(service.hasPermission(UserRole.IT_ADMINISTRATOR, SystemPermission.VIEW_SYSTEM_STATUS));
        assertFalse(service.hasPermission(UserRole.IT_ADMINISTRATOR, SystemPermission.MANAGE_GRADES));
    }

    @Test
    void adminHasAllPermissions() {
        for (SystemPermission permission : SystemPermission.values()) {
            assertTrue(service.hasPermission(UserRole.ADMIN, permission));
        }
    }

    @Test
    void requirePermissionRejectsUnauthorizedAction() {
        assertThrows(SecurityException.class, () ->
                service.requirePermission(UserRole.STUDENT, SystemPermission.MANAGE_DATABASE));
    }
}
