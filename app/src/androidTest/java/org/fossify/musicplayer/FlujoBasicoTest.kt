package org.fossify.musicplayer

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.fossify.musicplayer.extensions.getTracksDB
import org.fossify.musicplayer.models.LyricsEntity
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Molde pequeno: solo dos flujos, comprobados por el texto de la pantalla.
 * 1) Abrir: la app arranca, escanea y la lista pinta las pistas.
 * 2) Ida y vuelta: entrar a una cancion, volver, y la lista sigue con las mismas pistas.
 * No se toca ningun menu ni se usan coordenadas.
 */
@RunWith(AndroidJUnit4::class)
class FlujoBasicoTest {

    private val instr = InstrumentationRegistry.getInstrumentation()
    private lateinit var device: UiDevice
    private lateinit var salida: File
    private lateinit var paquete: String

    private val canciones = listOf("Prueba Musica", "Prueba Musica Dos")

    @Before
    fun preparar() {
        device = UiDevice.getInstance(instr)
        paquete = instr.targetContext.packageName
        val base = instr.targetContext.getExternalFilesDir(null) ?: File("/sdcard/Download")
        salida = File(base, "capturas").apply { mkdirs() }
        device.executeShellCommand("pm grant $paquete android.permission.READ_MEDIA_AUDIO")
        device.executeShellCommand("pm grant $paquete android.permission.POST_NOTIFICATIONS")
    }

    private fun capturar(nombre: String): String {
        device.waitForIdle()
        device.takeScreenshot(File(salida, "$nombre.png"))
        val arbol = File(salida, "$nombre.xml")
        device.dumpWindowHierarchy(arbol)
        // la escritura puede terminar un instante despues: se espera a que haya contenido
        var texto = ""
        repeat(10) {
            if (arbol.exists() && arbol.length() > 0) {
                texto = arbol.readText()
                if (texto.isNotEmpty()) return texto
            }
            Thread.sleep(300)
        }
        return texto
    }

    private fun esperarCanciones(limiteMs: Long): String {
        val inicio = System.currentTimeMillis()
        var texto = ""
        while (System.currentTimeMillis() - inicio < limiteMs) {
            texto = capturar("espera")
            if (canciones.all { texto.contains(it) }) {
                return texto
            }
            Thread.sleep(1000)
        }
        return texto
    }

    @Test
    fun abrirYVolver() {
        val contexto = instr.targetContext
        val abrir = contexto.packageManager.getLaunchIntentForPackage(paquete)!!
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        contexto.startActivity(abrir)

        // La app abre en la pestana que dejo guardada, y en una instalacion nueva esa es
        // La app abre en Biblioteca y ahi dentro esta la pildora Canciones.
        val pestana = device.wait(Until.findObject(By.text("Biblioteca")), 30_000)
        assertTrue("No encontre la pestana Biblioteca en la pantalla", pestana != null)
        pestana.click()
        device.waitForIdle()

        val alAbrir = esperarCanciones(120_000)
        File(salida, "1-abrir.xml").writeText(alAbrir)
        canciones.forEach {
            assertTrue("Al abrir, la lista no muestra la pista '$it'", alAbrir.contains(it))
        }

        val primera = device.wait(Until.findObject(By.text("Prueba Musica")), 30_000)
        assertTrue("No se pudo tocar la cancion en la lista", primera != null)
        primera.click()
        device.waitForIdle()
        Thread.sleep(3000)
        capturar("2-cancion")
        device.pressBack()
        device.waitForIdle()

        val alVolver = esperarCanciones(60_000)
        File(salida, "3-ida-y-vuelta.xml").writeText(alVolver)
        canciones.forEach {
            assertTrue("Al volver de la cancion, la lista ya no muestra la pista '$it'", alVolver.contains(it))
        }
    }

    // El id se lee de la base de la app, despues de que ella haya escaneado: asi no depende
    // de cuando termine el escaneo de MediaStore.
    private fun idDeLaPista(contexto: android.content.Context, titulo: String): Long {
        return contexto.getTracksDB().SongsDao().getAll().firstOrNull { it.title == titulo }?.mediaStoreId ?: -1
    }

    /**
     * Flujo de la letra: la letra se escribe en la base de la app (sin red, sin depender de
     * LRCLIB) y se comprueba que sale en la pantalla de la cancion, encima de la portada.
     */
    @Test
    fun letraVisible() {
        val contexto = instr.targetContext

        val abrir = contexto.packageManager.getLaunchIntentForPackage(paquete)!!
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        contexto.startActivity(abrir)

        val pestana = device.wait(Until.findObject(By.text("Biblioteca")), 30_000)
        assertTrue("No encontre la pestana Biblioteca en la pantalla", pestana != null)
        pestana.click()
        device.waitForIdle()

        val fila = device.wait(Until.findObject(By.text("Prueba Musica")), 60_000)
        assertTrue("No encontre la pista 'Prueba Musica' en la lista", fila != null)

        // La app puede pintar la lista un instante antes de terminar de escribir en su base:
        // se espera al id en vez de leerlo una sola vez.
        var id = -1L
        val inicioId = System.currentTimeMillis()
        while (System.currentTimeMillis() - inicioId < 20_000 && id <= 0) {
            id = idDeLaPista(contexto, "Prueba Musica")
            if (id <= 0) Thread.sleep(500)
        }
        assertTrue(
            "La app no tiene la pista de prueba en su base (pistas en la base: " +
                "${contexto.getTracksDB().SongsDao().getAll().size})",
            id > 0
        )
        val lrc = listOf(
            "[00:00.00] Linea uno de la letra",
            "[00:06.00] Linea dos de la letra",
            "[00:12.00] Linea tres de la letra",
            "[00:18.00] Linea cuatro de la letra",
            "[00:24.00] Linea cinco de la letra",
            "[00:30.00] Linea seis de la letra",
            "[00:36.00] Linea siete de la letra"
        ).joinToString("\n")
        contexto.getTracksDB().LyricsDao().insert(LyricsEntity(mediaStoreId = id, syncedLrc = lrc))

        val filaOtraVez = device.wait(Until.findObject(By.text("Prueba Musica")), 10_000)
        assertTrue("La lista dejo de mostrar la pista", filaOtraVez != null)
        filaOtraVez.click()
        device.waitForIdle()

        var texto = ""
        val inicio = System.currentTimeMillis()
        while (System.currentTimeMillis() - inicio < 30_000) {
            texto = capturar("letra")
            if (texto.contains("Linea uno de la letra")) break
            Thread.sleep(1000)
        }
        File(salida, "4-letra.xml").writeText(texto)
        assertTrue("La letra no aparece encima de la portada", texto.contains("Linea uno de la letra"))
        // Captura aparte, con la pantalla ya quieta: la de dentro del bucle a veces sale
        // antes de que la letra este pintada.
        Thread.sleep(1500)
        capturar("5-letra-final")
    }
}
