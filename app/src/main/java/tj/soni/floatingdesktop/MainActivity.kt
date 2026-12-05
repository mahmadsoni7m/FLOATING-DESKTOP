package tj.soni.floatingdesktop

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

data class DesktopApp(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : Activity() {

    private val apps = mutableListOf<DesktopApp>()
    private val selected = mutableSetOf<String>()

    private lateinit var container: LinearLayout
    private lateinit var search: EditText
    private lateinit var count: TextView
    private lateinit var appList: LinearLayout

    private val prefs by lazy {
        getSharedPreferences("desktop_settings", MODE_PRIVATE)
    }

    private val bg = Color.rgb(17, 23, 35)
    private val panel = Color.rgb(29, 38, 54)
    private val accent = Color.rgb(65, 135, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 185, 205)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        selected.addAll(
            prefs.getStringSet("selected_apps", emptySet()) ?: emptySet()
        )

        buildInterface()
        loadApps()
        renderApps()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 14): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun buildInterface() {
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(25), dp(18), dp(12))
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "FLOATING DESKTOP"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        val subtitle = TextView(this).apply {
            text = "YOUR ANDROID WORKSPACE"
            textSize = 11f
            setTextColor(muted)
            letterSpacing = 1.5f
            setPadding(0, dp(5), 0, dp(20))
        }

        count = TextView(this).apply {
            textSize = 14f
            setTextColor(white)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel)
        }

        search = EditText(this).apply {
            hint = "Search applications..."
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            singleLine = true
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(panel)
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }

        val refresh = Button(this).apply {
            text = "REFRESH"
            setOnClickListener {
                loadApps()
                renderApps()
            }
        }

        val openSelected = Button(this).apply {
            text = "OPEN SELECTED"
            setOnClickListener {
                openFirstSelected()
            }
        }

        buttons.addView(refresh, LinearLayout.LayoutParams(0, dp(48), 1f))
        buttons.addView(openSelected, LinearLayout.LayoutParams(0, dp(48), 1f))

        val title = TextView(this).apply {
            text = "INSTALLED APPLICATIONS"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(muted)
            setPadding(0, dp(8), 0, dp(12))
        }

        appList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            addView(appList)
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                renderApps()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        container.addView(header)
        container.addView(subtitle)
        container.addView(count)
        container.addView(search, LinearLayout.LayoutParams(
            -1, dp(52)
        ).apply {
            topMargin = dp(14)
        })
        container.addView(buttons)
        container.addView(title)
        container.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        setContentView(container)
    }

    private fun loadApps() {
        apps.clear()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val results = packageManager.queryIntentActivities(intent, 0)

        for (info in results) {
            val packageName = info.activityInfo.packageName

            if (packageName == packageNameForOwnApp()) continue

            try {
                apps.add(
                    DesktopApp(
                        name = info.loadLabel(packageManager).toString(),
                        packageName = packageName,
                        icon = info.loadIcon(packageManager)
                    )
                )
            } catch (_: Exception) {
            }
        }

        apps.sortBy { it.name.lowercase() }
    }

    private fun packageNameForOwnApp(): String = packageName

    private fun saveSelected() {
        prefs.edit()
            .putStringSet("selected_apps", selected.toSet())
            .apply()

        updateCount()
    }

    private fun updateCount() {
        count.text =
            "APPLICATIONS: ${apps.size}     SELECTED: ${selected.size}"
    }

    private fun renderApps() {
        if (!::appList.isInitialized) return

        appList.removeAllViews()

        val query = search.text.toString().trim()

        val filtered = apps.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.packageName.contains(query, ignoreCase = true)
        }

        updateCount()

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No applications found"
                textSize = 15f
                setTextColor(muted)
                gravity = Gravity.CENTER
                setPadding(0, dp(35), 0, dp(35))
            }
            appList.addView(empty)
            return
        }

        filtered.forEach { app ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(9), dp(8), dp(9))
                background = rounded(panel, 13)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            row.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))

            val textBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, 0, 0)
            }

            val name = TextView(this).apply {
                text = app.name
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                maxLines = 1
            }

            val packageText = TextView(this).apply {
                text = app.packageName
                textSize = 9f
                setTextColor(muted)
                maxLines = 1
            }

            textBox.addView(name)
            textBox.addView(packageText)

            row.addView(textBox, LinearLayout.LayoutParams(
                0, -2, 1f
            ))

            val check = CheckBox(this).apply {
                buttonTintList = android.content.res.ColorStateList.valueOf(accent)
                isChecked = selected.contains(app.packageName)

                setOnCheckedChangeListener { _, checked ->
                    if (checked) {
                        selected.add(app.packageName)
                    } else {
                        selected.remove(app.packageName)
                    }
                    saveSelected()
                }
            }

            row.addView(check)

            row.setOnClickListener {
                check.isChecked = !check.isChecked
            }

            val open = TextView(this).apply {
                text = "OPEN"
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(9), dp(10), dp(9))
                background = rounded(accent, 9)
                setOnClickListener {
                    openApp(app.packageName)
                }
            }

            row.addView(open)

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(8)
            appList.addView(row, params)
        }
    }

    private fun openApp(packageName: String) {
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)

            if (intent != null) {
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "Application cannot be opened",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Cannot open application",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openFirstSelected() {
        val first = apps.firstOrNull {
            selected.contains(it.packageName)
        }

        if (first == null) {
            Toast.makeText(
                this,
                "First select an application",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        openApp(first.packageName)
    }
}
