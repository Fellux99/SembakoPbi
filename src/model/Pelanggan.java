package model;

public class Pelanggan {
    private int id;
    private String kodePelanggan, namaPelanggan, alamat, telepon;

    public Pelanggan() {}
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getKodePelanggan() { return kodePelanggan; } public void setKodePelanggan(String k) { this.kodePelanggan=k; }
    public String getNamaPelanggan() { return namaPelanggan; } public void setNamaPelanggan(String n) { this.namaPelanggan=n; }
    public String getAlamat() { return alamat; } public void setAlamat(String a) { this.alamat=a; }
    public String getTelepon() { return telepon; } public void setTelepon(String t) { this.telepon=t; }
    @Override public String toString() { return namaPelanggan; }
}