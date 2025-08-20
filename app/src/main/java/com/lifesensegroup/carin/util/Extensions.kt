
package com.lifesensegroup.carin.util

import android.bluetooth.BluetoothGattCharacteristic
import android.content.res.ColorStateList
import android.os.Handler
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.res.ResourcesCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.LiquidVolumeUnit
import com.lifesensegroup.carin.enumeration.WeightUnit
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.model.DateComponent
import org.joda.time.*
import java.lang.Math.round
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

fun Date.convertToStringWith(dateFormat: SimpleDateFormat): String {
    dateFormat.timeZone = TimeZone.getDefault()
    return dateFormat.format(this)
}

fun String.isEmail(): Boolean {
    return Pattern.compile(
        "^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]|[\\w-]{2,}))@"
                + "((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9]))|"
                + "([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$"
    ).matcher(this).matches()
}

fun AlertDialog.customized() {
    // Safe way to find title TextView
    val titleTextView = this.findViewById<TextView>(
        this.context.resources.getIdentifier("alertTitle", "id", this.context.packageName)
    )
    titleTextView?.typeface = ResourcesCompat.getFont(Appl.context(), R.font.futura_std_heavy)

    // Message TextView
    this.findViewById<TextView>(android.R.id.message)?.let {
        it.typeface = ResourcesCompat.getFont(Appl.context(), R.font.futura_std_medium)
        it.setLineSpacing(0f, 1.4f)
    }

    // Buttons
    this.getButton(AlertDialog.BUTTON_POSITIVE)?.typeface =
        ResourcesCompat.getFont(Appl.context(), R.font.futura_std_heavy)
    this.getButton(AlertDialog.BUTTON_NEGATIVE)?.typeface =
        ResourcesCompat.getFont(Appl.context(), R.font.futura_std_heavy)
    this.getButton(AlertDialog.BUTTON_NEUTRAL)?.typeface =
        ResourcesCompat.getFont(Appl.context(), R.font.futura_std_heavy)
}

fun <E> MutableList<E>.addAllIfNotExist(elements: Collection<E>) {
    for (element in elements) {
        if (!this.contains(element)) {
            this.add(element)
        }
    }
}

fun MaterialButton.containedFalseDisabled() {
    backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.containedButtonDisabledBackground))
    setTextColor(resources.getColor(R.color.containedButtonDisabledText))
    iconTint = ColorStateList.valueOf(resources.getColor(R.color.containedButtonDisabledText))
    elevation = 0f
    rippleColor = ColorStateList.valueOf(resources.getColor(R.color.containedButtonDisabledBackground))
}

fun Date.offsetFrom(date: Date): DateComponent? {
    Years.yearsBetween(LocalDateTime(date), LocalDateTime(this)).years.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.years))
    }
    Months.monthsBetween(LocalDateTime(date), LocalDateTime(this)).months.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.months))
    }
    Weeks.weeksBetween(LocalDateTime(date), LocalDateTime(this)).weeks.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.weeks))
    }
    Days.daysBetween(LocalDateTime(date), LocalDateTime(this)).days.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.days))
    }
    Hours.hoursBetween(LocalDateTime(date), LocalDateTime(this)).hours.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.hours))
    }
    Minutes.minutesBetween(LocalDateTime(date), LocalDateTime(this)).minutes.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.minutes))
    }
    Seconds.secondsBetween(LocalDateTime(date), LocalDateTime(this)).seconds.takeIf { it > 0 }?.let {
        return DateComponent(it, Appl.context().resources.getString(R.string.seconds))
    }
    return null
}

fun Int?.roundUpToNearestTen(): Int {
    return (round(((this ?: 0) + 5) / 10.0) * 10).toInt()
}

fun TabLayout.disableTouch() {
    val tabStrip = this.getChildAt(0) as LinearLayout
    for (i in 0 until tabStrip.childCount) {
        val child = tabStrip.getChildAt(i)
        child.setOnTouchListener { _, _ -> true }
    }
}

inline fun <T> Iterable<T>.sumByLong(selector: (T) -> Long): Long {
    var sum: Long = 0
    for (element in this) {
        sum += selector(element)
    }
    return sum
}

fun Handler.loop(block: () -> Unit, finalBlock: (() -> Unit)? = null, interval: Long, times: Int) {
    var counter = 0
    val innerBlock: () -> Unit = {
        block()
        counter++
    }

    innerBlock()
    this.apply {
        val runnable = object : Runnable {
            override fun run() {
                if (counter < times) {
                    innerBlock()
                    postDelayed(this, interval)
                } else if (counter == times) {
                    finalBlock?.invoke()
                    counter = 0
                }
            }
        }
        postDelayed(runnable, interval)
    }
}