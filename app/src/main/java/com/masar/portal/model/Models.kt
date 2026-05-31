package com.masar.portal.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray

/**
 * Helpers لتحويل JsonElement لـ Map/List بأمان
 * (PHP يرسل [] للفراغ و {} للخريطة الممتلئة — هذا غير متوافق نوعياً مع Kotlin)
 */
private val jsonHelper = Json { ignoreUnknownKeys = true }

fun JsonElement?.asHistoryMap(): Map<String, List<RequestItem>> {
    if (this == null || this !is JsonObject) return emptyMap()
    return try {
        this.mapValues { (_, v) ->
            if (v is JsonArray) {
                v.mapNotNull { item ->
                    try { jsonHelper.decodeFromJsonElement(RequestItem.serializer(), item) }
                    catch (e: Exception) { null }
                }
            } else emptyList()
        }
    } catch (e: Exception) { emptyMap() }
}

fun JsonElement?.asRequestList(): List<RequestItem> {
    if (this == null || this !is JsonArray) return emptyList()
    return this.mapNotNull { item ->
        try { jsonHelper.decodeFromJsonElement(RequestItem.serializer(), item) }
        catch (e: Exception) { null }
    }
}

@Serializable
data class LoginResponse(
    val ok: Boolean,
    val token: String? = null,
    val driver: LoginDriver? = null,
    val error: String? = null,
)

@Serializable
data class LoginDriver(
    val id: Int,
    val name: String,
    val courier_id: String,
    val national_id: String,
)

@Serializable
data class MeResponse(
    val ok: Boolean,
    val driver: DriverInfo? = null,
    val orders: OrdersSummary? = null,
    val last_day: LastDaySummary? = null,         // ملخص آخر يوم فقط (من شيت الطلبات)
    val perf: PerfInfo? = null,
    val sup: SupInfo? = null,
    // history و supervisor_messages: نستقبلهما كـ JsonElement لأن PHP يرسل [] (مصفوفة) عند الفراغ
    // وكـ {} (خريطة) عند وجود بيانات — وهذا غير متوافق مع Kotlin's Map نوعياً.
    val history: JsonElement? = null,
    val supervisor_messages: JsonElement? = null,
    val salary: SalaryInfo? = null,
    val total_orders: Int? = null,                 // إجمالي الطلبات من شيت الأداء/المشرف
    val on_time_pct: Double? = null,               // نسبة في الموعد %
    val last_date: String? = null,                 // آخر تاريخ توصيل
    val upload_dates: UploadDates? = null,         // تواريخ آخر رفعات الشيتات
    val error: String? = null,
)

@Serializable
data class UploadDates(
    val orders_last: String? = null,
    val supervisor_last: String? = null,
    val performance_last: String? = null,
)

@Serializable
data class LastDaySummary(
    val deliv: String? = null,
    val acc: String? = null,
    val rej: String? = null,
    val late_total: String? = null,
    val big: String? = null,
    val hours: String? = null,
    val day_date: String? = null,
) {
    val delivInt: Int get() = deliv?.toDoubleOrNull()?.toInt() ?: 0
    val accInt: Int get() = acc?.toDoubleOrNull()?.toInt() ?: 0
    val rejInt: Int get() = rej?.toDoubleOrNull()?.toInt() ?: 0
    val lateTotalInt: Int get() = late_total?.toDoubleOrNull()?.toInt() ?: 0
    val bigInt: Int get() = big?.toDoubleOrNull()?.toInt() ?: 0
    val hoursDouble: Double get() = hours?.toDoubleOrNull() ?: 0.0
}

@Serializable
data class DriverInfo(
    val id: Int? = null,
    val full_name: String? = null,
    val courier_id: String? = null,
    val national_id: String? = null,
    val phone: String? = null,
    val plate_letters: String? = null,
    val plate_numbers: String? = null,
    val bank_account: String? = null,
    val iban: String? = null,
    val status: String? = null,
    val driver_photo: String? = null,
    val car_photo: String? = null,
    val iqama_photo: String? = null,
    // كل تواريخ الوثائق الممكنة
    val iqama_expiry: String? = null,
    val iqama_next_expiry: String? = null,
    val car_auth_expiry: String? = null,
    val car_reg_expiry: String? = null,
    val work_card_expiry: String? = null,
    val driver_card_expiry: String? = null,
    val car_op_expiry: String? = null, // اسم قديم (للتوافق)
)

@Serializable
data class OrdersSummary(
    val deliv: Int? = null,
    val acc: Int? = null,
    val rej: Int? = null,
    val late_total: Int? = null,
    val days_count: Int? = null,
    val first_d: String? = null,
    val last_d: String? = null,
)

@Serializable
data class PerfInfo(
    val level_cat: String? = null,
    val city_rank: Int? = null,
    val on_time_rate: String? = null,
    val completion_rate: String? = null,
    val volume: Int? = null,
) {
    val onTimeRate: Double get() = on_time_rate?.toDoubleOrNull() ?: 0.0
    val completionRate: Double get() = completion_rate?.toDoubleOrNull() ?: 0.0
}

@Serializable
data class SupInfo(
    val vda_days: Int? = null,
    val cancellations: Int? = null,
    val total_distance: String? = null,
    val payable_distance: String? = null,
    val on_time_tasks: Int? = null,
) {
    val totalDistance: Double get() = total_distance?.toDoubleOrNull() ?: 0.0
    val payableDistance: Double get() = payable_distance?.toDoubleOrNull() ?: 0.0
}

@Serializable
data class RequestItem(
    val id: Int,
    val type: String,
    val details: String? = null,
    val amount: Double? = null,
    val status: String,
    val review_note: String? = null,
    val created_at: String? = null,
    val reviewed_at: String? = null,
    val is_supervisor_action: Int? = null,   // 1 = من المشرف
    val seen_by_driver_at: String? = null,   // null = لم يقرأها بعد
    val supervisor_name: String? = null,     // اسم المشرف الذي اعتمد/رفض
    val payment_method: String? = null,      // cash | bank (للسلف فقط)
    val receipt_photo: String? = null,       // صورة إيصال التحويل البنكي
)

@Serializable
data class SalaryInfo(
    val base: Double,
    val base_bonus: Double? = null,         // 3500 المكافأة الأساسية
    val base_total: Double? = null,         // 3900
    val net: Double,
    val deductions: List<SalaryLine> = emptyList(),
    val bonuses: List<SalaryLine> = emptyList(),
    val effective_delivered: Int,
    val target: Int,
    val level: String? = null,
)

@Serializable
data class SalaryLine(
    val t: String,
    val a: Double,
)

@Serializable
data class BrandResponse(
    val ok: Boolean,
    val brand: BrandInfo? = null,
)

@Serializable
data class BrandInfo(
    val app_name: String = "مسار - المناديب",
    val short: String = "مسار",
    val logo: String = "assets/logo.png",
    val primary: String = "#f04d45",
    val track_enabled: Int = 0,
)

@Serializable
data class SimpleResponse(
    val ok: Boolean,
    val error: String? = null,
    val message: String? = null,
)
