package com.gitpush.app

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import okhttp3.OkHttpClient

/** Pemuat gambar untuk README/release: PNG, JPG, GIF & WebP animasi, SVG (badge). Token hanya dikirim ke raw.githubusercontent.com (repo privat). */
object Img {
    @Volatile private var inst: ImageLoader? = null

    fun loader(ctx: Context): ImageLoader = inst ?: synchronized(this) {
        inst ?: ImageLoader.Builder(ctx.applicationContext)
            .okHttpClient {
                OkHttpClient.Builder().addInterceptor { ch ->
                    val r = ch.request()
                    if (r.url.host == "raw.githubusercontent.com" && Api.token.isNotEmpty())
                        ch.proceed(r.newBuilder().header("Authorization", "Bearer ${Api.token}").build())
                    else ch.proceed(r)
                }.build()
            }
            .components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory())
                add(SvgDecoder.Factory())
            }
            .crossfade(true)
            .build().also { inst = it }
    }

    fun isBadge(u: String): Boolean {
        val l = u.lowercase()
        return "shields.io" in l || "badgen.net" in l || "badge" in l || "forthebadge" in l
    }
}

/** Gambar dari URL. Gambar kecil tidak dibesarkan; gambar lebar disusutkan sesuai lebar layar. */
@Composable
fun NetImage(url: String, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Inside, align: Alignment = Alignment.CenterStart) {
    val ctx = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(ctx).data(url).crossfade(true).build(),
        contentDescription = null, imageLoader = Img.loader(ctx),
        modifier = modifier, contentScale = scale, alignment = align
    )
}

fun badgeH(): Dp = 22.dp
fun blockMod(): Modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
fun rowImgMod(h: Dp): Modifier = Modifier.height(h)
