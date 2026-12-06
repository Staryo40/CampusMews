package com.staryo.campusmews.feature.common.rule

import kotlin.uuid.Uuid

fun isFirstGuessShown(
    revealedProfileId: Uuid?,
    revealedName: String?,
    currentProfileId: Uuid,
): Boolean = if (revealedProfileId == null) revealedName != null else revealedProfileId != currentProfileId
