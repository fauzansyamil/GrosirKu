package com.example.grosirku.database

object DummyData {

    fun getProducts(): List<Product> {
        return listOf(
            // Sembako
            Product(name = "Beras 5kg", category = "Sembako", price = 60000.0, isActive = true, stock = 50, minStock = 10, unit = "pcs"),
            Product(name = "Minyak Goreng 2L", category = "Sembako", price = 32000.0, isActive = true, stock = 30, minStock = 5, unit = "botol"),
            Product(name = "Gula Pasir 1kg", category = "Sembako", price = 15000.0, isActive = true, stock = 40, minStock = 10, unit = "kg"),
            Product(name = "Tepung Terigu 1kg", category = "Sembako", price = 12000.0, isActive = true, stock = 25, minStock = 8, unit = "kg"),
            Product(name = "Telur Ayam 1kg", category = "Sembako", price = 28000.0, isActive = true, stock = 20, minStock = 5, unit = "kg"),

            // Minuman
            Product(name = "Aqua 600ml", category = "Minuman", price = 4000.0, isActive = true, stock = 100, minStock = 20, unit = "botol"),
            Product(name = "Teh Botol Sosro", category = "Minuman", price = 5000.0, isActive = true, stock = 80, minStock = 15, unit = "botol"),
            Product(name = "Coca Cola 1L", category = "Minuman", price = 12000.0, isActive = true, stock = 45, minStock = 10, unit = "botol"),
            Product(name = "Susu Ultra 1L", category = "Minuman", price = 18000.0, isActive = true, stock = 35, minStock = 8, unit = "box"),

            // Makanan
            Product(name = "Indomie Goreng", category = "Makanan", price = 3500.0, isActive = true, stock = 120, minStock = 30, unit = "pcs"),
            Product(name = "Mie Sedaap", category = "Makanan", price = 3500.0, isActive = true, stock = 100, minStock = 25, unit = "pcs"),
            Product(name = "Biskuit Roma", category = "Makanan", price = 8000.0, isActive = true, stock = 60, minStock = 15, unit = "pack"),
            Product(name = "Snack Chitato", category = "Makanan", price = 10000.0, isActive = true, stock = 55, minStock = 12, unit = "pack"),

            // Lainnya
            Product(name = "Sabun Mandi Lifebuoy", category = "Lainnya", price = 6000.0, isActive = true, stock = 40, minStock = 10, unit = "pcs"),
            Product(name = "Pasta Gigi Pepsodent", category = "Lainnya", price = 9000.0, isActive = true, stock = 30, minStock = 8, unit = "pcs")
        )
    }
}
