package com.example.mindcareapp

import android.util.Log
import android.util.Patterns
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class FirebaseManager private constructor() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: DatabaseReference = FirebaseDatabase.getInstance().reference

    companion object {
        @Volatile private var INSTANCE: FirebaseManager? = null
        private const val TAG = "FirebaseManager"

        fun getInstance(): FirebaseManager {
            return INSTANCE ?: synchronized(this) {
                val instance = FirebaseManager()
                INSTANCE = instance
                instance
            }
        }
    }

    fun signUp(email: String, password: String, callback: (Boolean, String?) -> Unit) {
        val cleanEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            callback(false, "Invalid email format")
            return
        }
        if (password.length < 6) {
            callback(false, "Password must be at least 6 characters")
            return
        }

        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Signup successful")
                    callback(true, null)
                } else {
                    Log.e(TAG, "Signup failed", task.exception)
                    callback(false, task.exception?.localizedMessage)
                }
            }
    }

    fun signIn(email: String, password: String, callback: (Boolean, String?) -> Unit) {
        val cleanEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            callback(false, "Invalid email format")
            return
        }
        if (password.isEmpty()) {
            callback(false, "Password cannot be empty")
            return
        }

        auth.signInWithEmailAndPassword(cleanEmail, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Signin successful")
                    callback(true, null)
                } else {
                    Log.e(TAG, "Signin failed", task.exception)
                    callback(false, task.exception?.localizedMessage)
                }
            }
    }

    fun getCurrentUid(): String? = auth.currentUser?.uid

    fun fetchDoctors(callback: (List<Doctor>) -> Unit) {
        Log.d(TAG, "Fetching doctors from Firebase...")

        db.child("doctors")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    Log.d(TAG, "DataSnapshot received: ${snapshot.childrenCount} children")

                    val list = mutableListOf<Doctor>()

                    if (!snapshot.exists()) {
                        Log.w(TAG, "No 'doctors' node found in database")
                        callback(emptyList())
                        return
                    }

                    for (child in snapshot.children) {
                        val key = child.key
                        Log.d(TAG, "Processing doctor with key: $key")

                        try {
                            // Try direct parsing first
                            val doctor = child.getValue(Doctor::class.java)

                            if (doctor != null) {
                                doctor.id = key ?: ""

                                // Manual check for specialty field (handle both spellings)
                                val specialtyValue = child.child("specialty").getValue(String::class.java)
                                    ?: child.child("speciality").getValue(String::class.java)
                                    ?: ""

                                if (specialtyValue.isNotBlank()) {
                                    doctor.specialty = specialtyValue
                                }

                                Log.d(TAG, "✅ Doctor parsed:")
                                Log.d(TAG, "   - Name: ${doctor.name}")
                                Log.d(TAG, "   - Specialty from DB: '$specialtyValue'")
                                Log.d(TAG, "   - Specialty in object: '${doctor.specialty}'")
                                Log.d(TAG, "   - ID: ${doctor.id}")

                                list.add(doctor)
                            } else {
                                // Fallback: Manual mapping
                                Log.w(TAG, "Direct parsing failed, trying manual mapping for key: $key")

                                val name = child.child("name").getValue(String::class.java) ?: ""
                                // Try both spellings
                                val specialty = child.child("specialty").getValue(String::class.java)
                                    ?: child.child("speciality").getValue(String::class.java)
                                    ?: ""
                                val experience = child.child("experience").getValue(String::class.java) ?: ""
                                val contact = child.child("contact").getValue(String::class.java) ?: ""
                                val rating = child.child("rating").getValue(Double::class.java) ?: 4.8
                                val isOnline = child.child("isOnline").getValue(Boolean::class.java) ?: true

                                Log.d(TAG, "Manual mapping - Specialty found: '$specialty'")

                                val manualDoctor = Doctor(
                                    id = key ?: "",
                                    name = name,
                                    specialty = specialty,
                                    experience = experience,
                                    contact = contact,
                                    rating = rating,
                                    isOnline = isOnline
                                )

                                if (manualDoctor.name.isNotBlank()) {
                                    Log.d(TAG, "✅ Manual doctor parsed: ${manualDoctor.name}, specialty: '${manualDoctor.specialty}'")
                                    list.add(manualDoctor)
                                }
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "❌ Error parsing doctor with key: $key", e)
                        }
                    }

                    val sorted = list.sortedWith(
                        compareByDescending<Doctor> { it.isOnline }.thenBy { it.name.lowercase() }
                    )

                    Log.d(TAG, "✅ Total doctors fetched: ${sorted.size}")
                    callback(sorted)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "❌ Failed to fetch doctors: ${error.message}", error.toException())
                    callback(emptyList())
                }
            })
    }

    fun sendMessageToDoctor(docId: String, message: ChatMsg) {
        val uid = getCurrentUid() ?: return
        db.child("chats").child(docId).child(uid).push().setValue(message)
            .addOnSuccessListener { Log.d(TAG, "Message sent to doctor: $docId") }
            .addOnFailureListener { e -> Log.e(TAG, "Failed to send message", e) }
    }

    fun observeDoctorChat(docId: String, onNew: (List<ChatMsg>) -> Unit) {
        val uid = getCurrentUid() ?: return
        db.child("chats").child(docId).child(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<ChatMsg>()
                    for (c in snapshot.children) {
                        c.getValue(ChatMsg::class.java)?.let { list.add(it) }
                    }
                    onNew(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "Chat observation cancelled", error.toException())
                }
            })
    }
}