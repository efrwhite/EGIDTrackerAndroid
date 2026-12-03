package com.elizabethwhitebaker.egidtracker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat

/**
 * Base for the Education reading pages. Each page gives its title and builds its content with
 * [heading], [paragraph], [bullets], [image] and [resource]; all of them share one design:
 * ivory text on purple, sized and spaced for easy reading (see Widget.EGIDTracker.Education*).
 */
abstract class EducationPageActivity : AppCompatActivity() {

    @get:StringRes
    protected abstract val pageTitle: Int

    /** Adds the page's content, in reading order. */
    protected abstract fun buildContent()

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_education_page)
        findViewById<TextView>(R.id.educationTitle).setText(pageTitle)
        content = findViewById(R.id.educationContent)
        buildContent()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun styled(style: Int) = TextView(this, null, 0, style).also {
        // Styles from code don't apply layout_* items, so set the top margin from the style here
        it.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(if (style == R.style.Widget_EGIDTracker_EducationHeading) 28 else 12) }
    }

    protected fun heading(@StringRes text: Int) {
        content.addView(styled(R.style.Widget_EGIDTracker_EducationHeading).apply { setText(text) })
    }

    protected fun paragraph(@StringRes text: Int) {
        content.addView(styled(R.style.Widget_EGIDTracker_EducationBody).apply { setText(text) })
    }

    /** A list, each item with a salmon bullet. */
    protected fun bullets(@StringRes vararg items: Int) {
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    .apply { topMargin = dp(10) }
            }
            row.addView(View(this).apply {
                background = ContextCompat.getDrawable(context, R.drawable.education_bullet)
                layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                    topMargin = dp(11) // centred on the first line of 18sp text
                    marginStart = dp(4)
                    marginEnd = dp(14)
                }
            })
            row.addView(styled(R.style.Widget_EGIDTracker_EducationBody).apply {
                setText(item)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            content.addView(row)
        }
    }

    /** A picture on a white card, with an optional caption under it. */
    protected fun image(@DrawableRes picture: Int, @StringRes caption: Int? = null) {
        val card = ImageView(this).apply {
            setImageResource(picture)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = ContextCompat.getDrawable(context, R.drawable.education_image_card)
            clipToOutline = true
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(20) }
            // The caption describes it for screen readers; without one it's decorative
            if (caption != null) contentDescription = HtmlCompat.fromHtml(getString(caption), 0).toString()
            else importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        content.addView(card)
        if (caption != null) {
            content.addView(styled(R.style.Widget_EGIDTracker_EducationCaption).apply {
                text = getText(caption)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
        }
    }

    /** An organization or link: its short name, what it is, and a button that opens it. */
    protected fun resource(name: String, description: String, buttonText: String, onOpen: () -> Unit) {
        val card = layoutInflater.inflate(R.layout.view_education_resource, content, false)
        card.findViewById<TextView>(R.id.resourceName).text = name
        card.findViewById<TextView>(R.id.resourceDescription).text = description
        card.findViewById<Button>(R.id.resourceButton).apply {
            text = buttonText
            contentDescription = "$buttonText: $name"
            setOnClickListener { onOpen() }
        }
        content.addView(card)
    }

    protected fun openWebsite(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "No browser on this phone can open the link.", Toast.LENGTH_SHORT).show()
        }
    }
}
