package com.yoesuv.infinitescroll.feature.paginglist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yoesuv.infinitescroll.core.models.PostModel

@Composable
fun ItemPost(
    post: PostModel?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = post?.title ?: "",
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
        )
        Text(
            text = post?.body ?: "",
            style =
                MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8F),
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ItemPostPreview() {
    ItemPost(
        post =
            PostModel(
                userId = 1,
                id = 1,
                title = "title",
                body = "lorem ipsum dolor sit amet",
            ),
    )
}
