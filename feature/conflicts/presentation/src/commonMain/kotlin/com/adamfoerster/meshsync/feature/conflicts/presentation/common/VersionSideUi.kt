package com.adamfoerster.meshsync.feature.conflicts.presentation.common

import com.adamfoerster.meshsync.core.presentation.UiText
import com.adamfoerster.meshsync.core.presentation.displayName
import com.adamfoerster.meshsync.core.presentation.formatBytes
import com.adamfoerster.meshsync.core.presentation.formatClock
import com.adamfoerster.meshsync.core.presentation.initialOf
import com.adamfoerster.meshsync.core.presentation.toDayAndTimeUiText
import com.adamfoerster.meshsync.feature.conflicts.domain.merge.TextDifference
import com.adamfoerster.meshsync.feature.conflicts.domain.model.Conflict
import com.adamfoerster.meshsync.feature.conflicts.domain.model.ConflictVersion
import com.adamfoerster.meshsync.feature.conflicts.domain.model.VersionSide
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.Res
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.difference_final_newline
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.difference_line_endings
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.difference_several
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.side_copy
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.side_current

/** Why two texts with no differing passages are still different files; null when there is nothing to say. */
fun Set<TextDifference>.toUiText(): UiText? = when {
    isEmpty() -> null
    size > 1 -> UiText.Resource(Res.string.difference_several)
    else -> UiText.Resource(
        when (first()) {
            TextDifference.LINE_ENDINGS -> Res.string.difference_line_endings
            TextDifference.FINAL_NEWLINE -> Res.string.difference_final_newline
        },
    )
}

/** One version as the screens show it: who made it and when. */
data class VersionUi(
    val side: VersionSide,
    val author: UiText,
    /** "N" for "Notebook da Ana"; null for this phone, which shows the phone glyph instead. */
    val initial: String,
    val isLocal: Boolean,
    val clock: String?,
    val dayAndTime: UiText?,
    val size: String,
    /** Both versions would be labelled with the same device, so [author] names the side instead. */
    val sameAuthor: Boolean = false,
)

/**
 * The resolvers always put this phone's version first (green) and the other device's second (blue),
 * whichever of them Syncthing left at the original name.
 */
fun Conflict.orderedVersions(): Pair<ConflictVersion, ConflictVersion> =
    if (copy.author?.isLocal == true && current.author?.isLocal != true) copy to current else current to copy

/**
 * [orderedVersions] ready for the screens. When both sides have the same author (or both are unknown)
 * the name says nothing: the current one is only the device that edited the file *last*, not who won
 * the conflict. The sides are then labelled "current version" and "conflict copy".
 */
fun Conflict.versionUis(): Pair<VersionUi, VersionUi> {
    val sameAuthor = current.author?.id == copy.author?.id
    val (first, second) = orderedVersions()
    return first.toUi(sameAuthor) to second.toUi(sameAuthor)
}

private fun ConflictVersion.toUi(sameAuthor: Boolean): VersionUi = VersionUi(
    side = side,
    author = when {
        !sameAuthor -> author.displayName()
        side == VersionSide.CURRENT -> UiText.Resource(Res.string.side_current)
        else -> UiText.Resource(Res.string.side_copy)
    },
    initial = initialOf(author?.name ?: "?"),
    isLocal = author?.isLocal == true,
    clock = modified?.formatClock(),
    dayAndTime = modified?.toDayAndTimeUiText(),
    size = formatBytes(size),
    sameAuthor = sameAuthor,
)
