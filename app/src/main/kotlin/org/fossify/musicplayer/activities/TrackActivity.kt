package org.fossify.musicplayer.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Size
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.SeekBar
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.os.bundleOf
import androidx.core.os.postDelayed
import androidx.core.view.GestureDetectorCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.getColoredDrawableWithColor
import org.fossify.commons.extensions.getFormattedDuration
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.value
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.MEDIUM_ALPHA
import org.fossify.musicplayer.R
import org.fossify.musicplayer.databinding.ActivityTrackBinding
import org.fossify.musicplayer.dialogs.SleepTimerSheet
import org.fossify.musicplayer.extensions.config
import org.fossify.musicplayer.extensions.getPlaybackSetting
import org.fossify.musicplayer.extensions.getTrackCoverArt
import org.fossify.musicplayer.extensions.getTrackFromUri
import org.fossify.musicplayer.extensions.isReallyPlaying
import org.fossify.musicplayer.extensions.loadGlideResource
import org.fossify.musicplayer.extensions.maybeRestartOnPrevious
import org.fossify.musicplayer.extensions.nextMediaItem
import org.fossify.musicplayer.extensions.sendCommand
import org.fossify.musicplayer.extensions.setRepeatMode
import org.fossify.musicplayer.extensions.shuffledMediaItemsIndices
import org.fossify.musicplayer.extensions.toTrack
import org.fossify.musicplayer.extensions.updatePlayPauseIcon
import org.fossify.musicplayer.fragments.PlaybackSpeedFragment
import org.fossify.musicplayer.helpers.EXTRA_SLEEP_SECONDS
import org.fossify.musicplayer.helpers.LrcParser
import org.fossify.musicplayer.helpers.LyricsRepository
import org.fossify.musicplayer.helpers.PlaybackSetting
import org.fossify.musicplayer.helpers.SEEK_INTERVAL_S
import org.fossify.musicplayer.interfaces.PlaybackSpeedListener
import org.fossify.musicplayer.models.LyricsEntity
import org.fossify.musicplayer.models.Track
import org.fossify.musicplayer.playback.CustomCommands
import org.fossify.musicplayer.playback.PlaybackService
import java.text.DecimalFormat
import kotlin.time.Duration.Companion.milliseconds

class TrackActivity : SimpleControllerActivity(), PlaybackSpeedListener {
    companion object {
        private const val SWIPE_DOWN_THRESHOLD = 100
        private const val SEEK_COALESCE_INTERVAL_MS = 150L
        private const val UPDATE_INTERVAL_MS = 150L
    }

    private var isThirdPartyIntent = false
    private lateinit var nextTrackPlaceholder: Drawable

    private val handler = Handler(Looper.getMainLooper())

    private val scope = CoroutineScope(Dispatchers.Default)
    private var seekJob: Job? = null
    private var seekCount = 0

    private var currentTrack: Track? = null
    private var lyricsTrackId = Long.MIN_VALUE

    private val binding by viewBinding(ActivityTrackBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupEdgeToEdge(padBottomSystem = listOf(binding.activityTrackActions))
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        nextTrackPlaceholder =
            resources.getColoredDrawableWithColor(R.drawable.ic_headset, Color.WHITE)
        setupButtons()
        setupFlingListener()

        binding.apply {
            activityTrackToolbar.setNavigationOnClickListener { finish() }
            nextTrackHolder.setOnClickListener {
                startActivity(Intent(applicationContext, QueueActivity::class.java))
            }

            isThirdPartyIntent = intent.action == Intent.ACTION_VIEW
            if (isThirdPartyIntent && (savedInstanceState == null || PlaybackService.currentMediaItem == null)) {
                initThirdPartyIntent()
                return
            }

            setupTrackInfo(PlaybackService.currentMediaItem)
            setupNextTrackInfo(PlaybackService.nextMediaItem)
            withPlayer {
                activityTrackPlayPause.updatePlayPauseIcon(
                    isPlaying = isReallyPlaying,
                    color = Color.WHITE
                )
            }
            updatePlayerState()
        }
    }

    override fun onResume() {
        super.onResume()
        updatePlayerState()
        updateTrackInfo()
        updateLyricsToggle()
    }

    override fun onPause() {
        super.onPause()
        cancelProgressUpdate()
    }

    override fun onStop() {
        super.onStop()
        cancelProgressUpdate()
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelProgressUpdate()
        if (isThirdPartyIntent && !isChangingConfigurations) {
            withPlayer {
                if (!isReallyPlaying) {
                    sendCommand(CustomCommands.CLOSE_PLAYER)
                }
            }
        }
    }

    private fun setupTrackInfo(item: MediaItem?) {
        val track = item?.toTrack() ?: return
        currentTrack = track

        setupCoverArt(track)
        binding.apply {
            activityTrackTitle.text = track.title
            activityTrackArtist.text = track.artist
            activityTrackTitle.setOnLongClickListener {
                copyToClipboard(activityTrackTitle.value)
                true
            }

            activityTrackArtist.setOnLongClickListener {
                copyToClipboard(activityTrackArtist.value)
                true
            }

            activityTrackProgressbar.max = track.duration
            activityTrackProgressMax.text = track.duration.getFormattedDuration()
        }

        loadLyrics(track)
    }

    private fun initThirdPartyIntent() {
        getTrackFromUri(intent.data) { track ->
            runOnUiThread {
                if (track != null) {
                    prepareAndPlay(listOf(track), startActivity = false)
                } else {
                    toast(org.fossify.commons.R.string.unknown_error_occurred)
                    finish()
                }
            }
        }
    }

    private fun setupButtons() = binding.apply {
        activityTrackToggleShuffle.setOnClickListener { withPlayer { toggleShuffle() } }
        activityTrackPrevious.setOnClickListener { seekToPrevious() }
        activityTrackPlayPause.setOnClickListener { togglePlayback() }
        activityTrackNext.setOnClickListener { seekToNext() }
        activityTrackProgressCurrent.setOnClickListener { seekBack() }
        activityTrackProgressMax.setOnClickListener { seekForward() }
        activityTrackPlaybackSetting.setOnClickListener { togglePlaybackSetting() }
        activityTrackSpeed.setOnClickListener { showPlaybackSpeedPicker() }
        activityTrackLyricsToggle.setOnClickListener { toggleLyrics() }
        activityTrackSleepTimer.setOnClickListener { showSleepTimerSheet() }
        activityTrackLyrics.onLineClick = { timeMs ->
            withPlayer { seekTo(timeMs) }
        }
        setupShuffleButton()
        setupPlaybackSettingButton()
        setupSeekbar()

        arrayOf(activityTrackPrevious, activityTrackPlayPause, activityTrackNext).forEach {
            it.applyColorFilter(Color.WHITE)
        }
    }

    private var haySiguientePista = false

    private fun setupNextTrackInfo(item: MediaItem?) {
        val track = item?.toTrack()
        if (track == null) {
            haySiguientePista = false
            binding.nextTrackHolder.beGone()
            return
        }

        haySiguientePista = true
        binding.nextTrackHolder.beGone()
        val artist =
            if (track.artist.trim().isNotEmpty() && track.artist != MediaStore.UNKNOWN_STRING) {
                " • ${track.artist}"
            } else {
                ""
            }

        @SuppressLint("SetTextI18n")
        binding.nextTrackLabel.text = "${getString(R.string.next_track)} ${track.title}$artist"

        getTrackCoverArt(track) { coverArt ->
            val cornerRadius =
                resources.getDimension(org.fossify.commons.R.dimen.rounded_corner_radius_small)
                    .toInt()
            val wantedSize = resources.getDimension(R.dimen.song_image_size).toInt()

            // change cover image manually only once loaded successfully to avoid blinking at fails and placeholders
            loadGlideResource(
                model = coverArt,
                options = RequestOptions().transform(CenterCrop(), RoundedCorners(cornerRadius)),
                size = Size(wantedSize, wantedSize),
                onLoadFailed = {
                    runOnUiThread {
                        binding.nextTrackImage.setImageDrawable(nextTrackPlaceholder)
                    }
                },
                onResourceReady = {
                    runOnUiThread {
                        binding.nextTrackImage.setImageDrawable(it)
                    }
                }
            )
        }
    }

    private fun setupCoverArt(track: Track) {
        getTrackCoverArt(track) { coverArt ->
            val wantedSize = resources.displayMetrics.widthPixels

            // change cover image manually only once loaded successfully to avoid blinking at fails and placeholders
            loadGlideResource(
                model = coverArt,
                options = RequestOptions().transform(CenterCrop()),
                size = Size(wantedSize, wantedSize),
                onLoadFailed = {
                    val placeholder = resources.getDrawable(R.drawable.ic_music_note_vector)
                    runOnUiThread {
                        binding.activityTrackImage.setImageDrawable(placeholder)
                    }
                },
                onResourceReady = {
                    val bitmap = (it as? BitmapDrawable)?.bitmap
                    runOnUiThread {
                        binding.activityTrackImage.setImageDrawable(it)
                        if (bitmap != null) {
                            applyCoverBackground(bitmap)
                            binding.activityTrackLyrics.onFondo = { difuminada ->
                                binding.activityTrackFondoLetra.setImageBitmap(difuminada)
                            }
                            binding.activityTrackLyrics.setCover(bitmap)
                        }
                    }
                }
            )
        }
    }

    /** Paints the screen with a dark version of the cover colors, as in the approved mockup. */
    private fun applyCoverBackground(bitmap: Bitmap) {
        val average = averageColor(bitmap)
        val top = shade(average, 0.55f)
        val bottom = shade(average, 0.12f)
        binding.activityTrackRoot.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(top, bottom)
        )
    }

    private fun averageColor(bitmap: Bitmap): Int {
        val stepX = (bitmap.width / 16).coerceAtLeast(1)
        val stepY = (bitmap.height / 16).coerceAtLeast(1)
        var red = 0L
        var green = 0L
        var blue = 0L
        var count = 0

        var x = 0
        while (x < bitmap.width) {
            var y = 0
            while (y < bitmap.height) {
                val pixel = bitmap.getPixel(x, y)
                red += Color.red(pixel)
                green += Color.green(pixel)
                blue += Color.blue(pixel)
                count++
                y += stepY
            }
            x += stepX
        }

        if (count == 0) return Color.BLACK
        return Color.rgb((red / count).toInt(), (green / count).toInt(), (blue / count).toInt())
    }

    private fun shade(color: Int, factor: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[2] = (hsv[2] * factor).coerceIn(0f, 1f)
        return Color.HSVToColor(hsv)
    }

    private fun loadLyrics(track: Track, forceRefresh: Boolean = false) {
        if (!forceRefresh && lyricsTrackId == track.mediaStoreId) return
        lyricsTrackId = track.mediaStoreId

        binding.activityTrackLyrics.clear()
        binding.activityTrackLyrics.setTrackInfo(track.title, track.artist)
        updateLyricsToggle()

        LyricsRepository.getLyrics(this, track, forceRefresh) { entity ->
            runOnUiThread {
                if (currentTrack?.mediaStoreId != track.mediaStoreId) return@runOnUiThread
                applyLyrics(entity)
            }
        }
    }

    private fun applyLyrics(entity: LyricsEntity?) {
        val synced = LrcParser.parse(entity?.syncedLrc)
        if (synced.isNotEmpty()) {
            binding.activityTrackLyrics.setLines(synced)
        } else {
            binding.activityTrackLyrics.setUnsynced(LrcParser.splitPlain(entity?.plainText))
        }
        updateLyricsToggle()
    }

    private fun updateLyricsToggle() {
        val hasLyrics = binding.activityTrackLyrics.hasContent()
        val show = config.showLyrics && hasLyrics
        binding.activityTrackLyrics.beVisibleIf(show)
        // El fondo es la caratula difuminada en las dos vistas: con letra se oscurece mas
        // para que el texto se lea, y sin letra queda suave detras de la portada.
        binding.activityTrackScrim.beVisible()
        binding.activityTrackFondoLetra.beVisible()
        binding.activityTrackScrim.alpha = if (show) 1f else 0.5f
        binding.activityTrackFondoLetra.alpha = if (show) 0.55f else 0.42f
        // Con la letra en pantalla, el titulo y el artista quedan debajo del velo:
        // se esconden para que no se lean a medias por detras de la letra.
        binding.activityTrackTitle.beVisibleIf(!show)
        binding.activityTrackArtist.beVisibleIf(!show)
        binding.activityTrackLyricsToggle.isSelected = config.showLyrics
        applyLyricsLayout(show)
    }

    /**
     * Con la letra en pantalla la caratula grande se va: su caja queda invisible y crece
     * hasta ocupar el hueco libre, de modo que el area de letra (que va de la barra de
     * arriba a la barra de progreso) llene la pantalla hasta los controles.
     * Sin letra vuelve a su proporcion 1:1.
     */
    private fun applyLyricsLayout(show: Boolean, intento: Int = 0) {
        val caratula = binding.activityTrackCover
        val parametros = caratula.layoutParams as? ConstraintLayout.LayoutParams ?: return
        if (!show) {
            caratula.visibility = View.VISIBLE
            parametros.width = 0
            parametros.height = 0
            parametros.dimensionRatio = "1:1"
            parametros.matchConstraintPercentWidth = 0.58f
            caratula.layoutParams = parametros
            binding.nextTrackHolder.beGone()
            return
        }

        // Con la letra en pantalla la fila de "siguiente" sobra: se va y la letra gana su alto.
        val raiz = binding.activityTrackRoot
        val contenedor = binding.activityTrackHolder
        if (raiz.height == 0 || contenedor.height == 0 || caratula.height == 0) {
            if (intento < 8) {
                raiz.postDelayed({ applyLyricsLayout(true, intento + 1) }, 200L)
            }
            return
        }

        // Lo que sobra por debajo de las pastillas es justo lo que puede crecer la caja:
        // la fila de "siguiente" esta oculta, asi que el contenido acaba ahi.
        val finContenido = binding.activityTrackActions.bottom
        if (finContenido <= 0) {
            if (intento < 8) {
                raiz.postDelayed({ applyLyricsLayout(true, intento + 1) }, 200L)
            }
            return
        }
        // Altura calculada desde cero cada vez, no sumando al alto actual: si se llama dos
        // veces, sumar dejaria la caja a medias o la encogeria con una medida vieja.
        // El bloque de abajo y el hueco hasta la portada no cambian, asi que la cuenta es estable.
        val bloqueAbajo = (finContenido - binding.activityTrackProgressbar.top).coerceAtLeast(0)
        val hueco = (binding.activityTrackProgressbar.top - caratula.bottom).coerceAtLeast(0)
        val alturaDeseada = contenedor.height - contenedor.paddingBottom - bloqueAbajo - hueco - caratula.top
        val sobra = (alturaDeseada - caratula.height).coerceAtLeast(0)
        parametros.width = 0
        parametros.height = caratula.height + sobra
        parametros.dimensionRatio = null
        parametros.matchConstraintPercentWidth = 0.58f
        caratula.layoutParams = parametros
        caratula.visibility = View.INVISIBLE
    }

    private fun toggleLyrics() {
        if (!binding.activityTrackLyrics.hasContent()) {
            val track = currentTrack
            if (track != null) {
                loadLyrics(track, forceRefresh = true)
                toast(R.string.lyrics_not_found)
            }
            return
        }

        config.showLyrics = !config.showLyrics
        updateLyricsToggle()
    }

    private fun showSleepTimerSheet() {
        val sheet = SleepTimerSheet()
        sheet.onPicked = { seconds ->
            when (seconds) {
                SleepTimerSheet.CLEAR_TIMER -> {
                    withPlayer { sendCommand(CustomCommands.CLEAR_SLEEP_TIMER) }
                    toast(R.string.sleep_timer_cleared)
                }

                SleepTimerSheet.END_OF_SONG -> {
                    config.playbackSetting = PlaybackSetting.STOP_AFTER_CURRENT_TRACK
                    withPlayer { setRepeatMode(PlaybackSetting.STOP_AFTER_CURRENT_TRACK) }
                    setupPlaybackSettingButton(PlaybackSetting.STOP_AFTER_CURRENT_TRACK)
                    toast(R.string.stop_playback_after_current_song)
                }

                else -> {
                    config.lastSleepTimerSeconds = seconds
                    withPlayer {
                        sendCommand(
                            CustomCommands.SET_SLEEP_TIMER,
                            bundleOf(EXTRA_SLEEP_SECONDS to seconds)
                        )
                    }
                    toast("${getString(R.string.sleep_timer_title)}: ${seconds.getFormattedDuration()}")
                }
            }
        }
        sheet.show(supportFragmentManager, "sleep_timer")
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupFlingListener() {
        val flingListener = object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (e1 != null) {
                    if (velocityY > 0 && velocityY > velocityX && e2.y - e1.y > SWIPE_DOWN_THRESHOLD) {
                        finish()
                        overridePendingTransition(0, org.fossify.commons.R.anim.slide_down)
                    }
                }
                return super.onFling(e1, e2, velocityX, velocityY)
            }
        }

        val gestureDetector = GestureDetectorCompat(this, flingListener)
        binding.activityTrackHolder.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun toggleShuffle() {
        val isShuffleEnabled = !config.isShuffleEnabled
        config.isShuffleEnabled = isShuffleEnabled
        toast(if (isShuffleEnabled) R.string.shuffle_enabled else R.string.shuffle_disabled)
        setupShuffleButton()
        withPlayer {
            shuffleModeEnabled = config.isShuffleEnabled
            setupNextTrackInfo(nextMediaItem)
        }
    }

    private fun setupShuffleButton(isShuffleEnabled: Boolean = config.isShuffleEnabled) {
        binding.activityTrackToggleShuffle.apply {
            applyColorFilter(if (isShuffleEnabled) Color.WHITE else Color.WHITE)
            alpha = if (isShuffleEnabled) 1f else MEDIUM_ALPHA
            contentDescription =
                getString(if (isShuffleEnabled) R.string.disable_shuffle else R.string.enable_shuffle)
        }
    }

    private fun seekBack() {
        binding.activityTrackProgressbar.progress += -SEEK_INTERVAL_S
        withPlayer { seekBack() }
    }

    private fun seekForward() {
        binding.activityTrackProgressbar.progress += SEEK_INTERVAL_S
        withPlayer { seekForward() }
    }

    private fun togglePlaybackSetting() {
        val newPlaybackSetting = config.playbackSetting.nextPlaybackOption
        config.playbackSetting = newPlaybackSetting
        toast(newPlaybackSetting.descriptionStringRes)
        setupPlaybackSettingButton()
        withPlayer {
            setRepeatMode(newPlaybackSetting)
        }
    }

    private fun maybeUpdatePlaybackSettingButton(playbackSetting: PlaybackSetting) {
        if (config.playbackSetting != PlaybackSetting.STOP_AFTER_CURRENT_TRACK) {
            setupPlaybackSettingButton(playbackSetting)
        }
    }

    private fun setupPlaybackSettingButton(playbackSetting: PlaybackSetting = config.playbackSetting) {
        binding.activityTrackPlaybackSetting.apply {
            contentDescription = getString(playbackSetting.contentDescriptionStringRes)
            setImageResource(playbackSetting.iconRes)

            val isRepeatOff = playbackSetting == PlaybackSetting.REPEAT_OFF

            alpha = if (isRepeatOff) MEDIUM_ALPHA else 1f
            applyColorFilter(Color.WHITE)
        }
    }

    private fun setupSeekbar() {
        updatePlaybackSpeed(config.playbackSpeed)

        binding.activityTrackProgressbar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                    val formattedProgress = progress.getFormattedDuration()
                    binding.activityTrackProgressCurrent.text = formattedProgress
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) {}

                override fun onStopTrackingTouch(seekBar: SeekBar) = withPlayer {
                    seekTo(seekBar.progress * 1000L)
                }
            })
    }

    private fun showPlaybackSpeedPicker() {
        val fragment = PlaybackSpeedFragment()
        fragment.show(supportFragmentManager, PlaybackSpeedFragment::class.java.simpleName)
        fragment.setListener(this)
    }

    override fun updatePlaybackSpeed(speed: Float) {
        @SuppressLint("SetTextI18n")
        binding.activityTrackSpeed.text = "${DecimalFormat("#.##").format(speed)}x"
        withPlayer {
            setPlaybackSpeed(speed)
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) = updatePlayerState()

    override fun onIsPlayingChanged(isPlaying: Boolean) = updatePlayerState()

    override fun onRepeatModeChanged(repeatMode: Int) {
        maybeUpdatePlaybackSettingButton(getPlaybackSetting(repeatMode))
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        setupShuffleButton(shuffleModeEnabled)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        super.onMediaItemTransition(mediaItem, reason)
        if (mediaItem == null) {
            finish()
        } else {
            binding.activityTrackProgressbar.progress = 0
            updateTrackInfo()
        }
    }

    private fun updateTrackInfo() {
        withPlayer {
            setupTrackInfo(PlaybackService.currentMediaItem)
            setupNextTrackInfo(PlaybackService.nextMediaItem)
        }
    }

    private fun updatePlayerState() {
        withPlayer {
            val isPlaying = isReallyPlaying
            if (isPlaying) {
                scheduleProgressUpdate()
            } else {
                cancelProgressUpdate()
            }

            updateProgress(currentPosition)
            updatePlayPause(isPlaying)
            setupShuffleButton(shuffleModeEnabled)
            maybeUpdatePlaybackSettingButton(getPlaybackSetting(repeatMode))
        }
    }

    private fun scheduleProgressUpdate() {
        cancelProgressUpdate()
        withPlayer {
            val delayInMillis = (UPDATE_INTERVAL_MS / config.playbackSpeed).toLong()
            handler.postDelayed(delayInMillis = delayInMillis) {
                updateProgress(currentPosition)
                scheduleProgressUpdate()
            }
        }
    }

    private fun cancelProgressUpdate() {
        handler.removeCallbacksAndMessages(null)
    }

    private fun updateProgress(currentPosition: Long) {
        binding.activityTrackProgressbar.progress =
            currentPosition.milliseconds.inWholeSeconds.toInt()
        binding.activityTrackLyrics.updatePosition(currentPosition)
    }

    private fun updatePlayPause(isPlaying: Boolean) {
        binding.activityTrackPlayPause.updatePlayPauseIcon(isPlaying, Color.WHITE)
    }

    private fun seekToNext() {
        seekCount += 1
        seekWithDelay()
    }

    private fun seekToPrevious() {
        withPlayer {
            if (maybeRestartOnPrevious()) return@withPlayer
            seekCount -= 1
            seekWithDelay()
        }
    }

    /**
     * This is here so the player can quickly seek next/previous without doing too much work.
     * It probably won't be needed once https://github.com/androidx/media/issues/81 is resolved.
     */
    private fun seekWithDelay() {
        seekJob?.cancel()
        seekJob = scope.launch {
            delay(timeMillis = SEEK_COALESCE_INTERVAL_MS)
            if (seekCount != 0) {
                seekByCount(seekCount)
            }
        }
    }

    private fun seekByCount(count: Int) {
        withPlayer {
            if (currentMediaItem == null) {
                return@withPlayer
            }

            val currentIndex = currentMediaItemIndex
            val mediaItemCount = mediaItemCount
            val seekIndex = if (shuffleModeEnabled) {
                val shuffledIndex = shuffledMediaItemsIndices.indexOf(currentIndex)
                val seekIndex = rotateIndex(mediaItemCount, shuffledIndex + count)
                shuffledMediaItemsIndices.getOrNull(seekIndex) ?: return@withPlayer
            } else {
                rotateIndex(mediaItemCount, currentIndex + count)
            }

            play()
            seekTo(seekIndex, 0)
            seekCount = 0
        }
    }

    private fun rotateIndex(total: Int, index: Int): Int {
        return (index % total + total) % total
    }
}
