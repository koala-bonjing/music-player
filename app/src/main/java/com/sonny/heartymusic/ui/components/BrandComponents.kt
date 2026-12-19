package com.sonny.heartymusic.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonny.heartymusic.R
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyFontFamily
import com.sonny.heartymusic.ui.theme.HeartyOnPrimary
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartyPrimary
import com.sonny.heartymusic.ui.theme.HeartyText

@Composable
fun UserAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Image(
        painter = painterResource(id = R.drawable.img_user_avatar),
        contentDescription = stringResource(R.string.cd_account_profile),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), CircleShape)
    )
}

@Composable
fun SpotibaiBrandHeaderTitle(
    modifier: Modifier = Modifier
) {
    val isCompactWidth = LocalConfiguration.current.screenWidthDp < 360
    val badgeShape = RoundedCornerShape(10.dp)
    val wordmarkSize = if (isCompactWidth) 22.sp else 26.sp

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(badgeShape)
                .background(Brush.linearGradient(listOf(HeartyPrimary, HeartyAccent)))
                .border(0.5.dp, HeartyOnPrimary.copy(alpha = 0.18f), badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_stat_spotibai),
                contentDescription = null,
                tint = HeartyOnPrimary,
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = HeartyText)) {
                    append("Spoti")
                }
                withStyle(
                    SpanStyle(
                        brush = Brush.linearGradient(listOf(HeartyAccent, HeartyPrimary)),
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                ) {
                    append("bai")
                }
                withStyle(SpanStyle(color = HeartyAccent, fontWeight = FontWeight.Bold)) {
                    append(".")
                }
            },
            style = TextStyle(
                fontFamily = HeartyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = wordmarkSize,
                lineHeight = wordmarkSize * 1.15f,
                letterSpacing = (-0.8).sp
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
