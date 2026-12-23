package com.elizabethwhitebaker.egidtracker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

/** The account's own saved links (CustomResources, by userId). Tap to open; Edit to change. */
class CustomResourcesActivity : AppCompatActivity() {

    companion object {
        /** "apfed.org" -> "https://apfed.org"; a valid web address, or null. */
        fun normalizeUrl(input: String): String? {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return null
            val withScheme = if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://").containsMatchIn(trimmed)) trimmed else "https://$trimmed"
            return withScheme.takeIf { Patterns.WEB_URL.matcher(it).matches() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_resources)
        setupPageHeader(R.string.your_resources_title)

        findViewById<View>(R.id.addResourceButton).setOnClickListener {
            startActivity(Intent(this, AddCustomResourceActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadResources() // also picks up changes made in AddCustomResourceActivity
    }

    private fun loadResources() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        Firebase.firestore.collection("CustomResources")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { docs ->
                val rows = docs.documents
                    .sortedBy { it.getString("title").orEmpty().lowercase() }
                    .map { doc ->
                        val title = doc.getString("title").orEmpty().ifBlank { "Untitled link" }
                        val url = doc.getString("url").orEmpty()
                        // e.g. "apfed.org · Support groups near us"
                        val site = normalizeUrl(url)?.let { Uri.parse(it).host?.removePrefix("www.") }
                        val notes = doc.getString("notes")?.lineSequence()?.firstOrNull()?.takeIf { it.isNotBlank() }
                        ListRow(title, listOfNotNull(site, notes).joinToString(" · ").ifEmpty { null },
                            getString(R.string.edit),
                            onAction = {
                                startActivity(Intent(this, AddCustomResourceActivity::class.java)
                                    .putExtra("resourceId", doc.id))
                            }) { open(url) }
                    }
                fillList(findViewById<LinearLayout>(R.id.resourceRows), findViewById(R.id.resourcesEmpty), rows)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load your links: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun open(url: String) {
        val address = normalizeUrl(url)
        if (address == null) {
            Toast.makeText(this, "This link's address isn't valid. Tap Edit to fix it.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)))
        } catch (e: Exception) {
            Toast.makeText(this, "No browser on this phone can open the link.", Toast.LENGTH_SHORT).show()
        }
    }
}
