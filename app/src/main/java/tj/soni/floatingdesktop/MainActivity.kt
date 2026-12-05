package tj.soni.floatingdesktop

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.TextView
import android.widget.LinearLayout

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 50, 30, 30)
            setBackgroundColor(Color.rgb(18, 22, 32))
        }

        val title = TextView(this).apply {
            text = "FLOATING DESKTOP"
            textSize = 27f
            setTextColor(Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = "\nYour Android Desktop\n\nVersion 1.0"
            textSize = 17f
            setTextColor(Color.LTGRAY)
        }

        layout.addView(title)
        layout.addView(subtitle)

        setContentView(layout)
    }
}
