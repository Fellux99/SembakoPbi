package model;

public class Barang {
    private int id, stok, stokMinimum, kategoriId;
    private String kodeBarang, namaBarang, satuan, namaKategori;
    private double hargaBeli, hargaJual;

    public Barang() {}

    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getKodeBarang() { return kodeBarang; } public void setKodeBarang(String k) { this.kodeBarang=k; }
    public String getNamaBarang() { return namaBarang; } public void setNamaBarang(String n) { this.namaBarang=n; }
    public int getKategoriId() { return kategoriId; } public void setKategoriId(int k) { this.kategoriId=k; }
    public String getNamaKategori() { return namaKategori; } public void setNamaKategori(String n) { this.namaKategori=n; }
    public String getSatuan() { return satuan; } public void setSatuan(String s) { this.satuan=s; }
    public double getHargaBeli() { return hargaBeli; } public void setHargaBeli(double h) { this.hargaBeli=h; }
    public double getHargaJual() { return hargaJual; } public void setHargaJual(double h) { this.hargaJual=h; }
    public int getStok() { return stok; } public void setStok(int s) { this.stok=s; }
    public int getStokMinimum() { return stokMinimum; } public void setStokMinimum(int s) { this.stokMinimum=s; }

    @Override public String toString() { return namaBarang; }
}