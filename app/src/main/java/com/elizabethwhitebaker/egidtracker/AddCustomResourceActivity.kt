package com.elizabethwhitebaker.egidtracker

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

/** Adds a saved link, or edits / deletes one (extra: resourceId). */
class AddCustomResourceActivity : AppCompatActivity() {

    private lateinit var nameLayout: TextInputLayout
    private lateinit var urlLayout: TextInputLayout
    private lateinit var nameField: EditText
    private lateinit var urlField: EditText
    private lateinit var notesField: EditText
    private lateinit var saveButton: Button

    private val resourceId by lazy { intent.getStringExtra("resourceId") }
    private val links = Firebase.firestore.collection("CustomResources")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_custom_resource)
        setupPageHeader(if (resourceId == null) R.string.add_resource_title else R.string.edit_resource_title)

        nameLayout = findViewById(R.id.nameLayout)
        urlLayout = findViewById(R.id.urlLayout)
        nameField = findViewById(R.id.nameField)
        urlField = findViewById(R.id.urlField)
        notesField = findViewById(R.id.notesField)
        saveButton = findViewById(R.id.saveButton)

        nameField.doAfterTextChanged { nameLayout.error = null }
        urlField.doAfterTextChanged { urlLayout.error = null }
        saveButton.setOnClickListener { save() }

        resourceId?.let { id ->
            load(id)
            findViewById<View>(R.id.deleteButton).apply {
                visibility = View.VISIBLE
                setOnClickListener { confirmDelete(id) }
            }
        }
    }

    private fun load(id: String) {
        links.document(id).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    Toast.makeText(this, "Link not found.", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                nameField.setText(doc.getString("title"))
                urlField.setText(doc.getString("url"))
                notesField.setText(doc.getString("notes"))
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load the link: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun save() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val title = nameField.text.toString().trim()
        val url = CustomResourcesActivity.normalizeUrl(urlField.text.toString())
        if (title.isEmpty()) nameLayout.error = getString(R.string.error_required)
        if (url == null) urlLayout.error = getString(
            if (urlField.text.isNullOrBlank()) R.string.error_required else R.string.error_invalid_url)
        if (title.isEmpty() || url == null) return

        val data = hashMapOf(
            "title" to title,
            "url" to url,
            "notes" to notesField.text.toString().trim(),
            "userId" to uid
        )
        val ref = resourceId?.let { links.document(it) } ?: links.document()
        saveButton.isEnabled = false
        awaitSave(ref.set(data),
            onSaved = { queued ->
                toastSaved("Link saved", queued)
                finish()
            },
            onFailed = { e ->
                saveButton.isEnabled = true
                Toast.makeText(this, "Failed to save the link: ${e.message}", Toast.LENGTH_SHORT).show()
            })
    }

    private fun confirmDelete(id: String) {
        val name = nameField.text.toString().trim().ifEmpty { getString(R.string.edit_resource_title) }
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.delete_resource_title, name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                awaitSave(links.document(id).delete(),
                    onSaved = { queued ->
                        toastSaved("Link deleted", queued)
                        finish()
                    },
                    onFailed = { e ->
                        Toast.makeText(this, "Failed to delete the link: ${e.message}", Toast.LENGTH_SHORT).show()
                    })
            }
            .show()
    }
}
