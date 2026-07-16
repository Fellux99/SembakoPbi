package model;

public class User {
    private int id;
    private String username, password, namaLengkap, role;
    private boolean aktif;

    public User() {}
    public User(int id, String username, String namaLengkap, String role, boolean aktif) {
        this.id=id; this.username=username;
        this.namaLengkap=namaLengkap; this.role=role; this.aktif=aktif;
    }

    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getUsername() { return username; } public void setUsername(String u) { this.username=u; }
    public String getPassword() { return password; } public void setPassword(String p) { this.password=p; }
    public String getNamaLengkap() { return namaLengkap; } public void setNamaLengkap(String n) { this.namaLengkap=n; }
    public String getRole() { return role; } public void setRole(String r) { this.role=r; }
    public boolean isAktif() { return aktif; } public void setAktif(boolean a) { this.aktif=a; }
}