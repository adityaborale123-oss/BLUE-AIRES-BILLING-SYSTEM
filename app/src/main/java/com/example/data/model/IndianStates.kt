package com.example.data.model

data class StateInfo(
    val code: String,
    val name: String
)

object IndianStates {
    val STATES: List<StateInfo> = listOf(
        StateInfo("01", "Jammu and Kashmir"),
        StateInfo("02", "Himachal Pradesh"),
        StateInfo("03", "Punjab"),
        StateInfo("04", "Chandigarh"),
        StateInfo("05", "Uttarakhand"),
        StateInfo("06", "Haryana"),
        StateInfo("07", "Delhi"),
        StateInfo("08", "Rajasthan"),
        StateInfo("09", "Uttar Pradesh"),
        StateInfo("10", "Bihar"),
        StateInfo("11", "Sikkim"),
        StateInfo("12", "Arunachal Pradesh"),
        StateInfo("13", "Nagaland"),
        StateInfo("14", "Manipur"),
        StateInfo("15", "Mizoram"),
        StateInfo("16", "Tripura"),
        StateInfo("17", "Meghalaya"),
        StateInfo("18", "Assam"),
        StateInfo("19", "West Bengal"),
        StateInfo("20", "Jharkhand"),
        StateInfo("21", "Odisha"),
        StateInfo("22", "Chhattisgarh"),
        StateInfo("23", "Madhya Pradesh"),
        StateInfo("24", "Gujarat"),
        StateInfo("25", "Daman and Diu"),
        StateInfo("26", "Dadra and Nagar Haveli"),
        StateInfo("27", "Maharashtra"),
        StateInfo("29", "Karnataka"),
        StateInfo("30", "Goa"),
        StateInfo("31", "Lakshadweep"),
        StateInfo("32", "Kerala"),
        StateInfo("33", "Tamil Nadu"),
        StateInfo("34", "Puducherry"),
        StateInfo("35", "Andaman and Nicobar Islands"),
        StateInfo("36", "Telangana"),
        StateInfo("37", "Andhra Pradesh"),
        StateInfo("38", "Ladakh"),
        StateInfo("97", "Other Territory")
    )

    fun getStateByCode(code: String): StateInfo? {
        val cleanCode = code.trim().padStart(2, '0')
        return STATES.find { it.code == cleanCode }
    }

    fun extractStateCodeFromGstin(gstin: String): String {
        val clean = gstin.trim().uppercase()
        if (clean.length >= 2 && clean.substring(0, 2).all { it.isDigit() }) {
            return clean.substring(0, 2)
        }
        return ""
    }

    fun isValidGstin(gstin: String): Boolean {
        val clean = gstin.trim().uppercase()
        // 15-character Indian GSTIN format: 2 digits + 10 PAN chars + 1 entity num + 1 Z + 1 check digit
        val regex = Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$")
        return regex.matches(clean)
    }
}
