package org.fossify.musicplayer.helpers

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Registro de diagnostico temporal. Escribe un archivo de texto en la carpeta Descargas
 * con los pasos del arranque, cada peticion de portada y cualquier error no controlado,
 * para saber por que la lista se queda vacia o la app se cierra sola.
 */
object DiagLog {
    private val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val peticionesPortada = AtomicInteger(0)
    private var uri: Uri? = null
    private var archivo: File? = null
    private var nombre = ""
    private val candado = Any()

    fun init(context: Context) {
        if (nombre.isNotEmpty()) {
            return
        }
        // Un solo archivo de trabajo, que se reescribe en cada arranque: no se acumulan registros.
        nombre = NOMBRE_ACTUAL
        val app = context.applicationContext
        try {
            borrarRegistrosViejos(app)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                borrarPorNombre(app, NOMBRE_ACTUAL)
                val valores = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nombre)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                uri = app.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
            } else {
                val carpeta = carpetaDescargas()
                carpeta.mkdirs()
                archivo = File(carpeta, nombre)
                archivo?.writeText("")
            }
        } catch (ignored: Exception) {
        }

        val anterior = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { hilo, error ->
            try {
                // Un registro por cierre, con su propia fecha.
                escribirCierre(app, hilo.name, error)
            } catch (ignored: Exception) {
            }
            anterior?.uncaughtException(hilo, error)
        }

        log("ARRANQUE", "version=${versionApp(app)} modelo=${Build.MODEL} android=${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) archivo=$nombre")
    }

    private const val NOMBRE_ACTUAL = "musica-registro-actual.txt"
    private const val PREFIJO_CIERRE = "musica-cierre-"
    private const val DIAS_QUE_SE_GUARDAN = 7L

    private fun carpetaDescargas(): File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

    /** Escribe un archivo aparte por cada cierre, con la traza completa. */
    private fun escribirCierre(context: Context, hilo: String, error: Throwable) {
        val marca = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.US).format(Date())
        val nombreCierre = PREFIJO_CIERRE + marca + ".txt"
        val texto = buildString {
            append("${formato.format(Date())} [CIERRE] hilo=$hilo tipo=${error.javaClass.name} mensaje=${error.message}\n")
            append(error.stackTraceToString())
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val valores = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nombreCierre)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val destino = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
                if (destino != null) {
                    context.contentResolver.openOutputStream(destino, "w")?.use { it.write(texto.toByteArray()) }
                }
            } else {
                val carpeta = carpetaDescargas()
                carpeta.mkdirs()
                File(carpeta, nombreCierre).writeText(texto)
            }
        } catch (ignored: Exception) {
        }
    }

    /** Borra el registro de trabajo anterior con ese mismo nombre. */
    private fun borrarPorNombre(context: Context, nombreBuscado: String) {
        try {
            val coleccion = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            context.contentResolver.query(
                coleccion,
                arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ?",
                arrayOf(nombreBuscado),
                null
            )?.use { cursor ->
                val columna = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                while (cursor.moveToNext()) {
                    context.contentResolver.delete(coleccion, "${MediaStore.MediaColumns._ID} = ?", arrayOf(cursor.getLong(columna).toString()))
                }
            }
        } catch (ignored: Exception) {
        }
    }

    /** Los registros y los cierres de mas de siete dias se van solos. */
    private fun borrarRegistrosViejos(context: Context) {
        val limite = System.currentTimeMillis() - DIAS_QUE_SE_GUARDAN * 24L * 60L * 60L * 1000L
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val coleccion = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val seleccion = "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ? OR ${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
                context.contentResolver.query(
                    coleccion,
                    arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DATE_MODIFIED),
                    seleccion,
                    arrayOf("musica-registro%", "$PREFIJO_CIERRE%"),
                    null
                )?.use { cursor ->
                    val columnaId = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val columnaFecha = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                    while (cursor.moveToNext()) {
                        val fecha = cursor.getLong(columnaFecha) * 1000L
                        if (fecha in 1 until limite) {
                            context.contentResolver.delete(coleccion, "${MediaStore.MediaColumns._ID} = ?", arrayOf(cursor.getLong(columnaId).toString()))
                        }
                    }
                }
            } else {
                carpetaDescargas().listFiles()?.forEach { fichero ->
                    val nombreFichero = fichero.name
                    val esNuestro = nombreFichero.startsWith("musica-registro") || nombreFichero.startsWith(PREFIJO_CIERRE)
                    if (esNuestro && fichero.lastModified() in 1 until limite) {
                        fichero.delete()
                    }
                }
            }
        } catch (ignored: Exception) {
        }
    }

    private fun versionApp(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            "${info.versionName} (${info.versionCode})"
        } catch (ignored: Exception) {
            "desconocida"
        }
    }

    fun log(etiqueta: String, mensaje: String) {
        val linea = "${formato.format(Date())} [$etiqueta] $mensaje\n"
        synchronized(candado) {
            try {
                salida()?.use { it.write(linea.toByteArray()) }
            } catch (ignored: Exception) {
            }
        }
    }

    fun portadaPedida(descripcion: String) {
        val numero = peticionesPortada.incrementAndGet()
        log("PORTADA $numero", descripcion)
    }

    fun portadasHastaAhora(): Int = peticionesPortada.get()

    private fun salida(): OutputStream? {
        uri?.let {
            return try {
                val app = AppContextHolder.context ?: return null
                app.contentResolver.openOutputStream(it, "wa")
            } catch (ignored: Exception) {
                null
            }
        }
        archivo?.let {
            return try {
                FileOutputStream(it, true)
            } catch (ignored: Exception) {
                null
            }
        }
        return null
    }
}

/** Guarda el contexto de la aplicacion para poder abrir el archivo de registro. */
object AppContextHolder {
    var context: Context? = null
}
