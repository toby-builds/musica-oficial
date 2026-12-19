package org.fossify.musicplayer

import android.content.Intent
import android.media.MediaScannerConnection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.fossify.musicplayer.extensions.getTracksDB
import org.fossify.musicplayer.models.LyricsEntity
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Deja una captura del reproductor en los dos casos de la letra: una cancion con letra
 * sincronizada (se puede tocar un verso para saltar) y otra con letra sin tiempos (se ve,
 * pero no se puede tocar y sale el aviso).
 *
 * La letra se escribe en la base de la app, sin red: la musica de prueba es inventada y
 * LRCLIB no la conoce.
 */
@RunWith(AndroidJUnit4::class)
class LetrasCapturaTest {

    private val instr = InstrumentationRegistry.getInstrumentation()
    private lateinit var device: UiDevice
    private lateinit var salida: File
    private lateinit var paquete: String

    private val conTiempos = "Noche de Neon"
    private val sinTiempos = "Marea Alta"

    private val lrc = listOf(
        "[00:00.00] Se enciende la ciudad",
        "[00:05.00] y el ruido se va",
        "[00:10.00] Queda la luz de neon",
        "[00:15.00] pintando la pared",
        "[00:20.00] Camino sin mirar atras",
        "[00:25.00] con la noche en la piel",
        "[00:30.00] Si me pierdo, que sea aqui",
        "[00:35.00] donde todo se ve"
    ).joinToString("\n")

    private val textoPlano = listOf(
        "Sale la marea alta",
        "y se lleva la sal",
        "Me quedo en la orilla",
        "mirando el agua pasar",
        "Si vuelve la marea",
        "me vuelve a encontrar",
        "Sin prisa, sin reloj",
        "solo el ruido del mar"
    ).joinToString("\n")

    @Before
    fun preparar() {
        device = UiDevice.getInstance(instr)
        paquete = instr.targetContext.packageName
        salida = File(instr.targetContext.filesDir, "capturas").apply { mkdirs() }
        device.executeShellCommand("pm grant $paquete android.permission.READ_MEDIA_AUDIO")
        device.executeShellCommand("pm grant $paquete android.permission.POST_NOTIFICATIONS")
    }

    private fun indexarMusica() {
        val carpeta = File("/sdcard/Music")
        val pistas = carpeta.walkTopDown().filter { it.isFile && it.name.endsWith(".mp3") }.toList()
        assertTrue("No hay musica de prueba en /sdcard/Music", pistas.isNotEmpty())
        val latch = CountDownLatch(pistas.size)
        MediaScannerConnection.scanFile(instr.targetContext, pistas.map { it.absolutePath }.toTypedArray(), null) { _, _ -> latch.countDown() }
        latch.await(60, TimeUnit.SECONDS)
        Thread.sleep(3000)
    }

    private fun capturar(nombre: String): String {
        device.waitForIdle()
        device.takeScreenshot(File(salida, "$nombre.png"))
        val arbol = File(salida, "$nombre.xml")
        device.dumpWindowHierarchy(arbol)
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

    private fun buscarPestana(etiquetas: List<String>): UiObject2? {
        for (etiqueta in etiquetas) {
            device.wait(Until.hasObject(By.text(etiqueta)), 8_000)
            val candidatas = device.findObjects(By.text(etiqueta))
            if (candidatas.isNotEmpty()) {
                return candidatas.maxByOrNull { it.visibleBounds.top }
            }
        }
        return null
    }

    private fun idDeLaPista(titulo: String): Long {
        return instr.targetContext.getTracksDB().SongsDao().getAll()
            .firstOrNull { it.title == titulo }?.mediaStoreId ?: -1
    }

    private fun esperarEnBase(titulo: String, limiteMs: Long): Long {
        val inicio = System.currentTimeMillis()
        var id = -1L
        while (System.currentTimeMillis() - inicio < limiteMs && id <= 0) {
            id = idDeLaPista(titulo)
            if (id <= 0) Thread.sleep(500)
        }
        return id
    }

    private fun abrirCancion(titulo: String, nombreCaptura: String, esperado: String): String {
        val fila = device.wait(Until.findObject(By.text(titulo)), 30_000)
        assertTrue("No encontre la pista '$titulo' en la lista", fila != null)
        fila.click()
        device.waitForIdle()
        var texto = ""
        val inicio = System.currentTimeMillis()
        while (System.currentTimeMillis() - inicio < 30_000) {
            texto = capturar("tanteo-$nombreCaptura")
            if (texto.contains(esperado)) break
            Thread.sleep(1000)
        }
        // Captura aparte, con la pantalla ya quieta.
        Thread.sleep(2000)
        texto = capturar(nombreCaptura)
        File(salida, "$nombreCaptura.xml").writeText(texto)
        assertTrue("En '$titulo' no aparecio en pantalla: $esperado", texto.contains(esperado))
        return texto
    }

    @Test
    fun capturarLetras() {
        indexarMusica()
        val contexto = instr.targetContext

        val abrir = contexto.packageManager.getLaunchIntentForPackage(paquete)!!
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        contexto.startActivity(abrir)
        device.waitForIdle()

        val pestana = buscarPestana(listOf("Biblioteca", "Library"))
        assertTrue("No encontre la pestana Biblioteca", pestana != null)
        pestana.click()
        device.waitForIdle()

        val idConTiempos = esperarEnBase(conTiempos, 120_000)
        val idSinTiempos = esperarEnBase(sinTiempos, 60_000)
        assertTrue("La app no tiene '$conTiempos' en su base", idConTiempos > 0)
        assertTrue("La app no tiene '$sinTiempos' en su base", idSinTiempos > 0)

        // La letra se deja escrita ANTES de abrir el reproductor: asi la pantalla la lee de
        // la base y no depende de la red.
        val dao = contexto.getTracksDB().LyricsDao()
        dao.insert(LyricsEntity(mediaStoreId = idConTiempos, syncedLrc = lrc))
        dao.insert(LyricsEntity(mediaStoreId = idSinTiempos, plainText = textoPlano))

        abrirCancion(conTiempos, "letra-con-tiempos", "Se enciende la ciudad")

        device.pressBack()
        device.waitForIdle()
        Thread.sleep(1500)

        val sinTiemposTexto = abrirCancion(sinTiempos, "letra-sin-tiempos", "Sale la marea alta")
        assertTrue(
            "En la letra sin tiempos no salio el aviso",
            sinTiemposTexto.contains("Letra sin tiempos") || sinTiemposTexto.contains("Lyrics without timings")
        )
    }
}
