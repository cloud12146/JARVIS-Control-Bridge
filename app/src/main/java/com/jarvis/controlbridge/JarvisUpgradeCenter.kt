package com.jarvis.controlbridge
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject

/** Five integrated JARVIS extensions. Diagnostics stay on-device. */
object JarvisUpgradeCenter {
    fun show(activity: Activity) {
        val choices = arrayOf("1. Command Center — system overview", "2. Security Shield — permission audit", "3. Location Intelligence — Maps & nearby", "4. Predictive Intelligence — next-step suggestions", "5. Desktop & Smart Home — pairing status")
        AlertDialog.Builder(activity).setTitle("JARVIS 2.0 • Upgrade Center")
            .setItems(choices) { _, which -> when (which) {
                0 -> commandCenter(activity)
                1 -> securityShield(activity)
                2 -> locationIntelligence(activity)
                3 -> predictiveIntelligence(activity)
                4 -> devicePairing(activity)
            }}.setNegativeButton("Close", null).show()
    }
    private fun commandCenter(a: Activity) {
        val h = history(a)
        val success = (0 until h.length()).count { h.optJSONObject(it)?.optBoolean("success") == true }
        val mission = runCatching { JSONObject(a.getSharedPreferences("jarvis_mission_state", Context.MODE_PRIVATE).getString("current", "{}") ?: "{}") }.getOrElse { JSONObject() }
        val facts = runCatching { JSONArray(a.getSharedPreferences("jarvis_memory", Context.MODE_PRIVATE).getString("facts", "[]")).length() }.getOrDefault(0)
        val configured = !runCatching { SecretStore.getGroqKey(a) }.getOrNull().isNullOrBlank()
        val body = """
            JARVIS 2.0 COMMAND CENTER
            AI provider: \${if (configured) "Configured" else "Not configured"}
            Voice: Android speech + selected device TTS
            Local bridge: 127.0.0.1:\${BridgeServer.PORT}
            Screen service: \${if (JarvisAccessibilityService.instance != null) "Connected" else "Not connected"}
            Saved actions: \${h.length()} (successful: $success)
            Saved-memory notes: $facts
            Last mission: \${mission.optString("state", "Not started")} (\${mission.optInt("completed")}/\${mission.optInt("total")})
            Status is read locally; this is not background monitoring.
        """.trimIndent()
        AlertDialog.Builder(a).setTitle("Command Center").setMessage(body).setPositiveButton("Close", null).show()
    }
    private fun securityShield(a: Activity) {
        val info = if (Build.VERSION.SDK_INT >= 33) a.packageManager.getPackageInfo(a.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_PERMISSIONS.toLong())) else {
            @Suppress("DEPRECATION")
            a.packageManager.getPackageInfo(a.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
        }
        val lines = (info.requestedPermissions ?: emptyArray()).map { p ->
            (if (a.checkSelfPermission(p) == android.content.pm.PackageManager.PERMISSION_GRANTED) "GRANTED  " else "NOT GRANTED  ") + p.substringAfterLast(".")
        }
        val body = "ON-DEVICE PERMISSION AUDIT\n\nThis checks JARVIS permissions only; it does not scan other apps or claim antivirus protection.\n\n" + lines.joinToString("\n") + "\n\nBridge policy: localhost-only, random bearer token. Calls/SMS are handed to system apps; they are not silently sent."
        AlertDialog.Builder(a).setTitle("Security Shield").setMessage(body)
            .setPositiveButton("Android app settings") { _, _ -> a.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.packageName))) }
            .setNegativeButton("Close", null).show()
    }
    private fun locationIntelligence(a: Activity) {
        AlertDialog.Builder(a).setTitle("Location Intelligence")
            .setMessage("Nearby searches and routes open in Google Maps. Maps uses the phone's own location settings; JARVIS does not send location to its AI provider here.")
            .setPositiveButton("Find nearby places") { _, _ ->
                val i = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=services+near+me")).setPackage("com.google.android.apps.maps")
                if (i.resolveActivity(a.packageManager) != null) a.startActivity(i) else a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/services+near+me")))
            }.setNeutralButton("Open route planner") { _, _ -> a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1"))) }
            .setNegativeButton("Close", null).show()
    }
    private fun predictiveIntelligence(a: Activity) {
        val h = history(a)
        val counts = linkedMapOf<String, Int>()
        for (i in 0 until h.length()) {
            val request = h.optJSONObject(i)?.optString("request").orEmpty().trim()
            if (request.isNotBlank() && request != "MISSION") { val k = request.lowercase().take(70); counts[k] = (counts[k] ?: 0) + 1 }
        }
        val repeated = counts.entries.filter { it.value >= 2 }.sortedByDescending { it.value }.take(5)
        val body = buildString {
            append("PREDICTIVE INTELLIGENCE • LOCAL ONLY\n\nSuggestions use only repeated entries in JARVIS action history; no hidden tracking or automatic actions.\n\n")
            if (repeated.isEmpty()) append("Not enough repeated action history yet. Recurring tasks may appear here as you use JARVIS.")
            else { append("REPEATED TASKS\n"); repeated.forEach { append("• ").append(it.key).append(" — ").append(it.value).append(" times\n") }; append("\nConsider creating reminders for recurring tasks.") }
        }
        AlertDialog.Builder(a).setTitle("Predictive Intelligence").setMessage(body).setPositiveButton("Close", null).show()
    }
    private fun devicePairing(a: Activity) {
        val body = """
            DESKTOP & SMART-HOME PAIRING
            Current bridge: 127.0.0.1:\${BridgeServer.PORT}
            Network exposure: disabled (loopback only)
            Pairing token: stored privately on this phone
            External computers, speakers, lights and hubs are not yet paired or controllable in this build. Keeping the bridge local avoids exposing a control surface on the network.
            A future companion requires mutual device authentication, encrypted transport and per-device approvals.
        """.trimIndent()
        AlertDialog.Builder(a).setTitle("Device Pairing").setMessage(body).setPositiveButton("Close", null).show()
    }
    private fun history(a: Activity): JSONArray = runCatching { JSONArray(a.getSharedPreferences("jarvis_action_history", Context.MODE_PRIVATE).getString("items", "[]")) }.getOrElse { JSONArray() }
}
