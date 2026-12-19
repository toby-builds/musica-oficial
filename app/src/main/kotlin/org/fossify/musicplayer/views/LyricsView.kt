package org.fossify.musicplayer.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.fossify.musicplayer.R
import org.fossify.musicplayer.helpers.LrcParser
import org.fossify.musicplayer.models.LrcLine

/**
 * Letra a lo grande: la linea que suena queda sola, centrada y en negrita; las de al lado muy
 * atenuadas. El fondo es la caratula difuminada. Se puede arrastrar con el dedo: mientras el
 * usuario mira otra parte de la letra, la vista deja de seguir la cancion unos segundos.
 */
class LyricsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    companion object {
        private const val ACTIVE_SIZE_SP = 31f
        private const val IDLE_SIZE_SP = 27f
        private const val ACTIVE_ALPHA = 1.0f
        private const val IDLE_ALPHA = 0.20f
        // Sin tiempos no hay verso activo que resaltar: si se dejaran al alpha de las lineas
        // apagadas, la letra entera quedaria casi invisible.
        private const val UNSYNCED_ALPHA = 0.85f
        private const val FOLLOW_PAUSE_MS = 6000L
    }

    private val column = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(4), 0, dp(4), 0)
    }

    private val scroll = ScrollView(context).apply {
        isVerticalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        clipToPadding = false
        addView(column, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    private val lines = ArrayList<LrcLine>()
    private var plain: List<String> = emptyList()
    private var activeIndex = Int.MIN_VALUE
    private var lastUserScrollAt = 0L
    private var lastActiveView: TextView? = null

    var onLineClick: ((Long) -> Unit)? = null

    private val headerCover = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
        scaleType = ImageView.ScaleType.CENTER_CROP
    }

    private val headerTitle = TextView(context).apply {
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTypeface(null, Typeface.BOLD)
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
    }

    private val headerArtist = TextView(context).apply {
        setTextColor(0xCCFFFFFF.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
    }

    // Aviso para la letra que viene sin marcas de tiempo: sin esto, tocar un verso no hace
    // nada y parece que la app esta rota.
    private val notice = TextView(context).apply {
        setTextColor(0xB3FFFFFF.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        setText(R.string.lyrics_unsynced_notice)
        visibility = View.GONE
    }

    private val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(18), dp(10), dp(18), dp(6))
        addView(headerCover)
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            addView(headerTitle)
            addView(headerArtist)
            addView(notice)
        }
        addView(texts)
    }

    private val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(header, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    init {
        addView(content)
        scroll.setOnScrollChangeListener { _, _, _, _, _ ->
            lastUserScrollAt = System.currentTimeMillis()
        }
    }

    fun setTrackInfo(title: String?, artist: String?) {
        headerTitle.text = title.orEmpty()
        headerArtist.text = artist.orEmpty()
    }

    /** La pantalla entera pinta la caratula difuminada; aqui solo se avisa con el mapa ya difuminado. */
    var onFondo: ((Bitmap?) -> Unit)? = null

    fun setCover(bitmap: Bitmap?) {
        if (bitmap == null) {
            onFondo?.invoke(null)
            headerCover.setImageDrawable(null)
            return
        }
        onFondo?.invoke(blur(bitmap))
        val side = dp(46).coerceAtLeast(1)
        val square = Bitmap.createScaledBitmap(bitmap, side, side, true)
        val rounded = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(rounded)
        val path = android.graphics.Path().apply {
            addRoundRect(android.graphics.RectF(0f, 0f, side.toFloat(), side.toFloat()), dp(8).toFloat(), dp(8).toFloat(), android.graphics.Path.Direction.CW)
        }
        canvas.drawBitmap(square, 0f, 0f, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
        val maskPaint = android.graphics.Paint().apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
            isAntiAlias = true
        }
        canvas.drawPath(path, maskPaint)
        headerCover.setImageBitmap(rounded)
    }

    private fun blur(source: Bitmap): Bitmap {
        val small = 14
        val height = (small.toFloat() * source.height / source.width).toInt().coerceAtLeast(1)
        val tiny = Bitmap.createScaledBitmap(source, small, height, true)
        val big = Bitmap.createBitmap(source.width.coerceAtMost(720), (source.height * (source.width.coerceAtMost(720).toFloat() / source.width)).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(big)
        canvas.drawBitmap(tiny, null, android.graphics.Rect(0, 0, big.width, big.height), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
        return big
    }

    fun setLines(newLines: List<LrcLine>) {
        lines.clear()
        lines.addAll(newLines)
        plain = emptyList()
        notice.visibility = View.GONE
        rebuild()
    }

    fun setUnsynced(newLines: List<String>) {
        lines.clear()
        plain = newLines
        notice.visibility = if (newLines.isEmpty()) View.GONE else View.VISIBLE
        rebuild()
    }

    fun clear() {
        lines.clear()
        plain = emptyList()
        activeIndex = Int.MIN_VALUE
        lastActiveView = null
        notice.visibility = View.GONE
        column.removeAllViews()
    }

    fun hasContent() = lines.isNotEmpty() || plain.isNotEmpty()

    private fun rebuild() {
        column.removeAllViews()
        activeIndex = Int.MIN_VALUE
        lastActiveView = null
        val total = if (lines.isNotEmpty()) lines.size else plain.size
        if (total == 0) return

        repeat(total) { index ->
            val view = TextView(context).apply {
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setLineSpacing(dp(2).toFloat(), 1f)
                setPadding(dp(6), dp(7), dp(6), dp(7))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                text = if (lines.isNotEmpty()) textoDeLinea(lines[index]) else plain[index]
                tag = if (lines.isNotEmpty()) lines[index].timeMs else -1L
                setTextSize(TypedValue.COMPLEX_UNIT_SP, IDLE_SIZE_SP)
                alpha = if (lines.isNotEmpty()) IDLE_ALPHA else UNSYNCED_ALPHA
                // Solo se puede tocar un verso que sepa a que segundo pertenece. Si la letra
                // no trae tiempos, el verso ni responde: antes daba el toque y no hacia nada.
                val conTiempo = lines.isNotEmpty() && lines[index].timeMs >= 0
                isClickable = conTiempo
                if (conTiempo) {
                    setOnClickListener { clicked ->
                        val time = clicked.tag as? Long
                        if (time != null && time >= 0) onLineClick?.invoke(time)
                    }
                }
            }
            column.addView(view)
        }
        post { column.setPadding(0, scroll.height / 2, 0, scroll.height / 2) }
    }

    /** La linea y, si el archivo la trae, su traduccion debajo en cuerpo menor. */
    private fun textoDeLinea(linea: LrcLine): CharSequence {
        val traduccion = linea.traduccion?.trim()
        if (traduccion.isNullOrEmpty()) return linea.text
        val texto = linea.text + "\n" + traduccion
        val spannable = SpannableString(texto)
        spannable.setSpan(
            RelativeSizeSpan(0.74f),
            linea.text.length + 1,
            texto.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    fun updatePosition(positionMs: Long) {
        if (lines.isEmpty()) return
        val index = LrcParser.indexAt(lines, positionMs)
        if (index == activeIndex) return
        activeIndex = index
        paint(index)
        val following = System.currentTimeMillis() - lastUserScrollAt > FOLLOW_PAUSE_MS
        if (index >= 0 && following) {
            val target = column.getChildAt(index) ?: return
            scroll.post {
                val y = (target.top - (scroll.height - target.height) / 2).coerceAtLeast(0)
                scroll.smoothScrollTo(0, y)
            }
        }
    }

    private fun paint(active: Int) {
        for (i in 0 until column.childCount) {
            val view = column.getChildAt(i) as? TextView ?: continue
            val isActive = i == active
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isActive) ACTIVE_SIZE_SP else IDLE_SIZE_SP)
            // Peso medio en vez de negrita sintetica: la negrita de Android engorda los trazos
            // y es lo que hacia que la letra se viera tosca al lado de Apple Music.
            view.setTypeface(
                Typeface.create(if (isActive) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
            )
            view.setShadowLayer(if (isActive) 14f else 8f, 0f, 2f, 0x99000000.toInt())
            view.alpha = if (isActive) ACTIVE_ALPHA else IDLE_ALPHA
        }
        lastActiveView = column.getChildAt(active) as? TextView
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
