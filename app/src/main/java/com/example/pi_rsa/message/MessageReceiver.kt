package com.example.pi_rsa.message

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Telephony
import android.telephony.SmsMessage
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * BroadcastReceiver responsible for handling incoming SMS messages.
 * Extracts message details and broadcasts an intent to notify other components.
 */
class MessageReceiver : BroadcastReceiver() {

    /**
     * Called when an SMS message is received.
     *
     * @param context The application context.
     * @param intent The intent containing the received SMS data.
     */
    override fun onReceive(context: Context, intent: Intent) {
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION == intent.action) {
            val bundle: Bundle? = intent.extras
            if (bundle != null) {
                val pdus = bundle.get("pdus") as Array<*>
                val messages: MutableList<SmsMessage> = mutableListOf()

                for (pdu in pdus) {
                    val format = bundle.getString("format")
                    val sms = SmsMessage.createFromPdu(pdu as ByteArray, format)
                    messages.add(sms)
                }

                for (message in messages) {
                    val sender = message.displayOriginatingAddress
                    val body = message.messageBody
                    val timestamp = message.timestampMillis

                    // Create an intent to notify other components of the received message
                    val smsIntent = Intent("SMS_RECEIVED_ACTION")
                    smsIntent.putExtra("sender", sender)
                    smsIntent.putExtra("message", body)
                    smsIntent.putExtra("timestamp", timestamp)

                    // Broadcast the received SMS message locally
                    LocalBroadcastManager.getInstance(context).sendBroadcast(smsIntent)
                    }
                }
            }
        }
    }



