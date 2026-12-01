package kz.platonus;

import kz.platonus.model.UserRole;
import kz.platonus.security.RolePermissionService;
import kz.platonus.security.SystemPermission;

import java.util.Scanner;

/** Console demonstration of the six role permission policies. */
public class AuthorizationMenu {
    private final Scanner scanner;
    private final RolePermissionService access = new RolePermissionService();

    public AuthorizationMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        System.out.println("\n--- Role-based access control (RBAC) ---");
        UserRole[] roles = UserRole.values();
        for (int i = 0; i < roles.length; i++) {
            System.out.println((i + 1) + ". " + roles[i]);
        }
        System.out.print("Choose role: ");
        int selected;
        try {
            selected = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException ex) {
            System.out.println("Invalid role selection.");
            return;
        }
        if (selected < 0 || selected >= roles.length) {
            System.out.println("Invalid role selection.");
            return;
        }

        UserRole role = roles[selected];
        System.out.println("Permissions for " + role + ":");
        for (SystemPermission permission : access.getPermissions(role)) {
            System.out.println(" - " + permission);
        }
        System.out.println("\nAvailable permission checks:");
        SystemPermission[] actions = SystemPermission.values();
        for (int i = 0; i < actions.length; i++) {
            System.out.println((i + 1) + ". " + actions[i]);
        }
        System.out.print("Choose action to check: ");
        try {
            int actionIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (actionIndex < 0 || actionIndex >= actions.length) {
                System.out.println("Invalid action selection.");
                return;
            }
            SystemPermission action = actions[actionIndex];
            if (access.hasPermission(role, action)) {
                System.out.println("ACCESS GRANTED: " + role + " -> " + action);
            } else {
                System.out.println("ACCESS DENIED: " + role + " -> " + action);
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid action selection.");
        }
    }
}
