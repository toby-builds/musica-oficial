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
 * Abre la app, entra a la pestana Escuchar y deja una captura. El flujo la corre dos
 * veces: con el telefono en modo claro y en modo oscuro, para comparar el contraste
 * de la letra. La pestana se busca por su nombre en ingles y en espanol, y si no
 * aparece se toca la primera pestana de abajo.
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
        // Se guarda en el almacenamiento interno de la app: adb no puede leer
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

    private fun buscarPestana(): UiObject2? {
        for (etiqueta in listOf("Listen", "Escuchar")) {
            val encontrada = device.wait(Until.findObject(By.text(etiqueta)), 10_000)
            if (encontrada != null) return encontrada
        }
        return null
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

        val pestana = buscarPestana()
        if (pestana != null) {
            pestana.click()
        } else {
            // Ultimo recurso: primera pestana de la barra de abajo.
            device.click(device.displayWidth / 8, device.displayHeight - 80)
        }
        device.waitForIdle()
        Thread.sleep(6000)
        device.waitForIdle()
        device.takeScreenshot(File(salida, "escuchar.png"))
        device.dumpWindowHierarchy(File(salida, "escuchar.xml"))
    }
}
