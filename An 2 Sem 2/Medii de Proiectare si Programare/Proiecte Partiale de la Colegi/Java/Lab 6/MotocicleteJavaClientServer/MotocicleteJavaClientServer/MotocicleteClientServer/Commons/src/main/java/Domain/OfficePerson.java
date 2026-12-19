package Domain;

public class OfficePerson extends Entity<Long>{

    private String username;
    private String password;


    public OfficePerson(Long id, String username, String password) {
        super(id);
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "OfficePerson{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
