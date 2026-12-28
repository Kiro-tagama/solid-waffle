package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.ui.viewmodels.AuthViewModel

@Composable
fun ProfileScreen(viewModel: AuthViewModel, onLogout: () -> Unit) {
    val profile by viewModel.profile.collectAsState()
    val loading by viewModel.profileLoading.collectAsState()
    val error by viewModel.profileError.collectAsState()
    LaunchedEffect(Unit) { viewModel.refreshProfile() }

    ProfileScreenContent(
        profile = profile,
        loading = loading,
        error = error,
        onRefresh = viewModel::refreshProfile,
        onLogout = onLogout
    )
}

@Composable
private fun ProfileScreenContent(
    profile: Profile?,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Meu perfil", style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(24.dp))

            when {
                loading && profile == null -> CircularProgressIndicator()
                profile != null -> ProfileDetails(profile)
                else -> Text(error ?: "Não foi possível carregar o perfil.", color = MaterialTheme.colorScheme.error)
            }
            error?.takeIf { profile != null }?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(onClick = onRefresh, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                Text("Atualizar perfil")
            }
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Sair") }
        }
    }
}

@Composable
private fun ProfileDetails(profile: Profile) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Nome", style = MaterialTheme.typography.labelLarge)
        Text(profile.name, style = MaterialTheme.typography.bodyLarge)
        Text("Email", style = MaterialTheme.typography.labelLarge)
        Text(profile.email, style = MaterialTheme.typography.bodyLarge)
        Text("Conta", style = MaterialTheme.typography.labelLarge)
        Text(profile.provider, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true, name = "Perfil")
@Composable
private fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreenContent(
            profile = Profile(id = "1", name = "Rodrigo Silva", email = "rodrigo@example.com", provider = "local"),
            loading = false,
            error = null,
            onRefresh = {},
            onLogout = {}
        )
    }
}
