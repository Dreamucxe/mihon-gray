package eu.kanade.presentation.more.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import eu.kanade.presentation.more.settings.screen.SettingsDataScreen
import eu.kanade.tachiyomi.util.system.StorageAccess
import eu.kanade.tachiyomi.util.system.launchOrToast
import kotlinx.coroutines.flow.collectLatest
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Button
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

internal class StorageStep : OnboardingStep {

    private var _isComplete by mutableStateOf(false)

    override val isComplete: Boolean
        get() = _isComplete

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val handler = LocalUriHandler.current
        val lifecycleOwner = LocalLifecycleOwner.current

        val storagePref = remember { context.appGraph.storagePreferences.baseStorageDirectory }
        val pickStorageLocation = SettingsDataScreen.storageLocationPicker(storagePref)
        var hasAllFilesAccess by remember { mutableStateOf(StorageAccess.hasAllFilesAccess(context)) }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) {
            hasAllFilesAccess = StorageAccess.hasAllFilesAccess(context)
        }

        DisposableEffect(lifecycleOwner.lifecycle) {
            val observer = object : DefaultLifecycleObserver {
                override fun onResume(owner: LifecycleOwner) {
                    hasAllFilesAccess = StorageAccess.hasAllFilesAccess(context)
                    _isComplete = storagePref.isSet()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        // With storage access the Download folder works without a SAF picker, so select it automatically.
        LaunchedEffect(hasAllFilesAccess) {
            if (hasAllFilesAccess && !storagePref.isSet()) {
                storagePref.set(storagePref.defaultValue())
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
        ) {
            Text(
                stringResource(
                    MR.strings.onboarding_storage_info,
                    stringResource(MR.strings.app_name),
                    SettingsDataScreen.storageLocationText(storagePref),
                ),
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { pickStorageLocation.launchOrToast(context, null) },
            ) {
                Text(stringResource(MR.strings.onboarding_storage_action_select))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Text(
                stringResource(
                    MR.strings.onboarding_storage_all_files_info,
                    stringResource(MR.strings.app_name),
                ),
            )
            Text(
                stringResource(
                    if (hasAllFilesAccess) {
                        MR.strings.onboarding_storage_all_files_granted
                    } else {
                        MR.strings.onboarding_storage_all_files_not_granted
                    },
                ),
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        StorageAccess.openAllFilesAccessSettings(context)
                    } else {
                        permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                },
            ) {
                Text(stringResource(MR.strings.onboarding_storage_all_files_action_grant))
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = hasAllFilesAccess,
                onClick = {
                    storagePref.set(storagePref.defaultValue())
                },
            ) {
                Text(stringResource(MR.strings.onboarding_storage_all_files_action_use_download))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Text(stringResource(MR.strings.onboarding_storage_help_info, stringResource(MR.strings.app_name)))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { handler.openUri(SettingsDataScreen.HELP_URL) },
            ) {
                Text(stringResource(MR.strings.onboarding_storage_help_action))
            }
        }

        LaunchedEffect(Unit) {
            storagePref.changes()
                .collectLatest { _isComplete = storagePref.isSet() }
        }
    }
}
