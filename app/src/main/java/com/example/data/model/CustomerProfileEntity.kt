package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "customer_profiles",
    indices = [
        Index(value = ["gstin"]),
        Index(value = ["legal_name"]),
        Index(value = ["trade_name"])
    ]
)
data class CustomerProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "legal_name")
    val legalName: String,

    @ColumnInfo(name = "trade_name")
    val tradeName: String = "",

    @ColumnInfo(name = "gstin")
    val gstin: String, // 15-character statutory GSTIN

    @ColumnInfo(name = "pan")
    val pan: String = "", // PAN extracted from GSTIN

    @ColumnInfo(name = "state_code")
    val stateCode: String, // 2-digit state code (e.g. 27)

    @ColumnInfo(name = "state_name")
    val stateName: String, // e.g. Maharashtra

    @ColumnInfo(name = "billing_address")
    val billingAddress: String,

    @ColumnInfo(name = "city")
    val city: String = "",

    @ColumnInfo(name = "pincode")
    val pincode: String = "",

    @ColumnInfo(name = "shipping_address")
    val shippingAddress: String = "",

    @ColumnInfo(name = "contact_person")
    val contactPerson: String = "",

    @ColumnInfo(name = "phone")
    val phone: String = "",

    @ColumnInfo(name = "email")
    val email: String = "",

    @ColumnInfo(name = "gst_type")
    val gstRegistrationType: String = "Regular", // Regular, Composition, Consumer

    @ColumnInfo(name = "bank_name")
    val bankName: String = "",

    @ColumnInfo(name = "account_number")
    val accountNumber: String = "",

    @ColumnInfo(name = "ifsc_code")
    val ifscCode: String = "",

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "last_invoiced_at")
    val lastInvoicedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
