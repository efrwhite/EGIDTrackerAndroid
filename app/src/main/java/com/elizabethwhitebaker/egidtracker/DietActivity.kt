package com.elizabethwhitebaker.egidtracker

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/**
 * The selected child's elimination diet (PlanActivity opens the subclass matching their diet):
 * the food groups to avoid, each opening to show its foods, and a search across all of them.
 * [diet] is 1, 2, 4 or 6, or 0 for no diet.
 */
abstract class DietActivity : AppCompatActivity() {

    protected abstract val diet: Int

    /** A group's card, its foods' chips, and whether it's open. */
    private class GroupView(val group: FoodGroup, val card: View, val chips: ChipGroup, val chevron: ImageView) {
        var open = false
    }

    private val groupViews = mutableListOf<GroupView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diet)
        setupPageHeader(R.string.diet_title)
        val childId = requireSelectedChild() ?: return // needs a child; offers to add one
        val childName = CurrentChild.getName(this)?.takeIf { it.isNotBlank() } ?: getString(R.string.your_child)

        val groups = DietFoods.groupsFor(diet)
        findViewById<TextView>(R.id.dietName).setText(when (diet) {
            1 -> R.string.diet_name_1
            2 -> R.string.diet_name_2
            4 -> R.string.diet_name_4
            6 -> R.string.diet_name_6
            else -> R.string.diet_name_none
        })
        findViewById<TextView>(R.id.dietDescription).text =
            if (groups.isEmpty()) getString(R.string.diet_none_description, childName)
            else resources.getQuantityString(R.plurals.diet_description, groups.size, childName, groups.size)

        if (groups.isEmpty()) {
            findViewById<View>(R.id.foodsSection).visibility = View.GONE
            findViewById<View>(R.id.editProfileButton).apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    startActivity(Intent(this@DietActivity, AddChildActivity::class.java)
                        .putExtra(AddChildActivity.EXTRA_CHILD_ID, childId))
                }
            }
        } else {
            val container = findViewById<LinearLayout>(R.id.groups)
            groups.forEach { addGroup(container, it) }
            // With a single group there's nothing to choose between, so show its foods
            if (groupViews.size == 1) setOpen(groupViews[0], true)
            findViewById<TextView>(R.id.searchField).doAfterTextChanged { search(it.toString()) }
        }

        findViewById<View>(R.id.allergiesButton).setOnClickListener {
            startActivity(Intent(this, AllergiesActivity::class.java))
        }
    }

    private fun addGroup(container: LinearLayout, group: FoodGroup) {
        val card = layoutInflater.inflate(R.layout.view_food_group, container, false)
        card.findViewById<TextView>(R.id.groupName).setText(group.name)
        card.findViewById<TextView>(R.id.groupCount).text =
            resources.getQuantityString(R.plurals.food_count, group.foods.size, group.foods.size)
        val view = GroupView(group, card, card.findViewById(R.id.groupFoods), card.findViewById(R.id.groupChevron))
        group.foods.forEach { view.chips.addView(foodChip(getString(it))) }
        card.findViewById<View>(R.id.groupHeader).setOnClickListener { setOpen(view, !view.open) }
        groupViews += view
        setOpen(view, false)
        container.addView(card)
    }

    private fun foodChip(name: String) = Chip(this).apply {
        text = name
        isClickable = false
        isCheckable = false
        textSize = 15f
        typeface = ResourcesCompat.getFont(context, R.font.lato_regular)
        setTextColor(ContextCompat.getColor(context, R.color.deepPurple))
        chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.chipLavender))
        chipStrokeWidth = 0f
    }

    private fun setOpen(view: GroupView, open: Boolean) {
        view.open = open
        view.chips.visibility = if (open) View.VISIBLE else View.GONE
        view.chevron.animate().rotation(if (open) 180f else 0f).setDuration(150).start()
        view.card.findViewById<View>(R.id.groupHeader).contentDescription =
            "${getString(view.group.name)}, ${view.card.findViewById<TextView>(R.id.groupCount).text}. " +
                getString(if (open) R.string.hide_foods else R.string.show_foods)
    }

    /** Shows only foods matching [query], opening the groups they're in; empty shows everything. */
    private fun search(query: String) {
        val q = query.trim().lowercase()
        val result = findViewById<TextView>(R.id.searchResult)
        val matchedGroups = mutableListOf<String>()
        groupViews.forEach { view ->
            var groupMatches = 0
            for (i in 0 until view.chips.childCount) {
                val chip = view.chips.getChildAt(i) as Chip
                val matches = q.isEmpty() || chip.text.toString().lowercase().contains(q)
                chip.visibility = if (matches) View.VISIBLE else View.GONE
                // Matches stand out in salmon
                chip.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(this,
                    if (q.isNotEmpty() && matches) R.color.lightSalmon else R.color.chipLavender))
                if (matches) groupMatches++
            }
            if (q.isEmpty()) {
                view.card.visibility = View.VISIBLE
                setOpen(view, groupViews.size == 1)
            } else {
                view.card.visibility = if (groupMatches > 0) View.VISIBLE else View.GONE
                if (groupMatches > 0) {
                    setOpen(view, true)
                    matchedGroups += getString(view.group.name)
                }
            }
        }
        result.visibility = if (q.isEmpty()) View.GONE else View.VISIBLE
        result.text = if (matchedGroups.isEmpty()) getString(R.string.diet_not_found)
            else getString(R.string.diet_found_in, joinNames(matchedGroups))
        // Dark text for readability; the matching foods themselves are highlighted in salmon
        result.setTextColor(ContextCompat.getColor(this, if (matchedGroups.isEmpty()) R.color.mutedPurple else R.color.deepPurple))
    }

    /** "Dairy", "Dairy and Gluten", "Dairy, Gluten and Egg" */
    private fun joinNames(names: List<String>) =
        if (names.size == 1) names[0] else names.dropLast(1).joinToString(", ") + " and " + names.last()
}
