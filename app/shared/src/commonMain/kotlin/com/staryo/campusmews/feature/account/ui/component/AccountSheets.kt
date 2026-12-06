package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.account
import campusmews.app.shared.generated.resources.account_delete
import campusmews.app.shared.generated.resources.account_delete_line
import campusmews.app.shared.generated.resources.account_sign_out
import campusmews.app.shared.generated.resources.account_signed_in_as
import campusmews.app.shared.generated.resources.account_signed_in_with
import campusmews.app.shared.generated.resources.cancel
import campusmews.app.shared.generated.resources.delete_failed
import campusmews.app.shared.generated.resources.delete_goes
import campusmews.app.shared.generated.resources.delete_goes_login
import campusmews.app.shared.generated.resources.delete_goes_what
import campusmews.app.shared.generated.resources.delete_photos
import campusmews.app.shared.generated.resources.delete_photos_line
import campusmews.app.shared.generated.resources.delete_stays
import campusmews.app.shared.generated.resources.delete_stays_what
import campusmews.app.shared.generated.resources.delete_title
import campusmews.app.shared.generated.resources.delete_type
import campusmews.app.shared.generated.resources.edit_generated
import campusmews.app.shared.generated.resources.edit_not_saved
import campusmews.app.shared.generated.resources.edit_picture
import campusmews.app.shared.generated.resources.edit_picture_failed
import campusmews.app.shared.generated.resources.edit_save
import campusmews.app.shared.generated.resources.edit_title
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.name_count
import campusmews.app.shared.generated.resources.name_invalid
import campusmews.app.shared.generated.resources.name_label
import campusmews.app.shared.generated.resources.name_rule
import campusmews.app.shared.generated.resources.name_taken
import campusmews.app.shared.generated.resources.name_too_short
import campusmews.app.shared.generated.resources.try_again
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.InkTextField
import com.staryo.campusmews.common.ui.component.TickBox
import com.staryo.campusmews.common.ui.component.Toast
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.ProfileUiState
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val NAME_MAX = 20
private val NoteShape = RoundedCornerShape(12.dp)
private val ProviderNames = mapOf("google" to "Google", "github" to "GitHub")

// the logins by name; null when there's nothing a player would recognise (mock sign-in)
private fun loginsOf(providers: List<String>): String? =
    providers.mapNotNull { ProviderNames[it] }.takeIf { it.isNotEmpty() }?.joinToString(" + ")

@Composable
fun AccountSheet(
    visible: Boolean,
    state: ProfileUiState,
    onSignOut: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val name = state.player?.username.orEmpty()
    val logins = loginsOf(state.providers)

    CampusSheet(visible, onDismiss, stringResource(Res.string.account), modifier = modifier) {
        Text(
            if (logins ==
                null
            ) {
                stringResource(Res.string.account_signed_in_as, name)
            } else {
                stringResource(Res.string.account_signed_in_with, logins, name)
            },
            style = CampusTheme.type.bodySmall.copy(fontSize = 13.sp),
            color = colors.soft,
        )
        CampusButton(
            stringResource(Res.string.account_sign_out),
            onSignOut,
            Modifier.fillMaxWidth().padding(top = 14.dp),
            style = ButtonStyle.Secondary,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(Res.string.account_delete), style = CampusTheme.type.bodyStrong, color = colors.terraDeep)
        }
        Text(
            stringResource(Res.string.account_delete_line),
            style = CampusTheme.type.bodySmall.copy(fontSize = 12.sp),
            color = colors.soft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// the picture changes at once, the name on Save
@Composable
fun EditSheet(
    visible: Boolean,
    state: ProfileUiState,
    onPickPicture: () -> Unit,
    onUseGeneratedPicture: () -> Unit,
    onNameChange: () -> Unit,
    onSave: (String) -> Unit,
    onDismissNotice: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val player = state.player ?: return
    val colors = CampusTheme.colors
    var name by remember(visible) { mutableStateOf(player.username) }
    val error =
        when {
            state.nameTaken != null -> stringResource(Res.string.name_taken, state.nameTaken)
            state.problem == UsernameFormatProblem.TOO_SHORT -> stringResource(Res.string.name_too_short)
            state.problem != null -> stringResource(Res.string.name_invalid)
            else -> null
        }

    CampusSheet(visible, onDismiss, stringResource(Res.string.edit_title), modifier = modifier) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            when {
                state.notSaved -> {
                    Toast(stringResource(Res.string.edit_not_saved), stringResource(Res.string.try_again), {
                        onSave(name)
                    }, Modifier.padding(top = 8.dp))
                }

                state.pictureFailed -> {
                    Toast(
                        stringResource(Res.string.edit_picture_failed),
                        null,
                        onDismissNotice,
                        Modifier.padding(top = 8.dp),
                    )
                }
            }
            Row(
                Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(player.avatarUrl?.let { rememberAsyncImagePainter(it) }, player.id, size = 84.dp)
                Column {
                    InkControl(
                        onPickPicture,
                        text = stringResource(Res.string.edit_picture),
                        icon = painterResource(Res.drawable.ic_camera),
                        busy = state.savingPicture,
                    )
                    if (player.avatarUrl != null) {
                        Box(
                            Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onUseGeneratedPicture),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                stringResource(Res.string.edit_generated),
                                style = CampusTheme.type.bodySmall.copy(fontSize = 13.sp),
                                color = colors.soft,
                                textDecoration = TextDecoration.Underline,
                            )
                        }
                    }
                }
            }
            Text(
                stringResource(Res.string.name_label),
                style = CampusTheme.type.hand,
                color = colors.soft,
                modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
            )
            InkTextField(
                name,
                {
                    name = it.take(NAME_MAX)
                    onNameChange()
                },
                trailing = stringResource(Res.string.name_count, name.length, NAME_MAX),
                wrong = error != null,
                enabled = !state.saving,
            )
            error?.let {
                Text(
                    it,
                    style = CampusTheme.type.bodyStrong.copy(fontSize = 12.5.sp),
                    color = colors.terraDeep,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Text(
                stringResource(Res.string.name_rule),
                style = CampusTheme.type.bodySmall.copy(fontSize = 12.5.sp),
                color = colors.soft,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusButton(stringResource(Res.string.cancel), onDismiss, Modifier.weight(1f), style = ButtonStyle.Secondary)
            CampusButton(stringResource(Res.string.edit_save), { onSave(name) }, Modifier.weight(1f), busy = state.saving)
        }
    }
}

// nothing goes until the name is typed exactly
@Composable
fun DeleteAccountSheet(
    visible: Boolean,
    state: ProfileUiState,
    onDelete: (withPhotos: Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val player = state.player ?: return
    val colors = CampusTheme.colors
    val photos = state.history.orEmpty().size
    val logins = loginsOf(state.providers)
    var typed by remember(visible) { mutableStateOf("") }
    var withPhotos by remember(visible) { mutableStateOf(false) }
    val dismiss = { if (!state.deleting) onDismiss() }

    CampusSheet(visible, dismiss, stringResource(Res.string.delete_title), modifier = modifier) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            if (state.deleteFailed) {
                Toast(stringResource(Res.string.delete_failed), stringResource(Res.string.try_again), {
                    onDelete(withPhotos)
                }, Modifier.padding(top = 8.dp))
            }
            Column(
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .background(colors.card, NoteShape)
                    .padding(horizontal = 14.dp),
            ) {
                val goes =
                    if (logins ==
                        null
                    ) {
                        stringResource(Res.string.delete_goes_what)
                    } else {
                        stringResource(Res.string.delete_goes_login, logins)
                    }
                ConsequenceRow(stringResource(Res.string.delete_goes), goes, colors.deleteRed)
                if (!withPhotos) {
                    HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                    ConsequenceRow(
                        stringResource(Res.string.delete_stays),
                        stringResource(Res.string.delete_stays_what),
                        colors.zoneInks.first(),
                    )
                }
            }
            if (photos > 0) {
                Row(
                    Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .toggleable(withPhotos, enabled = !state.deleting, role = Role.Checkbox, onValueChange = { withPhotos = it })
                        .heightIn(min = 48.dp)
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TickBox(withPhotos)
                    Column {
                        Text(stringResource(Res.string.delete_photos), style = CampusTheme.type.bodyStrong, color = colors.ink)
                        Text(
                            pluralStringResource(Res.plurals.delete_photos_line, photos, photos),
                            style = CampusTheme.type.bodySmall.copy(fontSize = 13.sp),
                            color = colors.soft,
                        )
                    }
                }
            }
            TypeLine(player.username, Modifier.padding(top = 12.dp, bottom = 4.dp))
            InkTextField(typed, { typed = it }, placeholder = player.username, enabled = !state.deleting)
        }
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusButton(stringResource(Res.string.cancel), dismiss, Modifier.weight(1f), style = ButtonStyle.Secondary)
            CampusButton(
                stringResource(Res.string.account_delete),
                { onDelete(withPhotos) },
                Modifier.weight(1f),
                style = ButtonStyle.Delete,
                enabled = typed == player.username,
                busy = state.deleting,
            )
        }
    }
}

@Composable
private fun ConsequenceRow(
    label: String,
    what: String,
    color: Color,
) {
    Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = CampusTheme.type.hand, color = CampusTheme.colors.soft, modifier = Modifier.width(54.dp))
        Text(what, style = CampusTheme.type.bodyStrong.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold), color = color)
    }
}

// "type Raden Wijaya to confirm", the name in print
@Composable
private fun TypeLine(
    name: String,
    modifier: Modifier = Modifier,
) {
    val line = stringResource(Res.string.delete_type, name)
    val strong = CampusTheme.type.bodyStrong
    val at = line.indexOf(name)

    Text(
        buildAnnotatedString {
            if (at < 0) {
                append(line)
            } else {
                append(line.substring(0, at))
                withStyle(
                    SpanStyle(
                        fontFamily = strong.fontFamily,
                        fontWeight = strong.fontWeight,
                        fontSize = 14.sp,
                        color = CampusTheme.colors.ink,
                    ),
                ) {
                    append(name)
                }
                append(line.substring(at + name.length))
            }
        },
        style = CampusTheme.type.hand,
        color = CampusTheme.colors.soft,
        modifier = modifier,
    )
}
