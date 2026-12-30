
package com.cloudjavlauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private fun panel(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = 28f
            setStroke(2, Color.argb(55, 255, 255, 255))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 15, 35)
        window.navigationBarColor = Color.rgb(5, 15, 35)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 20, 28, 20)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(4, 15, 42),
                    Color.rgb(0, 75, 105),
                    Color.rgb(5, 20, 48)
                )
            )
        }

        val title = TextView(this).apply {
            text = "CLOUD JAV LAUNCHER"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "MINECRAFT JAVA EDITION"
            textSize = 12f
            setTextColor(Color.rgb(100, 230, 255))
            gravity = Gravity.CENTER
        }
        root.addView(subtitle)

        val space = Space(this)
        root.addView(space, LinearLayout.LayoutParams(1, 22))

        val version = TextView(this).apply {
            text = "Versão selecionada\nMinecraft 1.20.1"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = panel(Color.argb(100, 30, 120, 160))
            setPadding(30, 22, 30, 22)
        }
        root.addView(version, LinearLayout.LayoutParams(
            310, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val play = Button(this).apply {
            text = "JOGAR"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = panel(Color.rgb(0, 145, 190))
            isAllCaps = false
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "O sistema de inicialização ainda será integrado!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        val playParams = LinearLayout.LayoutParams(230, 65)
        playParams.topMargin = 25
        root.addView(play, playParams)

        val options = listOf(
            "VERSÕES", "MODS", "SHADERS",
            "TEXTURAS", "SKINS", "CONFIGURAÇÕES"
        )

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        for (item in options) {
            val button = Button(this).apply {
                text = item
                textSize = 10f
                setTextColor(Color.WHITE)
                isAllCaps = false
                background = panel(Color.argb(90, 30, 100, 140))
                setOnClickListener {
                    Toast.makeText(
                        this@MainActivity,
                        "$item será disponibilizado em breve!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val params = LinearLayout.LayoutParams(
                105, 55
            )
            params.setMargins(5, 25, 5, 0)
            menu.addView(button, params)
        }

        root.addView(menu)

        val footer = TextView(this).apply {
            text = "CLOUD JAV LAUNCHER • ANDROID"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val footerParams = LinearLayout.LayoutParams(
            -1, -2
        )
        footerParams.topMargin = 30
        root.addView(footer, footerParams)

        setContentView(root)
    }
}
