import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static ArrayList<Menu> menus = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static DecimalFormat df = new DecimalFormat("#,###");

    // Struktur untuk menyimpan item pemesanan
    static class OrderItem {
        Menu menu;
        int qty;
        public OrderItem(Menu menu, int qty) {
            this.menu = menu;
            this.qty = qty;
        }
    }

    public static void main(String[] args) {
        initSampleMenu();
        while (true) {
            System.out.println("\n==== APLIKASI RESTORAN SEDERHANA ====");
            System.out.println("1. Menu Pelanggan (Pemesanan)");
            System.out.println("2. Menu Pengelolaan (Pemilik)");
            System.out.println("3. Keluar");
            System.out.print("Pilih: ");
            String pilihan = sc.nextLine().trim();
            switch (pilihan) {
                case "1":
                    pelangganMenu();
                    break;
                case "2":
                    pemilikMenu();
                    break;
                case "3":
                    System.out.println("Terima kasih. Sampai jumpa!");
                    return;
                default:
                    System.out.println("Pilihan tidak valid. Silakan coba lagi.");
            }
        }
    }

    static void initSampleMenu() {
        // minimal 4 makanan dan 4 minuman
        menus.clear();
        menus.add(new Menu(1, "Nasi Goreng Spesial", 25000, "Makanan"));
        menus.add(new Menu(2, "Ayam Geprek", 30000, "Makanan"));
        menus.add(new Menu(3, "Mie Goreng", 20000, "Makanan"));
        menus.add(new Menu(4, "Steak Sederhana", 45000, "Makanan"));

        menus.add(new Menu(5, "Es Teh Manis", 8000, "Minuman"));
        menus.add(new Menu(6, "Es Jeruk", 10000, "Minuman"));
        menus.add(new Menu(7, "Kopi Hitam", 12000, "Minuman"));
        menus.add(new Menu(8, "Jus Alpukat", 20000, "Minuman"));
        refreshIds();
    }

    static void refreshIds() {
        for (int i = 0; i < menus.size(); i++) {
            menus.get(i).setKategori(menus.get(i).getKategori());
            menus.get(i).setNama(menus.get(i).getNama());
        }
        ArrayList<Menu> tmp = new ArrayList<>();
        int id = 1;
        for (Menu m : menus) {
            tmp.add(new Menu(id++, m.getNama(), m.getHarga(), m.getKategori()));
        }
        menus = tmp;
    }

    // ====================== Menu Pelanggan ======================
    static void pelangganMenu() {
        ArrayList<OrderItem> orders = new ArrayList<>();
        System.out.println("\n--- Daftar Menu ---");
        tampilkanMenuBergrup();

        System.out.println("\nMulai pemesanan. Ketik 'selesai' bila sudah selesai.");
        while (true) {
            System.out.print("Masukkan nomor menu (atau 'selesai'): ");
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("selesai")) {
                break;
            }
            int nomor = -1;
            try {
                nomor = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid. Masukkan nomor menu.");
                continue;
            }
            if (nomor < 1 || nomor > menus.size()) {
                System.out.println("Nomor menu tidak ada. Coba lagi.");
                continue;
            }
            Menu selected = menus.get(nomor - 1);
            int qty = 0;
            while (true) {
                System.out.print("Jumlah untuk '" + selected.getNama() + "': ");
                String s = sc.nextLine().trim();
                try {
                    qty = Integer.parseInt(s);
                    if (qty <= 0) {
                        System.out.println("Jumlah harus > 0.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException ex) {
                    System.out.println("Input jumlah tidak valid.");
                }
            }
            // cek apakah sudah dipesan sebelumnya -> tumpuk jumlah
            boolean found = false;
            for (OrderItem oi : orders) {
                if (oi.menu.getId() == selected.getId() && oi.menu.getNama().equals(selected.getNama())) {
                    oi.qty += qty;
                    found = true;
                    break;
                }
            }
            if (!found) {
                orders.add(new OrderItem(selected, qty));
            }
            System.out.println(qty + " x " + selected.getNama() + " ditambahkan ke pesanan.");
        }

        if (orders.isEmpty()) {
            System.out.println("Tidak ada pesanan. Kembali ke menu utama.");
            return;
        }

        // Hitung total, terapkan penawaran & diskon
        cetakStruk(orders);
    }

    static void tampilkanMenuBergrup() {
        System.out.println("== Makanan ==");
        for (Menu m : menus) {
            if (m.getKategori().equalsIgnoreCase("Makanan")) {
                System.out.printf("%d. %s - Rp %s\n", m.getId(), m.getNama(), df.format(m.getHarga()));
            }
        }
        System.out.println("== Minuman ==");
        for (Menu m : menus) {
            if (m.getKategori().equalsIgnoreCase("Minuman")) {
                System.out.printf("%d. %s - Rp %s\n", m.getId(), m.getNama(), df.format(m.getHarga()));
            }
        }
    }

    // ====================== Menu Pengelolaan ======================
    static void pemilikMenu() {
        while (true) {
            System.out.println("\n--- MENU PENGELOLAAN (Pemilik) ---");
            System.out.println("1. Lihat Daftar Menu");
            System.out.println("2. Tambah Menu Baru");
            System.out.println("3. Ubah Harga Menu");
            System.out.println("4. Hapus Menu");
            System.out.println("5. Kembali");
            System.out.print("Pilih: ");
            String p = sc.nextLine().trim();
            switch (p) {
                case "1":
                    tampilkanMenuBergrup();
                    break;
                case "2":
                    tambahMenu();
                    break;
                case "3":
                    ubahHarga();
                    break;
                case "4":
                    hapusMenu();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    static void tambahMenu() {
        System.out.print("Nama menu baru: ");
        String nama = sc.nextLine().trim();
        double harga = 0;
        while (true) {
            System.out.print("Harga: ");
            try {
                harga = Double.parseDouble(sc.nextLine().trim());
                if (harga <= 0) {
                    System.out.println("Harga harus > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Input harga tidak valid.");
            }
        }
        String kategori = "";
        while (true) {
            System.out.print("Kategori (Makanan/Minuman): ");
            kategori = sc.nextLine().trim();
            if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                kategori = kategori.substring(0,1).toUpperCase() + kategori.substring(1).toLowerCase();
                break;
            } else {
                System.out.println("Kategori tidak valid.");
            }
        }
        menus.add(new Menu(menus.size() + 1, nama, harga, kategori));
        refreshIds();
        System.out.println("Menu berhasil ditambahkan.");
    }

    static void ubahHarga() {
        tampilkanMenuBergrup();
        int nomor = -1;
        while (true) {
            System.out.print("Pilih nomor menu untuk diubah harganya: ");
            try {
                nomor = Integer.parseInt(sc.nextLine().trim());
                if (nomor < 1 || nomor > menus.size()) {
                    System.out.println("Nomor tidak valid.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid.");
            }
        }
        Menu m = menus.get(nomor - 1);
        System.out.println("Anda akan mengubah menu: " + m.getNama() + " (harga sekarang Rp " + df.format(m.getHarga()) + ")");
        System.out.print("Konfirmasi ubah? (Ya/Tidak): ");
        String konfirm = sc.nextLine().trim();
        if (konfirm.equalsIgnoreCase("Ya")) {
            double hargaBaru = 0;
            while (true) {
                System.out.print("Masukkan harga baru: ");
                try {
                    hargaBaru = Double.parseDouble(sc.nextLine().trim());
                    if (hargaBaru <= 0) {
                        System.out.println("Harga harus > 0.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input tidak valid.");
                }
            }
            m.setHarga(hargaBaru);
            refreshIds();
            System.out.println("Harga berhasil diperbarui.");
        } else {
            System.out.println("Perubahan dibatalkan.");
        }
    }

    static void hapusMenu() {
        tampilkanMenuBergrup();
        int nomor = -1;
        while (true) {
            System.out.print("Pilih nomor menu untuk dihapus: ");
            try {
                nomor = Integer.parseInt(sc.nextLine().trim());
                if (nomor < 1 || nomor > menus.size()) {
                    System.out.println("Nomor tidak valid.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid.");
            }
        }
        Menu m = menus.get(nomor - 1);
        System.out.println("Anda akan menghapus menu: " + m.getNama() + " (Rp " + df.format(m.getHarga()) + ")");
        System.out.print("Konfirmasi hapus? (Ya/Tidak): ");
        String konfirm = sc.nextLine().trim();
        if (konfirm.equalsIgnoreCase("Ya")) {
            menus.remove(nomor - 1);
            refreshIds();
            System.out.println("Menu berhasil dihapus.");
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }

    // ====================== Perhitungan & Struk ======================
    static void cetakStruk(ArrayList<OrderItem> orders) {
        System.out.println("\n==== STRUK PESANAN ====");
        double subtotal = 0;
        double subtotalMinumanSebelumBOGO = 0;
        double subtotalMinumanSesudahBOGO = 0;

        // Hitung subtotal awal
        for (OrderItem oi : orders) {
            subtotal += oi.menu.getHarga() * oi.qty;
            if (oi.menu.getKategori().equalsIgnoreCase("Minuman")) {
                subtotalMinumanSebelumBOGO += oi.menu.getHarga() * oi.qty;
            }
        }

        // Terapkan BOGO minuman jika total (sebelum diskon) > 50.000
        boolean berlakuBOGO = subtotal > 50000;
        double potonganBOGO = 0;

        // Hitung biaya minuman setelah BOGO jika berlaku
        if (berlakuBOGO) {
            for (OrderItem oi : orders) {
                if (oi.menu.getKategori().equalsIgnoreCase("Minuman")) {
                    int qty = oi.qty;
                    double price = oi.menu.getHarga();
                    // Beli 1 gratis 1 => bayar ceil(qty/2)
                    int bayarQty = (int) Math.ceil(qty / 2.0);
                    double biayaAsli = price * qty;
                    double biayaBayar = price * bayarQty;
                    subtotalMinumanSesudahBOGO += biayaBayar;
                    potonganBOGO += (biayaAsli - biayaBayar);
                }
            }
        } else {
            subtotalMinumanSesudahBOGO = subtotalMinumanSebelumBOGO;
        }

        double subtotalSetelahBOGO = subtotal - subtotalMinumanSebelumBOGO + subtotalMinumanSesudahBOGO;

        // Diskon 10% jika subtotal setelah BOGO > 100.000
        boolean berlakuDiskon = subtotalSetelahBOGO > 100000;
        double potonganDiskon = 0;
        if (berlakuDiskon) {
            potonganDiskon = 0.10 * subtotalSetelahBOGO;
        }

        double subtotalSetelahDiskon = subtotalSetelahBOGO - potonganDiskon;

        // Pajak 10% dari subtotal setelah diskon
        double pajak = 0.10 * subtotalSetelahDiskon;

        // Biaya pelayanan tetap
        double pelayanan = 20000;

        double totalAkhir = subtotalSetelahDiskon + pajak + pelayanan;

        // Tampilkan detail per item
        System.out.println("Item\t\tQty\tHarga\t\tTotal");
        for (OrderItem oi : orders) {
            double totalItem = oi.menu.getHarga() * oi.qty;
            System.out.printf("%s\t%d\tRp %s\tRp %s\n",
                    oi.menu.getNama(),
                    oi.qty,
                    df.format(oi.menu.getHarga()),
                    df.format(totalItem));
        }

        System.out.println("-----------------------------------");
        System.out.println("Subtotal: Rp " + df.format(subtotal));
        if (berlakuBOGO) {
            System.out.println("Potongan BOGO (Minuman): Rp " + df.format(potonganBOGO));
            System.out.println("Subtotal setelah BOGO: Rp " + df.format(subtotalSetelahBOGO));
        }
        if (berlakuDiskon) {
            System.out.println("Diskon 10% (total > Rp 100.000): Rp " + df.format(potonganDiskon));
            System.out.println("Subtotal setelah diskon: Rp " + df.format(subtotalSetelahDiskon));
        }
        System.out.println("Pajak 10%: Rp " + df.format(pajak));
        System.out.println("Biaya Pelayanan: Rp " + df.format(pelayanan));
        System.out.println("TOTAL BAYAR: Rp " + df.format(totalAkhir));
        System.out.println("===================================\n");
    }
}
