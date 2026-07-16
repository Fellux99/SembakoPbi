package model;

public class Supplier {
    private int id;
    private String kodeSupplier, namaSupplier, alamat, telepon, email;

    public Supplier() {}
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getKodeSupplier() { return kodeSupplier; } public void setKodeSupplier(String k) { this.kodeSupplier=k; }
    public String getNamaSupplier() { return namaSupplier; } public void setNamaSupplier(String n) { this.namaSupplier=n; }
    public String getAlamat() { return alamat; } public void setAlamat(String a) { this.alamat=a; }
    public String getTelepon() { return telepon; } public void setTelepon(String t) { this.telepon=t; }
    public String getEmail() { return email; } public void setEmail(String e) { this.email=e; }
    @Override public String toString() { return namaSupplier; }
}