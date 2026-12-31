package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyDark
import com.example.util.ImageBase64Helper

@Composable
fun AcademyLogo(
    logoBase64: String,
    logoZoom: Long,
    logoFit: String,
    size: Dp,
    cornerRadius: Dp = 12.dp,
    borderColor: Color = ElectricCyan.copy(alpha = 0.45f),
    borderWidth: Dp = 1.dp,
    modifier: Modifier = Modifier,
) {
    val customBitmap = remember(logoBase64) {
        ImageBase64Helper.decodeBase64ToImageBitmap(logoBase64)
    }
    val scale = (logoZoom.coerceIn(100L, 200L) / 100f)
    val contentScale = if (logoFit == "contain") ContentScale.Fit else ContentScale.Crop
    val shape = RoundedCornerShape(cornerRadius)
    val contentDescription = stringResource(R.string.cd_ccs_logo)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ccs_logo_1798650810115)
    } else {
        null
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(NavyDark)
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
        } else {
            AsyncImage(
                model = R.drawable.img_ccs_logo_1798650810115,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
}
