package com.example.mindcareapp

import com.google.firebase.database.PropertyName

data class Doctor(
    var id: String = "",
    var name: String = "",

    // Handle both "specialty" (American) and "speciality" (British) spellings
    @get:PropertyName("specialty")
    @set:PropertyName("specialty")
    var specialty: String = "",

    var experience: String = "",
    var contact: String = "",
    var rating: Double = 4.8,
    var isOnline: Boolean = true
) {
    // Empty constructor for Firebase
    constructor() : this("", "", "", "", "", 4.8, true)

    // Fallback for "speciality" spelling
    @get:PropertyName("speciality")
    @set:PropertyName("speciality")
    var speciality: String
        get() = specialty
        set(value) { specialty = value }
}

data class ChatMsg(
    var fromUser: Boolean = true,
    var text: String = "",
    var timestamp: Long = System.currentTimeMillis()
) {
    // Empty constructor for Firebase
    constructor() : this(true, "", System.currentTimeMillis())
}