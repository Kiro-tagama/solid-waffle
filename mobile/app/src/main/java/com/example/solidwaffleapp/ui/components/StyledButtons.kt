package com.example.solidwaffleapp.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

private val ActionShape = RoundedCornerShape(12.dp)
private val ActionContentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

/** Shared app button rules: 48 dp minimum height, 12 dp corners, and consistent horizontal padding. */
@Composable
fun WaffleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = ActionShape,
        contentPadding = ActionContentPadding,
        content = content
    )
}

@Composable
fun WaffleOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = ActionShape,
        contentPadding = ActionContentPadding,
        content = content
    )
}

@Composable
fun WaffleTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        enabled = enabled,
        shape = ActionShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        content = content
    )
}

@Preview(showBackground = true, name = "Estilos de botão")
@Composable
private fun StyledButtonsPreview() {
    MaterialTheme {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WaffleButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Ação principal") }
            WaffleOutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Ação secundária") }
            WaffleTextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Ação simples") }
        }
    }
}
