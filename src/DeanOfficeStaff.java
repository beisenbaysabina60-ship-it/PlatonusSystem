package kz.platonus.model;

/** Represents the department role in the university system. */
public class DeanOfficeStaff extends User {
    private String department;

    public DeanOfficeStaff(int id, String fullName, String email, String department) {
        super(id, fullName, email);
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty");
        }
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty");
        }
        this.department = department;
    }

    @Override
    public UserRole getRole() {
        return UserRole.DEAN_OFFICE_STAFF;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + ", Department: " + department;
    }
}
