package com.saveetha.rentmate

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.saveetha.rentmate.network.ApiResponse
import com.saveetha.rentmate.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Profile Data Model
data class ProfileData(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val location: String,
    val companyName: String,
    val bio: String,
    val title: String,
    val emailNotifications: Boolean,
    val smsAlerts: Boolean,
    val weeklyReports: Boolean
)

// Singleton Profile Repository
object ProfileRepository {
    private var prefs: SharedPreferences? = null

    private var _profile by mutableStateOf(
        ProfileData(
            fullName = "",
            email = "",
            phoneNumber = "",
            location = "",
            companyName = "",
            bio = "",
            title = "",
            emailNotifications = true,
            smsAlerts = true,
            weeklyReports = false
        )
    )
    
    val profile: ProfileData get() = _profile

    fun init(context: Context) {
        prefs = context.getSharedPreferences("lister_profile", Context.MODE_PRIVATE)
        loadFromPrefs()
    }

    private fun loadFromPrefs() {
        prefs?.let { p ->
            _profile = ProfileData(
                fullName = p.getString("fullName", "") ?: "",
                email = p.getString("email", "") ?: "",
                phoneNumber = p.getString("phoneNumber", "") ?: "",
                location = p.getString("location", "") ?: "",
                companyName = p.getString("companyName", "") ?: "",
                bio = p.getString("bio", "") ?: "",
                title = p.getString("title", "") ?: "",
                emailNotifications = p.getBoolean("emailNotifications", true),
                smsAlerts = p.getBoolean("smsAlerts", true),
                weeklyReports = p.getBoolean("weeklyReports", false)
            )
        }
    }
    
    fun updateProfile(newProfile: ProfileData, token: String? = null) {
        _profile = newProfile
        prefs?.edit()?.apply {
            putString("fullName", newProfile.fullName)
            putString("email", newProfile.email)
            putString("phoneNumber", newProfile.phoneNumber)
            putString("location", newProfile.location)
            putString("companyName", newProfile.companyName)
            putString("bio", newProfile.bio)
            putString("title", newProfile.title)
            putBoolean("emailNotifications", newProfile.emailNotifications)
            putBoolean("smsAlerts", newProfile.smsAlerts)
            putBoolean("weeklyReports", newProfile.weeklyReports)
            apply()
        }

        // Push to backend if token is available
        token?.let { currentToken ->
            val requestMap = mapOf(
                "name" to newProfile.fullName,
                "email" to newProfile.email,
                "phone" to newProfile.phoneNumber,
                "location" to newProfile.location,
                "companyName" to newProfile.companyName,
                "bio" to newProfile.bio,
                "title" to newProfile.title
            )
            RetrofitClient.instance.updateProfile("Bearer $currentToken", requestMap)
                .enqueue(object : Callback<ApiResponse<Unit>> {
                    override fun onResponse(call: Call<ApiResponse<Unit>>, response: Response<ApiResponse<Unit>>) {
                        Log.d("ProfileRepo", "Lister profile updated successfully on backend")
                    }
                    override fun onFailure(call: Call<ApiResponse<Unit>>, t: Throwable) {
                        Log.e("ProfileRepo", "Failed to update lister profile", t)
                    }
                })
        }
    }
    
    fun updateNotificationSettings(
        emailNotifications: Boolean? = null,
        smsAlerts: Boolean? = null,
        weeklyReports: Boolean? = null,
        token: String? = null
    ) {
        val updatedProfile = _profile.copy(
            emailNotifications = emailNotifications ?: _profile.emailNotifications,
            smsAlerts = smsAlerts ?: _profile.smsAlerts,
            weeklyReports = weeklyReports ?: _profile.weeklyReports
        )
        updateProfile(updatedProfile, token)
    }
}

// Renter Profile Data Model
data class RenterProfileData(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val age: String,
    val gender: String,
    val occupation: String,
    val location: String,
    val bio: String
)

object RenterProfileRepository {
    private var prefs: SharedPreferences? = null

    private var _profile by mutableStateOf(
        RenterProfileData(
            fullName = "",
            email = "",
            phoneNumber = "",
            age = "",
            gender = "Select",
            occupation = "",
            location = "",
            bio = ""
        )
    )

    val profile: RenterProfileData get() = _profile

    fun init(context: Context) {
        prefs = context.getSharedPreferences("renter_profile", Context.MODE_PRIVATE)
        loadFromPrefs()
    }

    private fun loadFromPrefs() {
        prefs?.let { p ->
            _profile = RenterProfileData(
                fullName = p.getString("fullName", "") ?: "",
                email = p.getString("email", "") ?: "",
                phoneNumber = p.getString("phoneNumber", "") ?: "",
                age = p.getString("age", "") ?: "",
                gender = p.getString("gender", "Select") ?: "Select",
                occupation = p.getString("occupation", "") ?: "",
                location = p.getString("location", "") ?: "",
                bio = p.getString("bio", "") ?: ""
            )
        }
    }

    fun updateProfile(newProfile: RenterProfileData, token: String? = null) {
        _profile = newProfile
        prefs?.edit()?.apply {
            putString("fullName", newProfile.fullName)
            putString("email", newProfile.email)
            putString("phoneNumber", newProfile.phoneNumber)
            putString("age", newProfile.age)
            putString("gender", newProfile.gender)
            putString("occupation", newProfile.occupation)
            putString("location", newProfile.location)
            putString("bio", newProfile.bio)
            apply()
        }

        // Push to backend if token is available
        token?.let { currentToken ->
            val requestMap = mapOf(
                "name" to newProfile.fullName,
                "email" to newProfile.email,
                "phone" to newProfile.phoneNumber,
                "age" to newProfile.age,
                "gender" to newProfile.gender,
                "occupation" to newProfile.occupation,
                "location" to newProfile.location,
                "bio" to newProfile.bio
            )
            RetrofitClient.instance.updateProfile("Bearer $currentToken", requestMap)
                .enqueue(object : Callback<ApiResponse<Unit>> {
                    override fun onResponse(call: Call<ApiResponse<Unit>>, response: Response<ApiResponse<Unit>>) {
                        Log.d("RenterProfileRepo", "Profile updated successfully on backend")
                    }
                    override fun onFailure(call: Call<ApiResponse<Unit>>, t: Throwable) {
                        Log.e("RenterProfileRepo", "Failed to update profile", t)
                    }
                })
        }
    }
}
