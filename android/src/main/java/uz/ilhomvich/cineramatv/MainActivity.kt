package uz.ilhomvich.cineramatv

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import android.widget.FrameLayout
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
    private lateinit var player: ExoPlayer
    private lateinit var root: FrameLayout
    private lateinit var channelLabel: TextView
    private lateinit var pad: View
    private lateinit var padValue: TextView
    private var channel = 1
    private var entered = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()

        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val video = PlayerView(this).apply {
            useController = false
            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        root.addView(video)

        channelLabel = TextView(this).apply {
            text = "CH 1"
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(16, 9, 16, 9)
            background = rounded(Color.argb(155, 0, 0, 0), 18)
        }
        root.addView(channelLabel, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply { setMargins(0, 22, 24, 0) })

        pad = createNumPad()
        pad.visibility = View.GONE
        root.addView(pad, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END
        ).apply { setMargins(0, 0, 24, 24) })

        setContentView(root)
        player = ExoPlayer.Builder(this).build()
        video.player = player
        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                channelLabel.text = "CH $channel  •  STREAM ERROR"
            }
        })
        tune(channel)
        root.isFocusableInTouchMode = true
        root.requestFocus()
    }

    private fun createNumPad(): View {
        val panel = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(14, 12, 14, 14)
            background = rounded(Color.argb(225, 18, 20, 25), 20)
        }
        padValue = TextView(this).apply {
            text = "Kanal: "
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(8, 4, 8, 12)
        }
        panel.addView(padValue)
        val grid = GridLayout(this).apply { columnCount = 3 }
        val keys = listOf("1","2","3","4","5","6","7","8","9","⌫","0","OK")
        keys.forEach { key ->
            val b = Button(this).apply {
                text = key
                textSize = 17f
                isAllCaps = false
                setOnClickListener { pressPad(key) }
            }
            grid.addView(b, GridLayout.LayoutParams().apply {
                width = dp(66); height = dp(52)
                setMargins(dp(3), dp(3), dp(3), dp(3))
            })
        }
        panel.addView(grid)
        return panel
    }

    private fun pressPad(key: String) {
        when (key) {
            "OK" -> commitNumber()
            "⌫" -> { entered = entered.dropLast(1); updatePad() }
            else -> {
                if (entered.length < 4) entered += key
                updatePad()
            }
        }
    }

    private fun updatePad() { padValue.text = "Kanal: $entered" }

    private fun showPad() {
        entered = ""
        updatePad()
        pad.visibility = View.VISIBLE
        pad.requestFocus()
    }

    private fun commitNumber() {
        val n = entered.toIntOrNull()
        if (n != null && n > 0) tune(n)
        pad.visibility = View.GONE
        root.requestFocus()
    }

    private fun tune(number: Int) {
        channel = number.coerceAtLeast(1)
        val stream = 1000 + channel
        channelLabel.text = "CH $channel"
        val url = "https://stream2.cinerama.uz/$stream/tracks-v1a1/mono.m3u8"
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (pad.visibility == View.VISIBLE) {
            when (keyCode) {
                KeyEvent.KEYCODE_BACK -> { pad.visibility = View.GONE; root.requestFocus(); return true }
                KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> { commitNumber(); return true }
                KeyEvent.KEYCODE_DEL -> { pressPad("⌫"); return true }
                in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                    pressPad((keyCode - KeyEvent.KEYCODE_0).toString()); return true
                }
            }
            return super.onKeyDown(keyCode, event)
        }
        when (keyCode) {
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                if (entered.length < 4) entered += (keyCode - KeyEvent.KEYCODE_0).toString()
                if (entered.length == 4) commitNumber()
                return true
            }
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> { showPad(); return true }
            KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_PAGE_UP -> { tune(channel + 1); return true }
            KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_PAGE_DOWN -> { tune((channel - 1).coerceAtLeast(1)); return true }
            KeyEvent.KEYCODE_BACK -> return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun hideSystemUi() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (::player.isInitialized) player.release()
        super.onDestroy()
    }
}
