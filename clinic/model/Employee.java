package clinic.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Employee extends Person {
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;

    /** passwordHash لازم يكون ناتج Employee.hash(كلمة المرور). */
    public Employee(String name, String phone, String username, String passwordHash, Role role) {
        super(name, phone);
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < d.length; i++) {
                int v = d[i] & 0xff;
                if (v < 16) sb.append('0');
                sb.append(Integer.toHexString(v));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public boolean verifyPassword(String input) {
        return active && input != null && passwordHash != null && passwordHash.equals(hash(input));
    }

    /** المدير: كل حاجة. الاستقبال: المسموح بالاسم بس، وأي حاجة تانية مرفوضة. */
    public boolean canDo(Action action) {
        if (!active || role == null || action == null) return false;
        if (role == Role.OWNER) return true;
        switch (action) {
            case MANAGE_PATIENTS:
            case SEARCH_PATIENTS:
            case BOOK_APPOINTMENT:
            case CANCEL_APPOINTMENT:
            case RESCHEDULE_APPOINTMENT:
            case CHECK_IN_PATIENT:
            case MANAGE_QUEUE:
            case MANAGE_WAITING_LIST:
            case RECORD_PAYMENT:
            case RECORD_REFUND:
                return true;
            default:
                return false;
        }
    }
}
