package com.luis.rola

import android.app.Application
import androidx.glance.appwidget.updateAll
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.luis.rola.feature.library.SongCoverFetcher
import com.luis.rola.feature.widget.RolaWidget
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class RolaApp : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // El widget se redibuja al cambiar la canción, el estado o el tema, nunca por reloj (FR-030).
        container.scope.launch {
            combine(container.nowPlaying, container.preferences.theme, ::Pair).distinctUntilChanged().collectLatest { RolaWidget().updateAll(this@RolaApp) }
        }
    }

    override fun newImageLoader(context: PlatformContext) = ImageLoader.Builder(context)
        .components {
            add(SongCoverFetcher.Factory())
            add(SongCoverFetcher.Key)
        }
        .build()
}
