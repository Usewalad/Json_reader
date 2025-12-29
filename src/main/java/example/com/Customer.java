package example.com;

public class Customer {
    private String name;
    private String last_name;
    private String email;
    private String phone;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLast_name() { return last_name; }
    public void setLast_name(String last_name) { this.last_name = last_name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // Helpful for ID generation: combine all fields
    public String getAllData() {
        return name + last_name + email + phone;
    }
}