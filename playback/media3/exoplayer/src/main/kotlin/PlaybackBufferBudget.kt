package org.jellyfin.playback.media3.exoplayer

import android.app.ActivityManager
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.getSystemService
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl

private const val MIB = 1024 * 1024
private const val SMALL_HEAP_BYTES = 256L * MIB
private const val MAX_TARGET_BYTES = 32 * MIB
private const val HEAP_SHARE_DIVISOR = 6

internal fun playbackBufferTargetBytes(maxHeapBytes: Long, isLowRamDevice: Boolean): Int? {
	if (maxHeapBytes > SMALL_HEAP_BYTES && !isLowRamDevice) return null

	// Leave room for the UI, stream metadata and allocations outside Media3's sample queues.
	return (maxHeapBytes / HEAP_SHARE_DIVISOR).coerceIn(1, MAX_TARGET_BYTES.toLong()).toInt()
}

@OptIn(UnstableApi::class)
fun DefaultLoadControl.Builder.applyPlaybackBufferBudget(context: Context): DefaultLoadControl.Builder = apply {
	val isLowRamDevice = context.getSystemService<ActivityManager>()?.isLowRamDevice == true
	playbackBufferTargetBytes(Runtime.getRuntime().maxMemory(), isLowRamDevice)?.let { target ->
		setTargetBufferBytes(target)
		setPrioritizeTimeOverSizeThresholds(false)
	}
}
