package kz.platonus.model;

/** Represents the responsibility area role in the university system. */
public class ITAdministrator extends User {
    private String responsibilityArea;

    public ITAdministrator(int id, String fullName, String email, String responsibilityArea) {
        super(id, fullName, email);
        if (responsibilityArea == null || responsibilityArea.isBlank()) {
            throw new IllegalArgumentException("Responsibility area cannot be empty");
        }
        this.responsibilityArea = responsibilityArea;
    }

    public String getResponsibilityArea() {
        return responsibilityArea;
    }

    public void setResponsibilityArea(String responsibilityArea) {
        if (responsibilityArea == null || responsibilityArea.isBlank()) {
            throw new IllegalArgumentException("Responsibility area cannot be empty");
        }
        this.responsibilityArea = responsibilityArea;
    }

    @Override
    public UserRole getRole() {
        return UserRole.IT_ADMINISTRATOR;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + ", Responsibility area: " + responsibilityArea;
    }
}
