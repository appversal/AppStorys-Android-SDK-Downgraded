package com.example.carousal

import android.app.Application
// import android.app.NotificationChannel   // NOTIFICATIONS DISABLED
// import android.app.NotificationManager   // NOTIFICATIONS DISABLED
import android.content.Context
import android.os.Build
// import android.util.Log   // NOTIFICATIONS DISABLED
import androidx.annotation.RequiresApi
import com.appversal.appstorys.AppStorys
// import com.google.firebase.messaging.FirebaseMessaging   // NOTIFICATIONS DISABLED
import com.example.carousal.deeplink.LinkRequest
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import java.util.UUID

class App : Application() {

    // Buffered: a link that arrives before the UI exists (cold start) waits here.
    // Channel, not StateFlow: each link is delivered once, and the same link twice is two events.
    private val links = Channel<LinkRequest>(Channel.BUFFERED)
    val pendingLinks = links.receiveAsFlow()

    val isLoggedIn = MutableStateFlow(false)

    fun openLink(raw: String, source: String, params: Map<String, Any?>? = null) {
        links.trySend(LinkRequest(raw, source, params))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()

        val userId = getOrCreateUserId()

        // Initialize CampaignManager with userId and appId
        AppStorys.initialize(
            context = this,
//            appId =  "37ca2d75-8484-4cc1-97ed-d9475ce5a631",
//            accountId = "4e109ac3-be92-4a5c-bbe6-42e6c712ec9a",
            // v3: paste the API key issued from the AppStorys dashboard (never commit a real key — public repo)
            apiKey = "apstr_live_6c3eae31c2cc4e91_7k4s1-3L3wRmBK0EfGUbjeq0DIFm7wA5d9HRFhU4GIA", //prod
//            apiKey = "apstr_live_b964e32da54974c5_JfnGow2Z9mTWhl2zdJkIN0D_4VlAezKQnpLTQ2fQRJM", //dev
//            appId = "f69bdccf-b20f-4938-b39e-7075d76db791",  // dev test
//            accountId = "12a9eac5-94ee-4735-9aa6-b8a94cb8fbbb",  // dev test
            userId = "8b3fff34-41ee-431b-9143-8b4435c7e373",
//            userId = "anirudhsuserid",
//            userId = "001e756sdf27948b",
            navigateToScreen = { route, params -> openLink(route, source = "sdk", params = params) }
        )

        // NOTIFICATIONS DISABLED: uncomment to re-enable push notifications.
        // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        //     val channel = NotificationChannel(
        //         "appstorys_outreach",
        //         "Outreach",
        //         NotificationManager.IMPORTANCE_HIGH
        //     )
        //     val mgr = getSystemService(NotificationManager::class.java)
        //     mgr.createNotificationChannel(channel)
        // }

        // Log.d("FCM_TOKEN", "requesting token...")
        // try {
        //     FirebaseMessaging.getInstance().token
        //         .addOnSuccessListener { token ->
        //             AppStorys.setFirebaseToken(token)
        //             Log.d("FCM_TOKEN", "success: $token")
        //         }
        //         .addOnFailureListener { e ->
        //             Log.w("FCM_TOKEN", "FCM token fetch failed", e)
        //         }
        // } catch (e: Exception) {
        //     Log.e("FCM_TOKEN", "getInstance().token threw synchronously", e)
        // }

        appStorys = AppStorys
    }

    private fun getOrCreateUserId(): String {
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val existingUserId = prefs.getString("appstorys_user_id", null)
        return if (existingUserId != null) {
            existingUserId
        } else {
            val newUserId = UUID.randomUUID().toString()
            prefs.edit().putString("appstorys_user_id", newUserId).apply()
            newUserId
        }
    }


    companion object {
        lateinit var appStorys: AppStorys
            private set
    }
}
