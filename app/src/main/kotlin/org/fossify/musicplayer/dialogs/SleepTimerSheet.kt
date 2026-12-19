package org.fossify.musicplayer.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import org.fossify.musicplayer.databinding.DialogSleepTimerSheetBinding

/**
 * Bottom sheet with the sleep timer options. It only reports the choice; the playback service
 * owns the countdown, exactly as it did when the timer lived in the three dot menu.
 */
class SleepTimerSheet : BottomSheetDialogFragment() {

    companion object {
        const val END_OF_SONG = -1
        const val CLEAR_TIMER = 0
    }

    var onPicked: ((Int) -> Unit)? = null

    private var _binding: DialogSleepTimerSheetBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSleepTimerSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val options = listOf(
            binding.sleepTimerTen to 10 * 60,
            binding.sleepTimerTwenty to 20 * 60,
            binding.sleepTimerThirty to 30 * 60,
            binding.sleepTimerSixty to 60 * 60,
            binding.sleepTimerTwoHours to 2 * 60 * 60,
            binding.sleepTimerEndOfSong to END_OF_SONG
        )

        options.forEach { (chip, seconds) ->
            chip.setOnClickListener {
                onPicked?.invoke(seconds)
                dismiss()
            }
        }

        binding.sleepTimerClear.setOnClickListener {
            onPicked?.invoke(CLEAR_TIMER)
            dismiss()
        }

        binding.sleepTimerCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
