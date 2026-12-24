public class Kartu {
    private int id;
    private String namaKartu;
    private int harga;
    private int stok;

    public Kartu(int id, String namaKartu, int harga, int stok) {
        this.id = id;
        this.namaKartu = namaKartu;
        this.harga = harga;
        this.stok = stok;
    }

    public Kartu(String namaKartu, int harga, int stok) {
        this.namaKartu = namaKartu;
        this.harga = harga;
        this.stok = stok;
    }

    public int getId() { return id; }
    public String getNamaKartu() { return namaKartu; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
}