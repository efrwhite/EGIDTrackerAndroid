package com.elizabethwhitebaker.egidtracker

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/*
 * Shared pieces of the light "page" screens (Food Tracker, Medications, Allergens, ...):
 * the purple header, calendar date fields and dashed list boxes.
 */

/** Fills in view_page_header: the title, and an optional action link on the right. */
fun Activity.setupPageHeader(@StringRes title: Int, @StringRes action: Int? = null, onAction: (() -> Unit)? = null) {
    findViewById<TextView>(R.id.pageTitle).setText(title)
    val actionView = findViewById<TextView>(R.id.pageAction)
    if (action != null && onAction != null) {
        actionView.setText(action)
        actionView.visibility = View.VISIBLE
        actionView.setOnClickListener { onAction() }
    }
}

/**
 * A field that shows a date as MM/DD/YYYY and picks it with the month / day / year wheels of
 * DateWheelSheet (typing is disabled). Each screen keeps its own storage format: pass it as
 * [storagePattern] and read/write the stored string with [stored], so existing records keep
 * working. [title] heads the picker.
 */
class DateField(
    private val activity: Activity,
    private val layout: TextInputLayout,
    storagePattern: String = DISPLAY_PATTERN,
    private val allowFuture: Boolean = false,
    private val title: String? = null
) {
    companion object {
        const val DISPLAY_PATTERN = "MM/dd/yyyy"
    }

    private val storageFormat = SimpleDateFormat(storagePattern, Locale.US)
    private val displayFormat = SimpleDateFormat(DISPLAY_PATTERN, Locale.US)

    var date: Date? = null
        set(value) {
            field = value
            layout.editText?.setText(value?.let(displayFormat::format) ?: "")
            if (value != null) layout.error = null
        }

    /** Called after the user picks a date. */
    var onPicked: ((Date) -> Unit)? = null

    /** The date in the screen's storage format, or "" if none is set. */
    var stored: String
        get() = date?.let(storageFormat::format) ?: ""
        set(value) {
            date = value.takeIf { it.isNotBlank() }?.let {
                runCatching { storageFormat.parse(it) }.getOrNull()
                    // Older records may use the display format
                    ?: runCatching { displayFormat.parse(it) }.getOrNull()
            }
        }

    var isEnabled: Boolean
        get() = layout.isEnabled
        set(value) { layout.isEnabled = value }

    init {
        layout.editText?.apply {
            isFocusable = false
            isCursorVisible = false
            setOnClickListener { pick() }
        }
        layout.setEndIconOnClickListener { pick() }
    }

    fun pick() {
        if (!layout.isEnabled) return
        val now = Calendar.getInstance()
        val earliest = (now.clone() as Calendar).apply { add(Calendar.YEAR, -100) }.time
        // Future dates only where they make sense, e.g. a planned medication end date
        val latest = if (allowFuture) (now.clone() as Calendar).apply { add(Calendar.YEAR, 10) }.time else now.time
        DateWheelSheet.show(activity, title ?: activity.getString(R.string.choose_a_date), date, earliest, latest) { picked ->
            date = picked
            onPicked?.invoke(picked)
        }
    }

    /** Shows "Required" under the field when empty; returns whether a date is set. */
    fun requireDate(): Boolean {
        if (date == null) layout.error = activity.getString(R.string.error_required)
        return date != null
    }
}

/** One entry in a dashed list box; without [action]/[onClick] it's display-only. */
data class ListRow(
    val title: String,
    val subtitle: String? = null,
    val action: String? = null,
    /** When set, tapping [action] does this instead of [onClick] (e.g. open vs. Edit). */
    val onAction: (() -> Unit)? = null,
    // Last, so callers' trailing lambda `ListRow(...) { ... }` stays the row's onClick
    val onClick: (() -> Unit)? = null
)

/**
 * Shows [rows] in [rowsContainer] (inside a dashed box), or [emptyView] when there are none.
 */
fun fillList(rowsContainer: ViewGroup, emptyView: View, rows: List<ListRow>) {
    rowsContainer.removeAllViews()
    val inflater = LayoutInflater.from(rowsContainer.context)
    rows.forEach { row ->
        val view = inflater.inflate(R.layout.view_list_row, rowsContainer, false)
        view.findViewById<TextView>(R.id.rowTitle).text = row.title
        view.findViewById<TextView>(R.id.rowSubtitle).apply {
            text = row.subtitle
            visibility = if (row.subtitle.isNullOrBlank()) View.GONE else View.VISIBLE
        }
        view.findViewById<TextView>(R.id.rowAction).apply {
            text = row.action
            visibility = if (row.action.isNullOrBlank()) View.GONE else View.VISIBLE
            row.onAction?.let { onAction ->
                setOnClickListener { onAction() }
                contentDescription = "${row.action} ${row.title}"
            }
        }
        row.onClick?.let { onClick -> view.setOnClickListener { onClick() } }
        rowsContainer.addView(view)
    }
    rowsContainer.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
    emptyView.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
}

/**
 * The selected child's id. If none is selected (e.g. Add Child was skipped at sign-up), explains
 * that this screen needs a child, offers to add one, closes the screen and returns null:
 * `val childId = requireSelectedChild() ?: return`.
 */
fun Activity.requireSelectedChild(): String? {
    CurrentChild.getId(this)?.let { return it }
    showAddChildFirst { finish() }
    return null
}

/** "Add your child first" dialog; [onNotAdded] runs when the user cancels instead. */
fun Activity.showAddChildFirst(onNotAdded: () -> Unit = {}) {
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.no_child_title)
        .setMessage(R.string.no_child_message)
        .setPositiveButton(R.string.add_a_child) { _, _ ->
            startActivity(Intent(this, AddChildActivity::class.java))
            if (this !is HomeActivity) finish()
        }
        .setNegativeButton(R.string.cancel) { _, _ -> onNotAdded() }
        .setOnCancelListener { onNotAdded() }
        .show()
}
