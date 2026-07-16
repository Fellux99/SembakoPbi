package model;

import java.util.Date;

public class Transaksi {
    private int id;
    private Date tanggal;
    private double total;
    private String namaPembeli;

    public Transaksi() {}

    public Transaksi(int id, Date tanggal, double total, String namaPembeli) {
        this.id = id;
        this.tanggal = tanggal;
        this.total = total;
        this.namaPembeli = namaPembeli;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getNamaPembeli() { return namaPembeli; }
    public void setNamaPembeli(String namaPembeli) { this.namaPembeli = namaPembeli; }
}