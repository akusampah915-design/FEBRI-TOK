package com.kingfebri.febritok.minivids.data.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import java.util.Random

data class VideoEngagement(
    val likes: Int,
    val comments: Int,
    val bookmarks: Int,
    val shares: Int
)

object VideoEngagementGenerator {
    private val idSymbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val dotFormat = DecimalFormat("#,###", idSymbols)
    private val oneDecimalFormat = DecimalFormat("0.#", idSymbols)

    /**
     * Generates deterministic realistic engagement counts per video ID + URL.
     * Scrolling away and back keeps the exact same numbers for a given video,
     * while different videos always display distinct numbers.
     */
    fun forVideo(video: VideoItem): VideoEngagement {
        val seed = ("${video.id}|${video.videoUrl}").hashCode().toLong() xor 0x5EED_FE81L
        val rng = Random(seed)

        val likes = when (rng.nextInt(10)) {
            in 0..2 -> 420 + rng.nextInt(2_400)         // 420 .. 2.820
            in 3..7 -> 3_000 + rng.nextInt(28_000)      // 3 rb .. 31 rb
            else -> 32_000 + rng.nextInt(85_000)        // 32 rb .. 117 rb
        }
        val comments = 28 + rng.nextInt(940)            // 28 .. 968
        val bookmarks = 140 + rng.nextInt(4_600)        // 140 .. 4.740
        val shares = 95 + rng.nextInt(3_900)            // 95 .. 3.995

        return VideoEngagement(
            likes = likes,
            comments = comments,
            bookmarks = bookmarks,
            shares = shares
        )
    }

    fun formatShortLikes(count: Int): String {
        return when {
            count >= 1_000_000 -> "${oneDecimalFormat.format(count / 1_000_000.0)} jt"
            count >= 10_000 -> "${(count / 1_000)} rb"
            count >= 1_000 -> "${oneDecimalFormat.format(count / 1_000.0)} rb"
            else -> dotFormat.format(count.coerceAtLeast(0))
        }
    }

    fun formatDotCount(count: Int): String {
        return dotFormat.format(count.coerceAtLeast(0))
    }

    /**
     * Generates a deterministic, persistent view count label per video ID + URL
     * using compact Indonesian formats (e.g. "10jt", "2jt", "500rb", "1,4jt").
     */
    fun viewsForVideo(video: VideoItem): String {
        val seed = ("${video.id}|${video.videoUrl}|views").hashCode().toLong() xor 0x3C6E_F372L
        val rng = Random(seed)
        val rawViews = when (rng.nextInt(10)) {
            in 0..2 -> (120L + rng.nextInt(860)) * 1_000L                 // 120rb .. 980rb (e.g. "500rb")
            in 3..6 -> {
                if (rng.nextBoolean()) {
                    (1L + rng.nextInt(9)) * 1_000_000L                     // 1jt .. 9jt (e.g. "2jt")
                } else {
                    1_000_000L + (rng.nextInt(89) * 100_000L)              // 1,0jt .. 9,8jt
                }
            }
            else -> (10L + rng.nextInt(39)) * 1_000_000L                   // 10jt .. 48jt (e.g. "10jt")
        }
        return formatCompactViews(rawViews)
    }

    fun formatCompactViews(count: Long): String {
        val safe = count.coerceAtLeast(0L)
        return when {
            safe >= 10_000_000L -> "${safe / 1_000_000L}jt"
            safe >= 1_000_000L -> "${oneDecimalFormat.format(safe / 1_000_000.0)}jt"
            safe >= 1_000L -> "${safe / 1_000L}rb"
            else -> dotFormat.format(safe)
        }
    }
}
