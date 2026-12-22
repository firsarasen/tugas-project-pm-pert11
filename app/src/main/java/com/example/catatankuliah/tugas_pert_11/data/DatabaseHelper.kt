package com.example.tugas_pert_11.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.tugas_pert_11.model.Customer
import com.example.tugas_pert_11.model.OrderSummary
import com.example.tugas_pert_11.model.Product
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tugas_pert_11.db"
        private const val DATABASE_VERSION = 1

        // Tabel customers
        const val T_CUSTOMERS = "customers"
        const val C_CUST_ID = "id"
        const val C_CUST_NAME = "name"
        const val C_CUST_PHONE = "phone"
        const val C_CUST_ADDRESS = "address"

        // Tabel products
        const val T_PRODUCTS = "products"
        const val C_PROD_ID = "id"
        const val C_PROD_NAME = "name"
        const val C_PROD_CATEGORY = "category"
        const val C_PROD_PRICE = "price"
        const val C_PROD_STOCK = "stock"
        const val C_PROD_PREORDER = "is_preorder"

        // Tabel orders
        const val T_ORDERS = "orders"
        const val C_ORD_ID = "id"
        const val C_ORD_CUST_ID = "customer_id"
        const val C_ORD_DATE = "order_date"
        const val C_ORD_STATUS = "status"
        const val C_ORD_TOTAL = "total_amount"

        // Tabel order_items
        const val T_ORDER_ITEMS = "order_items"
        const val C_ITEM_ID = "id"
        const val C_ITEM_ORD_ID = "order_id"
        const val C_ITEM_PROD_ID = "product_id"
        const val C_ITEM_QTY = "quantity"
        const val C_ITEM_SUBTOTAL = "subtotal"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_CUSTOMERS (
                $C_CUST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_CUST_NAME TEXT NOT NULL,
                $C_CUST_PHONE TEXT NOT NULL,
                $C_CUST_ADDRESS TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $T_PRODUCTS (
                $C_PROD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_PROD_NAME TEXT NOT NULL,
                $C_PROD_CATEGORY TEXT NOT NULL,
                $C_PROD_PRICE INTEGER NOT NULL,
                $C_PROD_STOCK INTEGER NOT NULL DEFAULT 0,
                $C_PROD_PREORDER INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $T_ORDERS (
                $C_ORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_ORD_CUST_ID INTEGER NOT NULL,
                $C_ORD_DATE TEXT NOT NULL,
                $C_ORD_STATUS TEXT NOT NULL,
                $C_ORD_TOTAL INTEGER NOT NULL,
                FOREIGN KEY ($C_ORD_CUST_ID) REFERENCES $T_CUSTOMERS($C_CUST_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $T_ORDER_ITEMS (
                $C_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_ITEM_ORD_ID INTEGER NOT NULL,
                $C_ITEM_PROD_ID INTEGER NOT NULL,
                $C_ITEM_QTY INTEGER NOT NULL,
                $C_ITEM_SUBTOTAL INTEGER NOT NULL,
                FOREIGN KEY ($C_ITEM_ORD_ID) REFERENCES $T_ORDERS($C_ORD_ID) ON DELETE CASCADE,
                FOREIGN KEY ($C_ITEM_PROD_ID) REFERENCES $T_PRODUCTS($C_PROD_ID) ON DELETE RESTRICT
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $T_ORDER_ITEMS")
        db.execSQL("DROP TABLE IF EXISTS $T_ORDERS")
        db.execSQL("DROP TABLE IF EXISTS $T_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $T_CUSTOMERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val products = listOf(
            Product(name = "Tas Rajut Daisy", category = "Tas", price = 125000, stock = 5, isPreorder = false),
            Product(name = "Cardigan Cream", category = "Pakaian", price = 210000, stock = 0, isPreorder = true),
            Product(name = "Bucket Hat Rajut", category = "Aksesoris", price = 65000, stock = 8, isPreorder = false)
        )
        products.forEach { p ->
            val cv = ContentValues().apply {
                put(C_PROD_NAME, p.name)
                put(C_PROD_CATEGORY, p.category)
                put(C_PROD_PRICE, p.price)
                put(C_PROD_STOCK, p.stock)
                put(C_PROD_PREORDER, if (p.isPreorder) 1 else 0)
            }
            db.insert(T_PRODUCTS, null, cv)
        }

        val cvCust = ContentValues().apply {
            put(C_CUST_NAME, "Nadia Putri")
            put(C_CUST_PHONE, "081234567890")
            put(C_CUST_ADDRESS, "Sidoarjo")
        }
        db.insert(T_CUSTOMERS, null, cvCust)
    }

    // --- CRUD PRODUCTS ---
    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = readableDatabase
        db.rawQuery("SELECT * FROM $T_PRODUCTS ORDER BY $C_PROD_ID DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Product(
                        id = c.getLong(c.getColumnIndexOrThrow(C_PROD_ID)),
                        name = c.getString(c.getColumnIndexOrThrow(C_PROD_NAME)),
                        category = c.getString(c.getColumnIndexOrThrow(C_PROD_CATEGORY)),
                        price = c.getInt(c.getColumnIndexOrThrow(C_PROD_PRICE)),
                        stock = c.getInt(c.getColumnIndexOrThrow(C_PROD_STOCK)),
                        isPreorder = c.getInt(c.getColumnIndexOrThrow(C_PROD_PREORDER)) == 1
                    )
                )
            }
        }
        return list
    }

    fun insertProduct(p: Product): Long {
        val cv = ContentValues().apply {
            put(C_PROD_NAME, p.name)
            put(C_PROD_CATEGORY, p.category)
            put(C_PROD_PRICE, p.price)
            put(C_PROD_STOCK, p.stock)
            put(C_PROD_PREORDER, if (p.isPreorder) 1 else 0)
        }
        return writableDatabase.insert(T_PRODUCTS, null, cv)
    }

    fun deleteProduct(id: Long): Boolean {
        return try {
            writableDatabase.delete(T_PRODUCTS, "$C_PROD_ID = ?", arrayOf(id.toString())) > 0
        } catch (e: Exception) {
            false
        }
    }

    // --- CRUD CUSTOMERS ---
    fun getAllCustomers(): List<Customer> {
        val list = mutableListOf<Customer>()
        readableDatabase.rawQuery("SELECT * FROM $T_CUSTOMERS ORDER BY $C_CUST_ID DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Customer(
                        id = c.getLong(c.getColumnIndexOrThrow(C_CUST_ID)),
                        name = c.getString(c.getColumnIndexOrThrow(C_CUST_NAME)),
                        phone = c.getString(c.getColumnIndexOrThrow(C_CUST_PHONE)),
                        address = c.getString(c.getColumnIndexOrThrow(C_CUST_ADDRESS)) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun insertCustomer(cust: Customer): Long {
        val cv = ContentValues().apply {
            put(C_CUST_NAME, cust.name)
            put(C_CUST_PHONE, cust.phone)
            put(C_CUST_ADDRESS, cust.address)
        }
        return writableDatabase.insert(T_CUSTOMERS, null, cv)
    }

    fun deleteCustomer(id: Long) {
        writableDatabase.delete(T_CUSTOMERS, "$C_CUST_ID = ?", arrayOf(id.toString()))
    }

    // --- CRUD ORDERS + ORDER_ITEMS (Transaction) ---
    fun createOrder(customerId: Long, product: Product, quantity: Int): Boolean {
        val db = writableDatabase
        val subtotal = product.price * quantity
        val status = if (product.isPreorder) "Pre-Order" else "Diproses"
        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())

        db.beginTransaction()
        return try {
            val orderCv = ContentValues().apply {
                put(C_ORD_CUST_ID, customerId)
                put(C_ORD_DATE, dateStr)
                put(C_ORD_STATUS, status)
                put(C_ORD_TOTAL, subtotal)
            }
            val orderId = db.insert(T_ORDERS, null, orderCv)
            if (orderId == -1L) return false

            val itemCv = ContentValues().apply {
                put(C_ITEM_ORD_ID, orderId)
                put(C_ITEM_PROD_ID, product.id)
                put(C_ITEM_QTY, quantity)
                put(C_ITEM_SUBTOTAL, subtotal)
            }
            db.insert(T_ORDER_ITEMS, null, itemCv)

            if (!product.isPreorder) {
                val newStock = (product.stock - quantity).coerceAtLeast(0)
                val stockCv = ContentValues().apply { put(C_PROD_STOCK, newStock) }
                db.update(T_PRODUCTS, stockCv, "$C_PROD_ID = ?", arrayOf(product.id.toString()))
            }

            db.setTransactionSuccessful()
            true
        } finally {
            db.endTransaction()
        }
    }

    fun getAllOrders(): List<OrderSummary> {
        val list = mutableListOf<OrderSummary>()
        val query = """
            SELECT o.$C_ORD_ID, c.$C_CUST_NAME, o.$C_ORD_DATE, o.$C_ORD_STATUS, o.$C_ORD_TOTAL,
                   GROUP_CONCAT(p.$C_PROD_NAME || ' x' || oi.$C_ITEM_QTY, ', ') AS items_text
            FROM $T_ORDERS o
            JOIN $T_CUSTOMERS c ON o.$C_ORD_CUST_ID = c.$C_CUST_ID
            LEFT JOIN $T_ORDER_ITEMS oi ON o.$C_ORD_ID = oi.$C_ITEM_ORD_ID
            LEFT JOIN $T_PRODUCTS p ON oi.$C_ITEM_PROD_ID = p.$C_PROD_ID
            GROUP BY o.$C_ORD_ID
            ORDER BY o.$C_ORD_ID DESC
        """.trimIndent()

        readableDatabase.rawQuery(query, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    OrderSummary(
                        id = c.getLong(c.getColumnIndexOrThrow(C_ORD_ID)),
                        customerName = c.getString(c.getColumnIndexOrThrow(C_CUST_NAME)),
                        orderDate = c.getString(c.getColumnIndexOrThrow(C_ORD_DATE)),
                        status = c.getString(c.getColumnIndexOrThrow(C_ORD_STATUS)),
                        totalAmount = c.getInt(c.getColumnIndexOrThrow(C_ORD_TOTAL)),
                        itemsText = c.getString(c.getColumnIndexOrThrow("items_text")) ?: "-"
                    )
                )
            }
        }
        return list
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        val cv = ContentValues().apply { put(C_ORD_STATUS, newStatus) }
        writableDatabase.update(T_ORDERS, cv, "$C_ORD_ID = ?", arrayOf(orderId.toString()))
    }

    fun deleteOrder(orderId: Long) {
        writableDatabase.delete(T_ORDERS, "$C_ORD_ID = ?", arrayOf(orderId.toString()))
    }
}