package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MessageType
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPickerModalSheet(
    onDismiss: () -> Unit,
    onSelectOption: (MessageType, String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KdfSurfaceDark,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("media_picker_sheet")
        ) {
            Text(
                text = "Compartir Multimedia KDF LuX",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = KdfGoldPrimary
            )
            Text(
                text = "Transmisión protegida por túnel RCS cifrado",
                fontSize = 12.sp,
                color = KdfSilverText,
                modifier = Modifier.padding(bottom = 18.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MediaActionItem(
                    icon = Icons.Outlined.PhotoLibrary,
                    title = "Galería",
                    color = Color(0xFF2F80ED),
                    testTag = "media_item_gallery"
                ) {
                    onSelectOption(MessageType.IMAGE, "Foto de alta resolución enviada")
                }

                MediaActionItem(
                    icon = Icons.Outlined.PhotoCamera,
                    title = "Cámara",
                    color = Color(0xFFEB5757),
                    testTag = "media_item_camera"
                ) {
                    onSelectOption(MessageType.IMAGE, "Captura en tiempo real KDF")
                }

                MediaActionItem(
                    icon = Icons.Outlined.Contacts,
                    title = "Contactos",
                    color = Color(0xFF27AE60),
                    testTag = "media_item_contacts"
                ) {
                    onSelectOption(MessageType.CONTACT, "Contacto seguro KDF: Ing. Marco Díaz (+52 55 1290 3344)")
                }

                MediaActionItem(
                    icon = Icons.Outlined.LocationOn,
                    title = "Ubicación",
                    color = Color(0xFFF2994A),
                    testTag = "media_item_location"
                ) {
                    onSelectOption(MessageType.LOCATION, "Coordenadas GPS fijadas: 19.4326° N, 99.1332° W (Cifrado militar)")
                }

                MediaActionItem(
                    icon = Icons.Outlined.FolderZip,
                    title = "Archivos",
                    color = Color(0xFF9B51E0),
                    testTag = "media_item_files"
                ) {
                    onSelectOption(MessageType.FILE, "Documento: Especificacion_KDF_LuX.pdf (1.2 MB)")
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun MediaActionItem(
    icon: ImageVector,
    title: String,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(6.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f))
                .border(1.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = KdfPlatinumText
        )
    }
}
