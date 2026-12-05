
package com.retrobox.ultimate

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val backgroundColor =
        Color.rgb(16, 19, 29)

    private val accentColor =
        Color.rgb(100, 160, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(backgroundColor)
        }

        val title = TextView(this).apply {
            text = "RETROBOX ULTIMATE"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 25)
        }

        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Sua central de jogos retrô"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        root.addView(subtitle)

        addMenu(root, "MEUS JOGOS") {
            showMessage("Biblioteca de jogos em desenvolvimento")
        }

        addMenu(root, "CONSOLES") {
            showConsoles()
        }

        addMenu(root, "ADICIONAR ARMAZENAMENTO") {
            chooseStorage()
        }

        addMenu(root, "EMULADORES") {
            showMessage("Integração com emuladores em desenvolvimento")
        }

        addMenu(root, "CONFIGURAÇÕES") {
            showSettings()
        }

        val footer = TextView(this).apply {
            text = "RETROBOX ULTIMATE • VERSÃO 1.0.0"
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 25, 0, 5)
        }

        root.addView(footer)

        setContentView(root)
    }

    private fun addMenu(
        root: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 16f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(accentColor)
            setOnClickListener { action() }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                65
            ).apply {
                setMargins(0, 9, 0, 9)
            }
        )
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun showConsoles() {
        val consoles = arrayOf(
            "Nintendo",
            "Super Nintendo",
            "Mega Drive",
            "Game Boy",
            "Game Boy Advance",
            "PlayStation",
            "Nintendo 64",
            "Nintendo DS",
            "PSP"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Escolha um console")
            .setItems(consoles) { _, position ->
                showMessage(consoles[position])
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun chooseStorage() {
        val intent =
            android.content.Intent(
                android.content.Intent.ACTION_OPEN_DOCUMENT_TREE
            )

        startActivityForResult(intent, 100)
    }

    @Deprecated("Compatibilidade com Android antigo")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data?.data != null
        ) {
            showMessage(
                "Armazenamento selecionado com sucesso"
            )
        }
    }

    private fun showSettings() {
        val options = arrayOf(
            "Interface",
            "Controles",
            "Biblioteca",
            "Sobre"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Configurações")
            .setItems(options) { _, position ->
                showMessage(options[position])
            }
            .setNegativeButton("Fechar", null)
            .show()
    }
}
