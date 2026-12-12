package it.dnd.scheda

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import it.dnd.scheda.resources.Res
import it.dnd.scheda.resources.app_icon
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Adventure - 5e Character Sheet",
        icon = painterResource(Res.drawable.app_icon),
        state = rememberWindowState(width = 1100.dp, height = 800.dp)
    ) {
        DnDSchedaApp()
    }
}