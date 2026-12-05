
package com.retrobox.ultimate
import android.view.ViewGroup
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.InputDevice
import android.view.MotionEvent
import android.widget.*
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("retrobox", MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var gamesList: LinearLayout

    private var games = mutableListOf<String>()

    private var lastX = 0
    private var lastY = 0

    private val extensions = setOf(
        "nes", "sfc", "smc", "md", "gen",
        "gb", "gbc", "gba", "iso", "cue",
        "chd", "pbp", "n64", "z64", "v64",
        "nds", "zip", "7z", "cso"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        loadSavedStorage()

        root.post {
            root.focusables.firstOrNull()?.requestFocus()
        }
    }

    private fun createInterface() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 20, 24, 20)
            setBackgroundColor(Color.rgb(16, 19, 29))
            isFocusable = true
            isFocusableInTouchMode = true
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }

        val scroll = ScrollView(this).apply {
            isFocusable = false
            isFocusableInTouchMode = false
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "RETROBOX ULTIMATE"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 15)
        }

        content.addView(title)

        status = TextView(this).apply {
            text = "Bem-vindo ao RetroBox Ultimate"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(5, 10, 5, 18)
        }

        content.addView(status)

        addMenu(content, "MEUS JOGOS") {
            showGames()
        }

        addMenu(content, "CONSOLES") {
            showConsoles()
        }

        addMenu(content, "ADICIONAR SD / USB / PASTA") {
            chooseStorage()
        }

        addMenu(content, "ATUALIZAR BIBLIOTECA") {
            scanStorage()
        }

        addMenu(content, "EMULADORES") {
            showEmulators()
        }

        addMenu(content, "CONFIGURAÇÕES") {
            showSettings()
        }

        gamesList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 15, 0, 10)
        }

        content.addView(gamesList)

        val footer = TextView(this).apply {
            text = "RETROBOX ULTIMATE 1.0"
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            textSize = 12f
            setPadding(0, 20, 0, 10)
        }

        content.addView(footer)

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, -1)
        )

        setContentView(root)
    }

    private fun addMenu(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 15f
            isAllCaps = false
            isFocusable = true
            isFocusableInTouchMode = true
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.rgb(39, 55, 83))
                cornerRadius = 14f
            }

            setOnFocusChangeListener { view, focused ->
                view.background = GradientDrawable().apply {
                    setColor(
                        if (focused)
                            Color.rgb(35, 115, 210)
                        else
                            Color.rgb(39, 55, 83)
                    )
                    cornerRadius = 14f
                }
            }

            setOnClickListener {
                action()
            }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(-1, 62).apply {
                setMargins(0, 7, 0, 7)
            }
        )
    }

    // CONTROLE REMOTO E TECLADO

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {

        if (event.action != KeyEvent.ACTION_DOWN) {
            return super.dispatchKeyEvent(event)
        }

        when (event.keyCode) {

            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT -> {

                val focused = currentFocus

                if (focused == null) {
                    root.focusables.firstOrNull()?.requestFocus()
                    return true
                }

                val direction = when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> View.FOCUS_UP
                    KeyEvent.KEYCODE_DPAD_DOWN -> View.FOCUS_DOWN
                    KeyEvent.KEYCODE_DPAD_LEFT -> View.FOCUS_LEFT
                    else -> View.FOCUS_RIGHT
                }

                val next = focused.focusSearch(direction)

                if (next != null) {
                    next.requestFocus()
                }

                return true
            }

            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_BUTTON_A -> {

                currentFocus?.performClick()
                return true
            }

            KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_ESCAPE -> {

                onBackPressed()
                return true
            }
        }

        return super.dispatchKeyEvent(event)
    }

    // JOYSTICK ANALÓGICO E DIRECIONAL

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {

        if (event.action != MotionEvent.ACTION_MOVE) {
            return super.onGenericMotionEvent(event)
        }

        if ((event.source and InputDevice.SOURCE_CLASS_JOYSTICK) == 0) {
            return super.onGenericMotionEvent(event)
        }

        val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)

        val axisX = event.getAxisValue(MotionEvent.AXIS_X)
        val axisY = event.getAxisValue(MotionEvent.AXIS_Y)

        val x = when {
            hatX > 0.5f -> 1
            hatX < -0.5f -> -1
            axisX > 0.5f -> 1
            axisX < -0.5f -> -1
            else -> 0
        }

        val y = when {
            hatY > 0.5f -> 1
            hatY < -0.5f -> -1
            axisY > 0.5f -> 1
            axisY < -0.5f -> -1
            else -> 0
        }

        if (x != lastX || y != lastY) {

            if (x != 0) {
                val direction =
                    if (x > 0) View.FOCUS_RIGHT else View.FOCUS_LEFT

                currentFocus?.focusSearch(direction)?.requestFocus()
            }

            if (y != 0) {
                val direction =
                    if (y > 0) View.FOCUS_DOWN else View.FOCUS_UP

                currentFocus?.focusSearch(direction)?.requestFocus()
            }
        }

        lastX = x
        lastY = y

        return true
    }

    // ARMAZENAMENTO

    private fun chooseStorage() {

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)

        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        )

        try {
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            message("Não foi possível abrir o seletor de armazenamento.")
        }
    }

    @Deprecated("Compatibilidade com Android antigo")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val uri = data?.data ?: return

            val flags = data.flags and (
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )

            try {

                contentResolver.takePersistableUriPermission(
                    uri,
                    flags
                )

                prefs.edit()
                    .putString("storage_uri", uri.toString())
                    .apply()

                status.text = "Armazenamento selecionado!"
                scanStorage()

            } catch (e: Exception) {
                message(
                    "O Android não permitiu guardar o acesso. Tente selecionar novamente."
                )
            }
        }
    }

    private fun loadSavedStorage() {

        if (prefs.getString("storage_uri", null) != null) {
            scanStorage()
        }
    }

    private fun scanStorage() {

        val saved = prefs.getString("storage_uri", null)

        if (saved == null) {
            status.text =
                "Selecione uma pasta no USB, SD ou armazenamento interno."
            return
        }

        try {

            val uri = android.net.Uri.parse(saved)
            val folder = DocumentFile.fromTreeUri(this, uri)

            if (folder == null || !folder.canRead()) {
                status.text =
                    "Acesso perdido. Selecione novamente a pasta."
                return
            }

            games.clear()

            scanFolder(folder, 0)

            status.text =
                "${games.size} arquivo(s) de jogo encontrado(s)"

            renderGames()

        } catch (e: Exception) {
            status.text = "Erro ao ler o armazenamento."
        }
    }

    private fun scanFolder(
        folder: DocumentFile,
        depth: Int
    ) {

        if (depth > 10) return

        try {

            for (file in folder.listFiles()) {

                if (file.isDirectory) {
                    scanFolder(file, depth + 1)

                } else {

                    val name = file.name ?: continue

                    val ext = name.substringAfterLast(
                        '.',
                        ""
                    ).lowercase()

                    if (ext in extensions) {
                        games.add(name)
                    }
                }
            }

        } catch (e: Exception) {
            // Ignora pastas sem permissão de leitura.
        }
    }

    // BIBLIOTECA

    private fun renderGames() {

        gamesList.removeAllViews()

        if (games.isEmpty()) {

            val empty = TextView(this).apply {
                text = "Nenhum jogo encontrado."
                textSize = 16f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(10, 20, 10, 20)
            }

            gamesList.addView(empty)
            return
        }

        games.forEach { name ->

            val item = TextView(this).apply {
                text = name
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(15, 15, 15, 15)
                setBackgroundColor(Color.rgb(32, 39, 54))
            }

            gamesList.addView(
                item,
                LinearLayout.LayoutParams(-1, -2).apply {
                    setMargins(0, 3, 0, 3)
                }
            )
        }
    }

    private fun showGames() {

        scanStorage()

        if (games.isEmpty()) {
            message("Nenhum jogo encontrado. Verifique a pasta selecionada.")
            return
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            games
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Minha biblioteca")
            .setAdapter(adapter) { _, position ->
                message(
                    "Jogo selecionado: ${games[position]}. Integração com emuladores será adicionada."
                )
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun showConsoles() {

        val consoles = arrayOf(
            "Nintendo",
            "Super Nintendo",
            "Mega Drive",
            "Game Boy",
            "Game Boy Color",
            "Game Boy Advance",
            "PlayStation",
            "Nintendo 64",
            "Nintendo DS",
            "PSP"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Sistemas disponíveis")
            .setItems(consoles) { _, position ->
                message(consoles[position])
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    // CONFIGURAÇÕES

    private fun showSettings() {

        val options = arrayOf(
            "Interface",
            "Controles",
            "Biblioteca",
            "Armazenamento",
            "Sobre"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Configurações")
            .setItems(options) { _, position ->

                when (position) {
                    0 -> interfaceSettings()
                    1 -> controlSettings()
                    2 -> librarySettings()
                    3 -> storageSettings()
                    4 -> about()
                }
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun interfaceSettings() {

        val large = prefs.getBoolean("large_text", false)

        android.app.AlertDialog.Builder(this)
            .setTitle("Interface")
            .setMessage(
                "Texto ampliado: ${if (large) "Ativado" else "Desativado"}"
            )
            .setPositiveButton(
                if (large) "Desativar" else "Ativar"
            ) { _, _ ->

                prefs.edit()
                    .putBoolean("large_text", !large)
                    .apply()

                message(
                    "Preferência salva. A interface será atualizada em uma próxima versão."
                )
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun controlSettings() {

        android.app.AlertDialog.Builder(this)
            .setTitle("Controles")
            .setMessage(
                "Navegação por controle remoto:\n\n" +
                "• Setas: navegar\n" +
                "• OK / Enter: selecionar\n" +
                "• Voltar: retornar\n\n" +
                "Compatível com controles que enviam comandos DPAD ao Android e joysticks com eixos direcionais."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun librarySettings() {

        android.app.AlertDialog.Builder(this)
            .setTitle("Biblioteca")
            .setMessage(
                "Jogos encontrados: ${games.size}\n\n" +
                "Formatos reconhecidos nesta versão:\n" +
                extensions.sorted().joinToString(", ")
            )
            .setPositiveButton("Atualizar") { _, _ ->
                scanStorage()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun storageSettings() {

        val saved = prefs.getString("storage_uri", null)

        android.app.AlertDialog.Builder(this)
            .setTitle("Armazenamento")
            .setMessage(
                if (saved == null)
                    "Nenhuma pasta selecionada."
                else
                    "Uma pasta está configurada para leitura."
            )
            .setPositiveButton("Selecionar pasta") { _, _ ->
                chooseStorage()
            }
            .setNeutralButton("Remover acesso") { _, _ ->

                prefs.edit()
                    .remove("storage_uri")
                    .apply()

                games.clear()
                renderGames()

                status.text = "Armazenamento removido."
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    // EMULADORES

    private fun showEmulators() {

        val known = listOf(
            "com.retroarch",
            "com.retroarch.aarch64",
            "com.retroarch.ra32",
            "org.ppsspp.ppsspp",
            "org.dolphinemu.dolphinemu"
        )

        val installed = known.filter { packageName ->

            try {
                packageManager.getPackageInfo(packageName, 0)
                true
            } catch (e: Exception) {
                false
            }
        }

        val result = if (installed.isEmpty()) {
            "Nenhum emulador conhecido foi encontrado."
        } else {
            "Emuladores encontrados:\n" +
            installed.joinToString("\n")
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Emuladores")
            .setMessage(result)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun about() {

        android.app.AlertDialog.Builder(this)
            .setTitle("Sobre")
            .setMessage(
                "RetroBox Ultimate\n\n" +
                "Versão 1.0.0\n\n" +
                "Frontend de jogos retrô para Android TV, TV Box, celulares e tablets.\n\n" +
                "Não inclui ROMs, BIOS ou núcleos de emulação."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun message(text: String) {

        Toast.makeText(
            this,
            text,
            Toast.LENGTH_LONG
        ).show()
    }
}
