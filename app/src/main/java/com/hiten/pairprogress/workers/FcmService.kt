package com.hiten.pairprogress.workers

import com.google.firebase.messaging.FirebaseMessagingService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FcmService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Future use: social nudges, accountability invites, streak warnings, and AI coaching.
    }
}
