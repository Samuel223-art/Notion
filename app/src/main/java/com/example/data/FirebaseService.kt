package com.example.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Firebase

object FirebaseService {
    fun initialize(context: Context) {
        val options = FirebaseOptions.Builder()
            .setApiKey("AIzaSyA8TptV1xahItjFpexfqB1OtEZ71DtaogA")
            .setApplicationId("1:1028474173381:web:6e2925596d3d8a58af7dac")
            .setProjectId("money-d9517")
            .setDatabaseUrl("https://money-d9517-default-rtdb.firebaseio.com")
            .setStorageBucket("money-d9517.firebasestorage.app")
            .build()

        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context, options)
        }
    }

    val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()
}
