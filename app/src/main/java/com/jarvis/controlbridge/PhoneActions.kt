package com.jarvis.controlbridge

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract

/**
 * Permission-gated helpers for user-requested contact lookup and communication.
 * Calls open the dialer; messages open the SMS composer. Nothing is sent silently.
 */
object PhoneActions {
    data class ContactMatch(val name: String, val phone: String)

    fun findContacts(context: Context, query: String, limit: Int = 10): List<ContactMatch> {
        require(query.isNotBlank() && query.length <= 100)
        require(limit in 1..50)
        val resolver = context.contentResolver
        val results = mutableListOf<ContactMatch>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
        val args = arrayOf("%${query.trim()}%")
        resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            selection,
            args,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val phoneIndex = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext() && results.size < limit) {
                val name = cursor.getString(nameIndex) ?: continue
                val phone = cursor.getString(phoneIndex) ?: continue
                results += ContactMatch(name, phone)
            }
        }
        return results
    }

    fun openDialer(context: Context, phone: String) {
        require(phone.length in 3..40)
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openSmsComposer(context: Context, phone: String, message: String) {
        require(phone.length in 3..40)
        require(message.isNotBlank() && message.length <= 4000)
        val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", phone, null))
            .putExtra("sms_body", message)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
