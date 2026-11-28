package org.jellyfin.playback.media3.exoplayer

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PlaybackBufferBudgetTests : FunSpec({
	val mib = 1024 * 1024

	test("the BRAVIA heap leaves five sixths available for other allocations") {
		playbackBufferTargetBytes(182452224L, false) shouldBe 29 * mib
	}

	test("small heaps receive a proportional target capped at 32 MiB") {
		playbackBufferTargetBytes(96L * mib, false) shouldBe 16 * mib
		playbackBufferTargetBytes(256L * mib, false) shouldBe 32 * mib
	}

	test("larger heaps retain Media3 defaults unless Android reports a low RAM device") {
		playbackBufferTargetBytes(256L * mib + 1, false) shouldBe null
		playbackBufferTargetBytes(512L * mib, true) shouldBe 32 * mib
	}
})
