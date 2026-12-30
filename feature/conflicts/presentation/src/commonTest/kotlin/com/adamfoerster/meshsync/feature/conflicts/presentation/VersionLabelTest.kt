package com.adamfoerster.meshsync.feature.conflicts.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.adamfoerster.meshsync.core.domain.model.DeviceId
import com.adamfoerster.meshsync.core.domain.model.DeviceRef
import com.adamfoerster.meshsync.core.presentation.UiText
import com.adamfoerster.meshsync.feature.conflicts.domain.model.Conflict
import com.adamfoerster.meshsync.feature.conflicts.domain.model.ConflictKind
import com.adamfoerster.meshsync.feature.conflicts.domain.model.ConflictVersion
import com.adamfoerster.meshsync.feature.conflicts.domain.model.VersionSide
import com.adamfoerster.meshsync.feature.conflicts.presentation.common.versionUis
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.Res
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.side_copy
import com.adamfoerster.meshsync.feature.conflicts.presentation.resources.side_current
import kotlin.test.Test

class VersionLabelTest {

    private val phone = DeviceRef(DeviceId("AAAAAAA"), "Phone", isLocal = true)
    private val laptop = DeviceRef(DeviceId("BBBBBBB"), "Laptop", isLocal = false)

    private fun conflict(current: DeviceRef?, copy: DeviceRef?) = Conflict(
        folderId = "f",
        folderLabel = "Folder",
        folderRoot = "/f",
        path = "a.md",
        kind = ConflictKind.TEXT,
        current = ConflictVersion(VersionSide.CURRENT, "a.md", 1, null, current),
        copy = ConflictVersion(VersionSide.COPY, "a.copy.md", 1, null, copy),
        hunkCount = 1,
    )

    @Test
    fun sameAuthorOnBothSidesNamesTheSidesInstead() {
        for (author in listOf(phone, laptop, null)) {
            val (first, second) = conflict(author, author).versionUis()

            assertThat((first.author as UiText.Resource).id).isEqualTo(Res.string.side_current)
            assertThat((second.author as UiText.Resource).id).isEqualTo(Res.string.side_copy)
            assertThat(first.sameAuthor).isTrue()
        }
    }

    @Test
    fun differentAuthorsKeepTheDeviceNames() {
        val (first, second) = conflict(current = laptop, copy = phone).versionUis()

        assertThat(second.author).isEqualTo(UiText.DynamicString("Laptop"))
        assertThat(first.isLocal).isTrue()
        assertThat(first.sameAuthor).isFalse()
    }
}
