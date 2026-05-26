package com.example.testgobiems

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "GoBiems.db", null, 4) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE drivers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                nim TEXT,
                jurusan TEXT,
                email TEXT,
                password TEXT,
                no_hp TEXT
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE customers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                nim TEXT,
                jurusan TEXT,
                email TEXT,
                password TEXT
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE trips (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                asal TEXT,
                tujuan TEXT,
                tanggal TEXT,
                jam TEXT,
                harga TEXT,
                kursi TEXT,
                deskripsi TEXT,
                driver_nama TEXT,
                driver_email TEXT,
                driver_phone TEXT
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE bookings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                trip_id INTEGER,
                nama TEXT,
                nim TEXT,
                jurusan TEXT,
                email TEXT,
                status TEXT
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS drivers")
        db.execSQL("DROP TABLE IF EXISTS customers")
        db.execSQL("DROP TABLE IF EXISTS trips")
        db.execSQL("DROP TABLE IF EXISTS bookings")
        onCreate(db)
    }

    fun insertDriver(
        nama: String,
        nim: String,
        jurusan: String,
        email: String,
        password: String,
        noHp: String
    ): Boolean {
        val values = ContentValues()
        values.put("nama", nama)
        values.put("nim", nim)
        values.put("jurusan", jurusan)
        values.put("email", email)
        values.put("password", password)
        values.put("no_hp", noHp)

        return writableDatabase.insert("drivers", null, values) != -1L
    }

    fun insertCustomer(
        nama: String,
        nim: String,
        jurusan: String,
        email: String,
        password: String
    ): Boolean {
        val values = ContentValues()
        values.put("nama", nama)
        values.put("nim", nim)
        values.put("jurusan", jurusan)
        values.put("email", email)
        values.put("password", password)

        return writableDatabase.insert("customers", null, values) != -1L
    }

    fun getDriverNameByEmail(email: String): String {
        val cursor = readableDatabase.rawQuery(
            "SELECT nama FROM drivers WHERE email = ?",
            arrayOf(email)
        )

        var nama = "Driver"

        if (cursor.moveToFirst()) {
            nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
        }

        cursor.close()
        return nama
    }

    fun getDriverPhoneByEmail(email: String): String {
        val cursor = readableDatabase.rawQuery(
            "SELECT no_hp FROM drivers WHERE email = ?",
            arrayOf(email)
        )

        var phone = ""

        if (cursor.moveToFirst()) {
            phone = cursor.getString(cursor.getColumnIndexOrThrow("no_hp"))
        }

        cursor.close()
        return phone
    }

    fun loginDriver(email: String, password: String): Boolean {

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM drivers WHERE email=? AND password=?",
            arrayOf(email, password)
        )

        val success = cursor.count > 0

        cursor.close()

        return success
    }

    fun loginCustomer(email: String, password: String): Boolean {

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM customers WHERE email=? AND password=?",
            arrayOf(email, password)
        )

        val success = cursor.count > 0

        cursor.close()

        return success
    }

    fun getDriverByEmail(email: String): Cursor {

        val db = readableDatabase

        return db.rawQuery(
            "SELECT * FROM drivers WHERE email=?",
            arrayOf(email)
        )
    }

    fun getCustomerByEmail(email: String): Cursor {

        val db = readableDatabase

        return db.rawQuery(
            "SELECT * FROM customers WHERE email=?",
            arrayOf(email)
        )
    }

    fun insertTrip(
        asal: String,
        tujuan: String,
        tanggal: String,
        jam: String,
        harga: String,
        kursi: String,
        deskripsi: String,
        driverNama: String,
        driverEmail: String,
        driverPhone: String
    ): Boolean {
        val values = ContentValues()
        values.put("asal", asal)
        values.put("tujuan", tujuan)
        values.put("tanggal", tanggal)
        values.put("jam", jam)
        values.put("harga", harga)
        values.put("kursi", kursi)
        values.put("deskripsi", deskripsi)
        values.put("driver_nama", driverNama)
        values.put("driver_email", driverEmail)
        values.put("driver_phone", driverPhone)

        return writableDatabase.insert("trips", null, values) != -1L
    }

    fun updateTrip(
        id: Int,
        asal: String,
        tujuan: String,
        tanggal: String,
        jam: String,
        harga: String,
        kursi: String,
        deskripsi: String,
        driverNama: String,
        driverEmail: String,
        driverPhone: String
    ): Boolean {
        val values = ContentValues()
        values.put("asal", asal)
        values.put("tujuan", tujuan)
        values.put("tanggal", tanggal)
        values.put("jam", jam)
        values.put("harga", harga)
        values.put("kursi", kursi)
        values.put("deskripsi", deskripsi)
        values.put("driver_nama", driverNama)
        values.put("driver_email", driverEmail)
        values.put("driver_phone", driverPhone)

        return writableDatabase.update(
            "trips",
            values,
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }

    fun getLatestTripByDriverEmail(driverEmail: String): Cursor {
        return readableDatabase.rawQuery(
            "SELECT * FROM trips WHERE driver_email = ? ORDER BY id DESC LIMIT 1",
            arrayOf(driverEmail)
        )
    }

    fun getTripsByFilter(asal: String, tujuan: String, tanggal: String): Cursor {
        return readableDatabase.rawQuery(
            """
        SELECT * FROM trips
        WHERE LOWER(asal) LIKE LOWER(?)
        AND LOWER(tujuan) LIKE LOWER(?)
        AND tanggal LIKE ?
        ORDER BY id DESC
        """,
            arrayOf("%${asal.trim()}%", "%${tujuan.trim()}%", "%${tanggal.trim()}%")
        )
    }

    fun insertBooking(
        tripId: Int,
        nama: String,
        nim: String,
        jurusan: String,
        email: String
    ): Boolean {
        val values = ContentValues()
        values.put("trip_id", tripId)
        values.put("nama", nama)
        values.put("nim", nim)
        values.put("jurusan", jurusan)
        values.put("email", email)
        values.put("status", "Dikonfirmasi")

        return writableDatabase.insert("bookings", null, values) != -1L
    }

    fun getBookingsByTripId(tripId: Int): Cursor {
        return readableDatabase.rawQuery(
            "SELECT * FROM bookings WHERE trip_id = ?",
            arrayOf(tripId.toString())
        )
    }

    fun getBookingCountByTripId(tripId: Int): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM bookings WHERE trip_id = ?",
            arrayOf(tripId.toString())
        )

        var count = 0

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }

        cursor.close()
        return count
    }

    fun deleteTrip(id: Int): Boolean {
        writableDatabase.delete(
            "bookings",
            "trip_id = ?",
            arrayOf(id.toString())
        )

        return writableDatabase.delete(
            "trips",
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }
}