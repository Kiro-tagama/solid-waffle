package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.solidwaffleapp.ui.components.WaffleCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.solidwaffleapp.ui.components.WaffleTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.ui.components.WaffleButton
import com.example.solidwaffleapp.ui.components.WaffleOutlinedButton
import com.example.solidwaffleapp.ui.components.WaffleTextButton
import com.example.solidwaffleapp.ui.viewmodels.AuthViewModel
import com.example.solidwaffleapp.ui.viewmodels.ProjectsViewModel

@Composable
fun ProfileScreen(viewModel: AuthViewModel, projectsViewModel: ProjectsViewModel, onLogout: () -> Unit) {
    val profile by viewModel.profile.collectAsState()
    val loading by viewModel.profileLoading.collectAsState()
    val error by viewModel.profileError.collectAsState()
    val saving by viewModel.profileSaving.collectAsState()
    val saveComplete by viewModel.profileSaveComplete.collectAsState()
    val projectsState by projectsViewModel.state.collectAsState()
    var editing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshProfile()
        projectsViewModel.loadProjects()
    }
    LaunchedEffect(saveComplete) {
        if (saveComplete) {
            editing = false
            viewModel.clearProfileSaveState()
        }
    }

    ProfileScreenContent(
        profile = profile,
        loading = loading,
        error = error,
        editing = editing,
        saving = saving,
        projectCount = projectsState.projects.size,
        projectsLoading = projectsState.loading,
        onRefresh = viewModel::refreshProfile,
        onLogout = onLogout,
        onEdit = { editing = true },
        onCancelEdit = { editing = false; viewModel.clearProfileSaveState() },
        onSave = viewModel::updateProfile
    )
}

@Composable
private fun ProfileScreenContent(
    profile: Profile?,
    loading: Boolean,
    error: String?,
    editing: Boolean,
    saving: Boolean,
    projectCount: Int,
    projectsLoading: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: (String, String) -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Meu perfil", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(24.dp))
            when {
                loading && profile == null -> CircularProgressIndicator()
                profile != null && editing -> ProfileEditForm(profile, saving, error, onSave, onCancelEdit)
                profile != null -> ProfileDetails(profile, projectCount, projectsLoading, onEdit)
                else -> Text(error ?: "Não foi possível carregar o perfil.", color = MaterialTheme.colorScheme.error)
            }
            error?.takeIf { profile != null && !editing }?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
            }
            Spacer(Modifier.height(24.dp))
            WaffleOutlinedButton(onClick = onRefresh, enabled = !loading && !saving, modifier = Modifier.fillMaxWidth()) {
                Text("Atualizar perfil")
            }
            Spacer(Modifier.height(12.dp))
            WaffleButton(onClick = onLogout, enabled = !saving, modifier = Modifier.fillMaxWidth()) { Text("Sair") }
        }
    }
}

@Composable
private fun ProfileDetails(profile: Profile, projectCount: Int, projectsLoading: Boolean, onEdit: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        WaffleCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dados pessoais", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                ProfileField("Nome", profile.name)
                ProfileField("Email", profile.email)
            }
        }
        WaffleCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Projetos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    if (projectsLoading && projectCount == 0) "Carregando projetos…"
                    else "$projectCount ${if (projectCount == 1) "projeto" else "projetos"}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        WaffleCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Acesso", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                ProfileField(
                    "Tipo de conta",
                    if (profile.provider.equals("google", ignoreCase = true)) "Google" else "Email e senha"
                )
            }
        }
        WaffleOutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Editar informações") }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ProfileEditForm(
    profile: Profile,
    saving: Boolean,
    error: String?,
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var email by remember(profile.id) { mutableStateOf(profile.email) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Editar informações", style = MaterialTheme.typography.titleMedium)
        WaffleTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth())
        WaffleTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        WaffleButton(onClick = { onSave(name, email) }, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
            if (saving) CircularProgressIndicator() else Text("Salvar alterações")
        }
        WaffleTextButton(onClick = onCancel, enabled = !saving, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

@Preview(showBackground = true, name = "Perfil")
@Composable
private fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreenContent(
            profile = Profile("1", "Rodrigo Silva", "rodrigo@example.com", "local"),
            loading = false, error = null, editing = false, saving = false, projectCount = 4, projectsLoading = false,
            onRefresh = {}, onLogout = {}, onEdit = {}, onCancelEdit = {}, onSave = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Editar perfil")
@Composable
private fun ProfileEditPreview() {
    MaterialTheme {
        ProfileScreenContent(
            profile = Profile("1", "Rodrigo Silva", "rodrigo@example.com", "local"),
            loading = false, error = null, editing = true, saving = false, projectCount = 4, projectsLoading = false,
            onRefresh = {}, onLogout = {}, onEdit = {}, onCancelEdit = {}, onSave = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Perfil carregando")
@Composable
private fun ProfileLoadingPreview() {
    MaterialTheme {
        ProfileScreenContent(null, true, null, false, false, 0, true, {}, {}, {}, {}, { _, _ -> })
    }
}

@Preview(showBackground = true, name = "Perfil com erro")
@Composable
private fun ProfileErrorPreview() {
    MaterialTheme {
        ProfileScreenContent(null, false, "Não foi possível carregar o perfil.", false, false, 0, false, {}, {}, {}, {}, { _, _ -> })
    }
}
