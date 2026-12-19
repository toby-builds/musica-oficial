package org.fossify.musicplayer

import android.content.Intent
import android.media.MediaScannerConnection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Abre la app y deja una captura de cada pantalla principal: Escuchar, Biblioteca y
 * Buscar. El flujo la corre dos veces, con el telefono en modo claro y en modo oscuro.
 */
@RunWith(AndroidJUnit4::class)
class EscucharCapturaTest {

    private val instr = InstrumentationRegistry.getInstrumentation()
    private lateinit var device: UiDevice
    private lateinit var salida: File
    private lateinit var paquete: String

    @Before
    fun preparar() {
        device = UiDevice.getInstance(instr)
        paquete = instr.targetContext.packageName
        // En el almacenamiento interno de la app: adb no puede leer
        // /sdcard/Android/data desde Android 11, y el flujo lo saca con run-as.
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

    /**
     * Busca la pestana de abajo por su texto. Se queda con la mas baja de todas las
     * coincidencias: "Buscar" tambien aparece como pista del campo de arriba.
     */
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

    private fun capturar(nombre: String, etiquetas: List<String>, indiceRespaldo: Int) {
        val pestana = buscarPestana(etiquetas)
        if (pestana != null) {
            pestana.click()
        } else {
            // Ultimo recurso: tocar la pestana por su posicion en la barra de abajo.
            val ancho = device.displayWidth
            device.click(ancho / 8 + (ancho / 4) * indiceRespaldo, device.displayHeight - 80)
        }
        device.waitForIdle()
        // Esperar a que aparezca musica en pantalla: la primera vez la app esta
        // escaneando y puede tardar. Se buscan los titulos de la musica de prueba,
        // que no aparecen ni en la barra de arriba ni en las pestanas.
        val pistas = listOf("Noche de Neon", "Marea Alta", "Fuego Lento")
        var hay = false
        for (intento in 1..10) {
            for (pista in pistas) {
                if (device.hasObject(By.text(pista))) {
                    hay = true
                    break
                }
            }
            if (hay) break
            Thread.sleep(2500)
        }
        Thread.sleep(2000)
        device.waitForIdle()
        device.takeScreenshot(File(salida, "$nombre.png"))
    }

    @Test
    fun capturarEscuchar() {
        indexarMusica()
        val contexto = instr.targetContext
        val abrir = contexto.packageManager.getLaunchIntentForPackage(paquete)!!
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        contexto.startActivity(abrir)
        device.waitForIdle()
        Thread.sleep(3000)

        capturar("escuchar", listOf("Escuchar", "Listen"), 0)
        capturar("novedades", listOf("Novedades", "New"), 1)
        capturar("biblioteca", listOf("Biblioteca", "Library"), 2)
        capturar("buscar", listOf("Buscar", "Search"), 3)

        device.dumpWindowHierarchy(File(salida, "pantalla.xml"))
    }
}
