package com.elizabethwhitebaker.egidtracker

import android.app.Activity
import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * One scrolling wheel of values (month, day or year) that snaps to the row in the middle.
 * Rows fade and shrink away from the middle; a tick plays as each value passes; tapping a
 * row scrolls to it. [onSelected] fires once the wheel settles.
 */
class DateWheelPicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : RecyclerView(context, attrs) {

    companion object {
        private const val VISIBLE_ROWS = 5
    }

    private val rowHeight = (44 * resources.displayMetrics.density).toInt()
    private val wheelAdapter = WheelAdapter()

    var items: List<String> = emptyList()
        set(value) {
            field = value
            wheelAdapter.notifyDataSetChanged()
        }

    /** Rows that can't be chosen (e.g. future dates) are drawn faded. */
    var isAllowed: (Int) -> Boolean = { true }
        set(value) {
            field = value
            post { styleRows() }
        }

    var onSelected: ((Int) -> Unit)? = null

    var selectedIndex = 0
        private set
    private var tickedIndex = -1

    private val boldFont: Typeface? = ResourcesCompat.getFont(context, R.font.lato_bold)
    private val regularFont: Typeface? = ResourcesCompat.getFont(context, R.font.lato_regular)

    init {
        layoutManager = LinearLayoutManager(context)
        adapter = wheelAdapter
        // Room above and below, so the first and last values can reach the middle
        setPadding(0, rowHeight * (VISIBLE_ROWS / 2), 0, rowHeight * (VISIBLE_ROWS / 2))
        clipToPadding = false
        overScrollMode = OVER_SCROLL_NEVER
        isVerticalScrollBarEnabled = false
        LinearSnapHelper().attachToRecyclerView(this)

        addOnScrollListener(object : OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                styleRows()
                val centre = centreIndex()
                if (centre != tickedIndex && centre != NO_POSITION) {
                    if (tickedIndex != -1) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    tickedIndex = centre
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState != SCROLL_STATE_IDLE) return
                val centre = centreIndex()
                if (centre != NO_POSITION && centre != selectedIndex) {
                    selectedIndex = centre
                    onSelected?.invoke(centre)
                }
            }
        })
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(rowHeight * VISIBLE_ROWS, MeasureSpec.EXACTLY))
    }

    /** Moves to [index]; [animate] scrolls there, otherwise it jumps. Doesn't call [onSelected]. */
    fun select(index: Int, animate: Boolean = false) {
        val target = index.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        selectedIndex = target
        tickedIndex = target
        scrollTo(target, animate)
    }

    /**
     * Scrolls so [target] is in the middle. Unlike [select], the new value counts as the
     * user's choice: [onSelected] fires once the wheel settles (used when a row is tapped).
     */
    private fun scrollTo(target: Int, animate: Boolean) {
        // Right after the values change (e.g. a month with fewer days), rows have no position
        // yet, so the distance to animate can't be measured: jump instead
        if (animate && isLaidOut && !hasPendingAdapterUpdates()) {
            val centre = centreIndex()
            val child = (0 until childCount).map { getChildAt(it) }
                .firstOrNull { getChildAdapterPosition(it) == centre }
            if (child != null && centre != NO_POSITION) {
                val offset = (child.top + child.bottom) / 2 - height / 2
                smoothScrollBy(0, (target - centre) * rowHeight + offset)
                return
            }
        }
        (layoutManager as LinearLayoutManager).scrollToPositionWithOffset(target, 0)
        post { styleRows() }
    }

    private fun centreIndex(): Int {
        val middle = height / 2
        var best: View? = null
        var bestDistance = Int.MAX_VALUE
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            val distance = abs((child.top + child.bottom) / 2 - middle)
            if (distance < bestDistance) {
                bestDistance = distance
                best = child
            }
        }
        return best?.let { getChildAdapterPosition(it) } ?: NO_POSITION
    }

    /** Fades and shrinks rows by their distance from the middle. */
    private fun styleRows() {
        val middle = height / 2f
        val selectedColor = ContextCompat.getColor(context, R.color.deepPurple)
        val otherColor = ContextCompat.getColor(context, R.color.mutedPurple)
        for (i in 0 until childCount) {
            val row = getChildAt(i) as TextView
            val position = getChildAdapterPosition(row)
            val distance = abs((row.top + row.bottom) / 2f - middle) / rowHeight
            val centred = distance < 0.5f
            row.alpha = (1f - 0.28f * distance).coerceAtLeast(0.2f) *
                (if (position != NO_POSITION && !isAllowed(position)) 0.35f else 1f)
            val scale = 1f - 0.07f * min(distance, 2.5f)
            row.scaleX = scale
            row.scaleY = scale
            row.setTextColor(if (centred) selectedColor else otherColor)
            row.typeface = if (centred) boldFont else regularFont
        }
    }

    private inner class WheelAdapter : Adapter<ViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.view_wheel_item, parent, false)
            return object : ViewHolder(view) {}
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            (holder.itemView as TextView).apply {
                text = items[position]
                setOnClickListener {
                    holder.bindingAdapterPosition.takeIf { it != NO_POSITION }?.let { scrollTo(it, animate = true) }
                }
            }
            post { styleRows() }
        }

        override fun getItemCount() = items.size
    }
}

/**
 * The date picker sheet: month, day and year wheels, the chosen date spelled out, a Today
 * shortcut, and Cancel / Done. Dates outside [minDate]..[maxDate] can't be chosen: the wheels
 * roll back to the nearest allowed date.
 */
object DateWheelSheet {

    private val monthNames: List<String> = DateFormatSymbols(Locale.US).shortMonths.take(12)
    private val summaryFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US)

    fun show(
        activity: Activity,
        title: String,
        initial: Date?,
        minDate: Date,
        maxDate: Date,
        onPicked: (Date) -> Unit
    ) {
        val dialog = BottomSheetDialog(activity)
        val view = LayoutInflater.from(activity).inflate(R.layout.sheet_date_picker, null)
        dialog.setContentView(view)
        // Our own rounded background, instead of the sheet's square one
        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundResource(android.R.color.transparent)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
        // Dragging belongs to the wheels; a drag that reached the sheet would close it mid-choice.
        // Cancel, Back and tapping outside still close it.
        dialog.behavior.isDraggable = false
        // Same color under the system navigation bar as the sheet
        dialog.window?.navigationBarColor = ContextCompat.getColor(activity, R.color.lightBackground)

        val monthWheel = view.findViewById<DateWheelPicker>(R.id.monthWheel)
        val dayWheel = view.findViewById<DateWheelPicker>(R.id.dayWheel)
        val yearWheel = view.findViewById<DateWheelPicker>(R.id.yearWheel)
        val summary = view.findViewById<TextView>(R.id.sheetSummary)
        view.findViewById<TextView>(R.id.sheetTitle).text = title

        val min = startOfDay(minDate)
        val max = startOfDay(maxDate)
        val minYear = cal(min).get(Calendar.YEAR)
        val years = (minYear..cal(max).get(Calendar.YEAR)).toList()
        val current = cal(startOfDay(initial ?: Date()).coerceIn(min, max))

        monthWheel.items = monthNames
        yearWheel.items = years.map { it.toString() }

        fun date() = current.time
        fun inRange(year: Int, month: Int, day: Int): Boolean {
            val c = Calendar.getInstance().apply { clear(); set(year, month, day) }
            return !c.time.before(min) && !c.time.after(max)
        }

        // Rows outside the allowed range are faded
        fun refreshAllowed() {
            val year = current.get(Calendar.YEAR)
            val month = current.get(Calendar.MONTH)
            yearWheel.isAllowed = { true }
            monthWheel.isAllowed = { m ->
                val last = Calendar.getInstance().apply { clear(); set(year, m, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
                (1..last).any { inRange(year, m, it) }
            }
            dayWheel.isAllowed = { d -> inRange(year, month, d + 1) }
        }

        // Shows [current] on all three wheels and in the summary
        fun showCurrent(animate: Boolean) {
            val days = current.getActualMaximum(Calendar.DAY_OF_MONTH)
            if (dayWheel.items.size != days) dayWheel.items = (1..days).map { it.toString() }
            monthWheel.select(current.get(Calendar.MONTH), animate)
            dayWheel.select(current.get(Calendar.DAY_OF_MONTH) - 1, animate)
            yearWheel.select(current.get(Calendar.YEAR) - minYear, animate)
            summary.text = summaryFormat.format(date())
            refreshAllowed()
        }

        // A wheel settled: build the date (fitting the day to the month), then keep it in range
        fun onWheelChanged() {
            val year = years[yearWheel.selectedIndex]
            val month = monthWheel.selectedIndex
            val maxDay = Calendar.getInstance().apply { clear(); set(year, month, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
            val day = (dayWheel.selectedIndex + 1).coerceAtMost(maxDay)
            current.clear()
            current.set(year, month, day)
            val wanted = current.time
            current.time = wanted.coerceIn(min, max)
            // Rolls the wheels back if the date was out of range or the day didn't fit the month
            showCurrent(animate = true)
        }

        monthWheel.onSelected = { onWheelChanged() }
        dayWheel.onSelected = { onWheelChanged() }
        yearWheel.onSelected = { onWheelChanged() }

        view.findViewById<View>(R.id.todayButton).apply {
            val today = startOfDay(Date())
            visibility = if (today.before(min) || today.after(max)) View.GONE else View.VISIBLE
            setOnClickListener {
                current.time = today
                showCurrent(animate = true)
            }
        }
        view.findViewById<View>(R.id.cancelButton).setOnClickListener { dialog.dismiss() }
        view.findViewById<View>(R.id.doneButton).setOnClickListener {
            onPicked(date())
            dialog.dismiss()
        }

        dialog.setOnShowListener { showCurrent(animate = false) }
        dialog.show()
    }

    private fun cal(date: Date) = Calendar.getInstance().apply { time = date }

    fun startOfDay(date: Date): Date = Calendar.getInstance().apply {
        time = date
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.time
}
