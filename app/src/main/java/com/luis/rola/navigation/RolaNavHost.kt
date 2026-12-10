package com.luis.rola.navigation

import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.AnimatedContentTransitionScope
import com.luis.rola.feature.lyrics.ChangeLyricsSheet
import com.luis.rola.feature.lyrics.ChangeUi
import com.luis.rola.feature.lyrics.LyricsScreen
import com.luis.rola.feature.settings.SavedLyricsScreen
import com.luis.rola.feature.settings.kb
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.flow.first
import com.luis.rola.feature.lyrics.LyricsEvent
import com.luis.rola.feature.lyrics.LyricsOptionsSheet
import com.luis.rola.feature.lyrics.LyricsUiState
import com.luis.rola.feature.lyrics.rememberLyricsFolderPicker
import com.luis.rola.feature.lyrics.LyricsViewModel
import androidx.activity.compose.BackHandler
import android.app.Activity
import android.net.Uri
import com.luis.rola.feature.library.AlbumScreen
import com.luis.rola.feature.library.ArtistScreen
import android.content.ContentUris
import android.provider.MediaStore
import android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
import android.provider.MediaStore.Audio.Media._ID
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.luis.rola.core.data.FAVORITAS_ID
import com.luis.rola.feature.library.SongAction
import com.luis.rola.feature.playlists.AddSongsSheet
import com.luis.rola.feature.playlists.ChoosePlaylistSheet
import com.luis.rola.feature.playlists.CreatePlaylistDialog
import com.luis.rola.feature.playlists.DeletePlaylistDialog
import com.luis.rola.feature.playlists.PlaylistAction
import com.luis.rola.feature.playlists.PlaylistScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalResources
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.LocalPlaying
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.media.PlayerConnection
import com.luis.rola.core.media.PlayerState
import com.luis.rola.core.media.QueueState
import com.luis.rola.feature.player.MiniCardContent
import com.luis.rola.feature.player.NowPlayingScreen
import com.luis.rola.feature.player.PlayerSheet
import com.luis.rola.feature.player.PlayerSheetState
import com.luis.rola.feature.player.QueueScreen
import com.luis.rola.feature.player.SleepTimerSheet
import com.luis.rola.feature.player.cerrarDeslizando
import com.luis.rola.feature.player.rememberCoverColors
import com.luis.rola.feature.player.rememberPlayerSheetState
import com.luis.rola.feature.player.rememberPosition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import com.luis.rola.core.designsystem.enHorizontal
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.luis.rola.AppContainer
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaMotion
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.feature.home.HomeScreen
import com.luis.rola.feature.home.HomeViewModel
import com.luis.rola.feature.library.LibraryScreen
import com.luis.rola.feature.library.LibraryViewModel
import com.luis.rola.feature.player.MiniPlayer
import com.luis.rola.feature.search.SearchScreen
import com.luis.rola.feature.search.SearchViewModel
import com.luis.rola.feature.settings.LegalDoc
import com.luis.rola.feature.settings.LegalScreen
import com.luis.rola.feature.settings.SettingsScreen
import com.luis.rola.feature.settings.AddWidgetAction
import com.luis.rola.feature.settings.WidgetStepsSheet
import com.luis.rola.feature.settings.addWidgetAction
import com.luis.rola.feature.settings.canPinWidget
import com.luis.rola.feature.settings.hasRolaWidget
import com.luis.rola.feature.settings.requestRolaWidget
import com.luis.rola.feature.player.timerMessage

/** Pestañas (DEC-03) con la mini tarjeta y la píldora abajo. Sin deslizar; fundido corto entre pestañas (DEC-28). */
@Composable
fun RolaNavHost(container: AppContainer) {
    val nav = rememberNavController()
    val player = container.player
    val playerState by player.state.collectAsStateWithLifecycle()
    // Antes del primer destino la ruta es null: se asume el de arranque para no animar al abrir.
    val rutaReal = nav.currentBackStackEntryAsState().value?.destination?.route
    val ruta = rutaReal ?: Destino.Inicio.ruta
    val enBiblioteca = ruta == Destino.Biblioteca.ruta
    // Pestaña dueña de la pila: las listas, álbumes y artistas son hijos de la pestaña desde la que se abrieron (DEC-03).
    // Sin ruta todavía (al recrear tras girar) manda la guardada: si no, Inicio la pisaba (DEC-38).
    val enRaiz = rutaReal != null && Destino.entries.any { it.ruta == ruta }
    var ultima by rememberSaveable { mutableStateOf(ruta) }
    val pestana = if (enRaiz) ruta else ultima
    SideEffect { ultima = pestana }
    fun irA(d: Destino) {
        ultima = d.ruta // al volver puede restaurarse una hija suya, sin pasar por su raíz
        nav.navigate(d.ruta) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val queue by player.queue.collectAsStateWithLifecycle()
    val sheet = rememberPlayerSheetState()
    val reduceMotion = LocalReduceMotion.current
    // Sin canción no hay Reproduciendo: se cierra sin animar (p. ej. la canción dejó de existir).
    LaunchedEffect(playerState.current == null) {
        if (playerState.current == null) {
            sheet.expansion.snapTo(0f)
            sheet.queueOpen = false
            sheet.lyricsOpen = false
        }
    }

    // «Buscar en internet» con LRCLIB apagado (FR-047, FR-048): se va a Ajustes y, si vuelve con el interruptor
    // encendido y la misma canción, Letras se reabre y busca una sola vez. La marca se borra siempre al volver.
    var pendienteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var llegoAAjustes by rememberSaveable { mutableStateOf(false) }
    val enAjustes = ruta.startsWith(RUTA_AJUSTES)
    val letras: LyricsViewModel = viewModel(factory = LyricsViewModel.factory(container.lyrics, container.preferences))
    LaunchedEffect(enAjustes) {
        val id = pendienteId ?: return@LaunchedEffect
        if (enAjustes) {
            llegoAAjustes = true
        } else if (llegoAAjustes) {
            pendienteId = null
            llegoAAjustes = false
            val cancion = player.state.value.current
            if (cancion != null && cancion.id == id && container.preferences.lrclibEnabled.first()) {
                sheet.lyricsOpen = true
                sheet.requestOpen()
                letras.searchOnline(cancion)
            }
        }
    }
    val snackbar = remember { SnackbarHostState() }
    // Los avisos viven aquí y no en la capa: cerrar Reproduciendo no debe llevarse el «Deshacer».
    val avisos = rememberCoroutineScope()
    val errorTexto = stringResource(R.string.error_reproducir)
    LaunchedEffect(Unit) { player.errors.collect { snackbar.showSnackbar(errorTexto) } }

    var abajoPx by remember { mutableIntStateOf(0) }
    val abajo = with(LocalDensity.current) { abajoPx.toDp() }
    val fondo = MaterialTheme.colorScheme.background
    val res = LocalResources.current
    val resolver = LocalContext.current.contentResolver

    val vm: LibraryViewModel = viewModel(factory = LibraryViewModel.factory(container.songs, container.library, container.preferences))
    val songs by vm.songs.collectAsStateWithLifecycle()
    val ordenadas by vm.sortedSongs.collectAsStateWithLifecycle()
    val orden by vm.sort.collectAsStateWithLifecycle()
    val albumes by vm.albums.collectAsStateWithLifecycle()
    val artistas by vm.artists.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val favoritas by vm.favorites.collectAsStateWithLifecycle()
    val listas by vm.playlists.collectAsStateWithLifecycle()

    fun avisar(texto: String, accion: String? = null, alAccion: suspend () -> Unit = {}) {
        avisos.launch {
            snackbar.currentSnackbarData?.dismiss() // el aviso nuevo reemplaza al anterior
            if (snackbar.showSnackbar(texto, accion, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) alAccion()
        }
    }

    val escaneando by container.scanner.scanning.collectAsStateWithLifecycle()

    /** Inicio (SCR-12) y Ajustes escanean igual; el aviso sale aquí para que llegue aunque se cambie de pantalla. */
    fun escanear() {
        avisos.launch {
            val n = container.scanner.scan() ?: return@launch // ya había uno en curso
            avisar(if (n > 0) res.getQuantityString(R.plurals.encontramos_n, n, n) else res.getString(R.string.escaneo_sin_musica))
        }
    }

    // Menú de opciones (DEC-07): elegir lista, crear lista y borrar del dispositivo.
    var eligiendo by rememberSaveable(stateSaver = ParaLista.Saver) { mutableStateOf<ParaLista?>(null) }
    var creando by rememberSaveable { mutableStateOf(false) }
    var paraAgregar by rememberSaveable(stateSaver = ParaLista.Saver) { mutableStateOf<ParaLista?>(null) }
    var borrandoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var borrandoTitulo by rememberSaveable { mutableStateOf("") }
    // ⋮ de una lista (FR-038): la que se renombra o se va a borrar (id y nombre).
    var renombrando by rememberSaveable { mutableStateOf<Pair<Long, String>?>(null) }
    var borrandoLista by rememberSaveable { mutableStateOf<Pair<Long, String>?>(null) }
    // DEC-08/INV-02: Android muestra su aviso; aquí solo se mira el resultado y se limpian las referencias.
    val borrar = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { r ->
        val id = borrandoId ?: return@rememberLauncherForActivityResult
        borrandoId = null
        if (r.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val titulo = borrandoTitulo
        avisos.launch {
            val sigue = withContext(Dispatchers.IO) {
                runCatching {
                    resolver.query(ContentUris.withAppendedId(EXTERNAL_CONTENT_URI, id), arrayOf(_ID), null, null, null)?.use { it.count > 0 }
                }.getOrNull() ?: true // si no se puede comprobar, no se limpia nada
            }
            if (sigue) {
                avisar(res.getString(R.string.no_se_pudo_borrar, titulo))
            } else {
                vm.forgetSong(id)
                player.removeSong(id)
                avisar(res.getString(R.string.se_borro, titulo))
            }
        }
    }

    /** Desde Inicio o Buscar: como en Biblioteca · Canciones (FR-004). */
    fun reproducir(song: Song) {
        val lista = ordenadas ?: return
        val i = lista.indexOfFirst { it.id == song.id }
        if (i >= 0) player.play(lista, i)
    }

    fun elegirLista(song: Song) {
        val artista = song.artist ?: res.getString(R.string.artista_desconocido)
        eligiendo = ParaLista(listOf(song.id), res.getString(R.string.cancion_y_artista, song.title, artista))
    }

    suspend fun agregar(p: ParaLista, id: Long, lista: String) {
        val n = vm.addToPlaylist(id, p.ids)
        avisar(
            when {
                p.grupo -> res.getQuantityString(R.plurals.se_agregaron, n, n, lista)
                n > 0 -> res.getString(R.string.anadida_a, lista)
                else -> res.getString(R.string.ya_estaba_en, lista)
            },
        )
    }

    /** ⋮ de un álbum o artista: todas sus canciones (FR-027, FR-028). */
    fun onGroupAction(nombre: String, canciones: List<Song>, action: SongAction) {
        val n = canciones.size
        when (action) {
            SongAction.AddToQueue -> {
                player.addToQueue(canciones)
                avisar(res.getQuantityString(R.plurals.anadidas_a_cola, n, n))
            }
            SongAction.AddToPlaylist -> {
                val detalle = res.getString(R.string.separados, nombre, res.getQuantityString(R.plurals.n_canciones, n, n))
                eligiendo = ParaLista(canciones.map { it.id }, detalle, grupo = true)
            }
            else -> Unit // no están en ese menú
        }
    }

    /** [lista]: id de la lista abierta (o Favoritas) para «Quitar de la lista». */
    fun onSongAction(song: Song, action: SongAction, lista: Long?) {
        when (action) {
            SongAction.AddToQueue -> {
                player.addToQueue(listOf(song))
                avisar(res.getString(R.string.anadida_a_cola))
            }
            SongAction.AddToPlaylist -> elegirLista(song)
            SongAction.ToggleFavorite -> {
                val favorita = song.id !in favoriteIds
                vm.setFavorite(song.id, favorita)
                avisar(res.getString(if (favorita) R.string.anadida_a_favoritas else R.string.quitada_de_favoritas))
            }
            SongAction.Delete -> runCatching { MediaStore.createDeleteRequest(resolver, listOf(song.uri)) }
                .onSuccess {
                    borrandoId = song.id
                    borrandoTitulo = song.title
                    borrar.launch(IntentSenderRequest.Builder(it.intentSender).build())
                }
                .onFailure { avisar(res.getString(R.string.no_se_pudo_borrar, song.title)) }
            SongAction.RemoveFromPlaylist -> lista?.let { id ->
                avisos.launch {
                    val deshacer = vm.remove(id, song.id)
                    avisar(res.getString(R.string.quitaste_de_lista, song.title), res.getString(R.string.deshacer), deshacer)
                }
            }
        }
    }

    fun onPlaylistAction(id: Long, nombre: String, action: PlaylistAction) {
        when (action) {
            PlaylistAction.Rename -> renombrando = id to nombre
            PlaylistAction.Delete -> borrandoLista = id to nombre
        }
    }

    // Las barras «sonando» (DEC-36) leen si suena; nadie más, así que pausar no recompone las pantallas.
    CompositionLocalProvider(LocalPlaying provides playerState.isPlaying) {
    Box(Modifier.fillMaxSize().background(fondo)) {
        // Biblioteca vive fuera del NavHost y no se desmonta al cambiar de pestaña: desmontarla y rearmarla
        // ocupaba el hilo principal a media animación de la píldora (medido en T02d). Oculta sigue medida y
        // colocada con alfa 0, para que volver no rehaga sus capas (T02e); sin semántica y sin toques.
        // Su destino en el NavHost lleva la pila.
        // El mismo fundido que el NavHost da a las demás pestañas.
        val alfa = remember { Animatable(if (enBiblioteca) 1f else 0f) }
        LaunchedEffect(enBiblioteca) {
            if (enBiblioteca) {
                withFrameNanos {} // DEC-28 arranque_en_primer_cuadro: cuenta desde que Biblioteca ya está dibujada
                alfa.animateTo(1f, tween(RolaMotion.MEDIA, easing = RolaMotion.EaseOut))
            } else {
                alfa.animateTo(0f, tween(RolaMotion.RAPIDA))
            }
        }
        Box(
            Modifier
                .graphicsLayer { alpha = alfa.value }
                .then(
                    if (enBiblioteca) {
                        Modifier
                    } else {
                        // Oculta: ni lector de pantalla ni foco de teclado entran a sus filas.
                        Modifier.clearAndSetSemantics {}.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()
                    },
                ),
        ) {
            LibraryScreen(
                songs = ordenadas,
                currentId = playerState.current?.id,
                onSongClick = { i -> ordenadas?.let { player.play(it, i) } },
                onShuffle = { ordenadas?.let { player.shuffle(it) } },
                contentPadding = PaddingValues(bottom = abajo),
                visible = enBiblioteca,
                favoriteIds = favoriteIds,
                favorites = favoritas,
                playlists = listas,
                onCreatePlaylist = { creando = true },
                onOpenPlaylist = { nav.navigate("$RUTA_LISTA/$it") },
                onPlaylistAction = { p, a -> onPlaylistAction(p.id, p.name, a) },
                onSongAction = { s, a -> onSongAction(s, a, null) },
                sort = orden,
                onSortChange = vm::setSort,
                albums = albumes,
                artists = artistas,
                onOpenAlbum = { nav.navigate("$RUTA_ALBUM/$it") },
                onOpenArtist = { nav.navigate(rutaArtista(it)) },
            )
            // Encima de la lista oculta: se lleva los toques para que no lleguen a las filas.
            if (!enBiblioteca) Box(Modifier.matchParentSize().pointerInput(Unit) {})
        }
        // Lista, álbum y artista (DEC-28 `entrar_a_lista`): entran deslizando desde la derecha y al volver salen
        // hacia ella; la pantalla de abajo solo se funde. La raíz de Biblioteca vive fuera y no se mueve.
        val hija = with(LocalDensity.current) { RolaMotion.HIJA_DESPLAZA_DP.dp.roundToPx() }
        val hijaEntra: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = { entradaHija(reduceMotion, hija) }
        val hijaSale: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = { salidaHija(reduceMotion, hija) }
        // Al volver a una hija desde otra (álbum → artista), sin deslizar al revés: el fundido de siempre.
        val hijaVuelve: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
            fadeIn(tween(if (reduceMotion) RolaMotion.REDUCIDA else RolaMotion.MEDIA, easing = RolaMotion.EaseOut))
        }
        NavHost(
            nav,
            startDestination = Destino.Inicio.ruta,
            // Fundido corto entre pestañas hermanas, sin desplazamiento (DEC-28); válido también con reducir movimiento.
            enterTransition = { fadeIn(tween(RolaMotion.MEDIA, easing = RolaMotion.EaseOut)) },
            exitTransition = { fadeOut(tween(RolaMotion.RAPIDA)) },
        ) {
            composable(Destino.Inicio.ruta) {
                val home: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
                val estado by home.state.collectAsStateWithLifecycle()
                HomeScreen(
                    estado,
                    onPlay = ::reproducir,
                    onShuffle = { ordenadas?.let { player.shuffle(it) } },
                    onFavorites = { nav.navigate("$RUTA_LISTA/$FAVORITAS_ID") },
                    onLibrary = { irA(Destino.Biblioteca) },
                    onScan = ::escanear,
                    onSettings = { nav.navigate(RUTA_AJUSTES) },
                    scanning = escaneando,
                    contentPadding = PaddingValues(bottom = abajo),
                )
            }
            composable(Destino.Biblioteca.ruta) {} // se dibuja arriba, fuera del NavHost
            composable(Destino.Buscar.ruta) {
                val buscador: SearchViewModel = viewModel(factory = SearchViewModel.factory(vm, res.getString(R.string.favoritas)))
                val resultados by buscador.results.collectAsStateWithLifecycle()
                var texto by rememberSaveable { mutableStateOf("") }
                LaunchedEffect(texto) { buscador.search(texto) }
                val recientes by container.searchRecents.songs.collectAsStateWithLifecycle(emptyList())
                SearchScreen(
                    texto,
                    resultados,
                    onQuery = { texto = it },
                    onPlay = {
                        avisos.launch { container.searchRecents.record(it.id) } // sube aunque ya estuviera (DEC-33)
                        reproducir(it)
                    },
                    onSongAction = { s, a -> onSongAction(s, a, null) },
                    onOpenAlbum = { nav.navigate("$RUTA_ALBUM/$it") },
                    onOpenArtist = { nav.navigate(rutaArtista(it)) },
                    onOpenPlaylist = { nav.navigate("$RUTA_LISTA/$it") },
                    favoriteIds = favoriteIds,
                    contentPadding = PaddingValues(bottom = abajo),
                    recents = recientes,
                    currentId = playerState.current?.id,
                    onRemoveRecent = { song ->
                        avisos.launch {
                            val deshacer = container.searchRecents.remove(song.id)
                            if (deshacer != null) avisar(res.getString(R.string.quitaste_de_recientes, song.title), res.getString(R.string.deshacer), deshacer)
                            else avisar(res.getString(R.string.recientes_no_borrados))
                        }
                    },
                    onClearRecents = {
                        avisos.launch {
                            val deshacer = container.searchRecents.clear()
                            if (deshacer != null) avisar(res.getString(R.string.recientes_borrados), res.getString(R.string.deshacer), deshacer)
                            else avisar(res.getString(R.string.recientes_no_borrados))
                        }
                    },
                )
            }
            // Favoritas (id -1) y las listas.
            composable(
                "$RUTA_LISTA/{id}?agregar={agregar}",
                listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("agregar") {
                        type = NavType.BoolType
                        defaultValue = false
                    },
                ),
                enterTransition = hijaEntra,
                popEnterTransition = hijaVuelve,
                popExitTransition = hijaSale,
            ) { entrada ->
                val args = requireNotNull(entrada.arguments)
                val id = args.getLong("id")
                val detalle by remember(id) { container.library.playlist(id) }.collectAsStateWithLifecycle(null)
                // Al crear una lista se abre con la hoja encima (DEC-06), una sola vez.
                var hoja by rememberSaveable { mutableStateOf(args.getBoolean("agregar")) }
                val d = detalle ?: return@composable
                val origen = if (id == FAVORITAS_ID) res.getString(R.string.favoritas) else d.name
                PlaylistScreen(
                    d,
                    isFavorites = id == FAVORITAS_ID,
                    currentId = playerState.current?.id,
                    onBack = { nav.popBackStack() },
                    onPlay = { i -> player.play(d.songs, i, origen) },
                    onShuffle = { player.shuffle(d.songs, origen) },
                    onAdd = { hoja = true },
                    onSongAction = { s, a -> onSongAction(s, a, id) },
                    contentPadding = PaddingValues(bottom = abajo),
                    onPlaylistAction = { onPlaylistAction(id, d.name, it) },
                )
                if (hoja) {
                    AddSongsSheet(
                        songs.orEmpty(),
                        d.songs.mapTo(HashSet()) { it.id },
                        onAdd = { ids ->
                            hoja = false
                            avisos.launch {
                                val n = vm.addToPlaylist(id, ids)
                                avisar(res.getQuantityString(R.plurals.se_agregaron, n, n, d.name))
                            }
                        },
                        onDismiss = { hoja = false },
                    )
                }
            }
            // Detalles de álbum y artista (SCR-24, SCR-25), dentro del NavHost (DEC-28).
            composable(
                "$RUTA_ALBUM/{id}",
                listOf(navArgument("id") { type = NavType.LongType }),
                enterTransition = hijaEntra,
                popEnterTransition = hijaVuelve,
                popExitTransition = hijaSale,
            ) { entrada ->
                val id = requireNotNull(entrada.arguments).getLong("id")
                val todos = albumes ?: return@composable
                val album = todos.find { it.id == id }
                if (album == null) {
                    LaunchedEffect(Unit) { nav.popBackStack() } // dejó de existir (borrado o fuera de Rola)
                    return@composable
                }
                val origen = album.name ?: res.getString(R.string.album_desconocido)
                AlbumScreen(
                    album,
                    playerState.current?.id,
                    onBack = { nav.popBackStack() },
                    onPlay = { i -> player.play(album.songs, i, origen) },
                    onShuffle = { player.shuffle(album.songs, origen) },
                    onSongAction = { s, a -> onSongAction(s, a, null) },
                    favoriteIds = favoriteIds,
                    contentPadding = PaddingValues(bottom = abajo),
                    onGroupAction = { onGroupAction(origen, album.songs, it) },
                )
            }
            composable(
                "$RUTA_ARTISTA?nombre={nombre}",
                listOf(
                    navArgument("nombre") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
                enterTransition = hijaEntra,
                popEnterTransition = hijaVuelve,
                popExitTransition = hijaSale,
            ) { entrada ->
                val nombre = entrada.arguments?.getString("nombre")
                val todos = artistas ?: return@composable
                val artista = todos.find { it.name == nombre }
                if (artista == null) {
                    LaunchedEffect(Unit) { nav.popBackStack() }
                    return@composable
                }
                val origen = nombre ?: res.getString(R.string.artista_desconocido)
                ArtistScreen(
                    artista,
                    playerState.current?.id,
                    onBack = { nav.popBackStack() },
                    onOpenAlbum = { nav.navigate("$RUTA_ALBUM/$it") },
                    onPlay = { i -> player.play(artista.songs, i, origen) },
                    onShuffle = { player.shuffle(artista.songs, origen) },
                    onSongAction = { s, a -> onSongAction(s, a, null) },
                    favoriteIds = favoriteIds,
                    contentPadding = PaddingValues(bottom = abajo),
                    onGroupAction = { onGroupAction(origen, artista.songs, it) },
                )
            }
            composable(
                "$RUTA_AJUSTES?resaltar={resaltar}",
                listOf(navArgument("resaltar") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { entrada ->
                val tema by container.preferences.theme.collectAsStateWithLifecycle(null)
                val lrclib by container.preferences.lrclibEnabled.collectAsStateWithLifecycle(false)
                val ultimo by container.preferences.lastScanAt.collectAsStateWithLifecycle(null)
                val carpetaUri by container.preferences.lyricsFolderUri.collectAsStateWithLifecycle(null)
                val carpeta by produceState<String?>(null, carpetaUri) { value = carpetaUri?.let { container.lyrics.folderName(it) } }
                val guardadas by container.lyrics.saved().collectAsStateWithLifecycle(emptyList())
                val elegirCarpeta = rememberLyricsFolderPicker { uri -> avisos.launch { container.preferences.setLyricsFolderUri(uri) } }
                val ctx = LocalContext.current
                // Se agrega o se quita desde el inicio: se revisa al volver (FR-044).
                var conWidget by remember { mutableStateOf(false) }
                LifecycleResumeEffect(Unit) {
                    conWidget = ctx.hasRolaWidget()
                    onPauseOrDispose {}
                }
                var pasosWidget by rememberSaveable { mutableStateOf(false) }
                SettingsScreen(
                    theme = tema,
                    lastScanAt = ultimo,
                    scanning = escaneando,
                    timer = playerState.timer,
                    timerEndsAtMs = playerState.timerEndsAtMs,
                    onBack = { nav.popBackStack() },
                    onTheme = { avisos.launch { container.preferences.setTheme(it) } },
                    onScan = ::escanear,
                    onTimer = { o ->
                        player.setSleepTimer(o)
                        avisar(res.timerMessage(o))
                    },
                    onOpenDoc = { nav.navigate("$RUTA_AJUSTES/${it.name}") },
                    contentPadding = PaddingValues(bottom = abajo),
                    lrclibEnabled = lrclib,
                    onLrclib = { avisos.launch { container.preferences.setLrclibEnabled(it) } },
                    highlightLrclib = entrada.arguments?.getString("resaltar") == "lrclib",
                    lyricsFolder = carpeta,
                    onLyricsFolder = elegirCarpeta,
                    onClearHistory = {
                        avisos.launch {
                            val deshacer = container.history.clear()
                            if (deshacer != null) avisar(res.getString(R.string.historial_borrado), res.getString(R.string.deshacer), deshacer)
                            else avisar(res.getString(R.string.historial_no_borrado))
                        }
                    },
                    savedLyrics = guardadas.size,
                    savedLyricsKb = kb(guardadas.sumOf { it.bytes }),
                    onSavedLyrics = { nav.navigate("$RUTA_AJUSTES/$RUTA_LETRAS") },
                    hasWidget = conWidget,
                    onAddWidget = {
                        when (addWidgetAction(conWidget, ctx.canPinWidget())) {
                            AddWidgetAction.ALREADY -> avisar(res.getString(R.string.widget_ya_esta))
                            AddWidgetAction.STEPS -> pasosWidget = true
                            AddWidgetAction.PIN -> if (ctx.requestRolaWidget()) {
                                avisar(res.getString(R.string.widget_confirma), res.getString(R.string.widget_ver_pasos)) { pasosWidget = true }
                            } else {
                                pasosWidget = true
                            }
                        }
                    },
                )
                if (pasosWidget) WidgetStepsSheet { pasosWidget = false }
            }
            composable("$RUTA_AJUSTES/$RUTA_LETRAS") {
                val guardadas by container.lyrics.saved().collectAsStateWithLifecycle(emptyList())
                SavedLyricsScreen(
                    guardadas,
                    onBack = { nav.popBackStack() },
                    onRemove = { e ->
                        avisos.launch {
                            val deshacer = container.lyrics.remove(e.song.id)
                            letras.reset()
                            snackbar.currentSnackbarData?.dismiss()
                            val r = snackbar.showSnackbar(res.getString(R.string.quitaste_letra, e.song.title), res.getString(R.string.deshacer), duration = SnackbarDuration.Short)
                            if (r == SnackbarResult.ActionPerformed) deshacer()
                        }
                    },
                    onRemoveAll = {
                        val n = guardadas.size
                        avisos.launch { container.lyrics.removeAll() }
                        letras.reset()
                        avisar(res.getQuantityString(R.plurals.borraste_letras, n, n))
                    },
                    contentPadding = PaddingValues(bottom = abajo),
                )
            }
            composable("$RUTA_AJUSTES/{doc}") { entrada ->
                val doc = LegalDoc.valueOf(entrada.arguments?.getString("doc") ?: return@composable)
                LegalScreen(doc, onBack = { nav.popBackStack() }, contentPadding = PaddingValues(bottom = abajo))
            }
        }
        val barra = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { abajoPx = it.height } // con sus márgenes: lo que de verdad tapa
            .background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to fondo.copy(alpha = 0.92f), 1f to fondo))
            .navigationBarsPadding()
            .padding(start = RolaSpacing.md, end = RolaSpacing.md, top = RolaSpacing.xs, bottom = RolaSpacing.sm)
        val mini = @Composable { m: Modifier ->
            MiniPlayer(playerState, player::togglePlayPause, player::next, m, onPrevious = player::previous, sheet = sheet)
        }
        // La pestaña activa vuelve a su raíz.
        val pildora = @Composable { RolaNavBar(pestana, onSelect = { d -> if (d.ruta == pestana) nav.popBackStack(d.ruta, inclusive = false) else irA(d) }) }
        if (enHorizontal()) {
            // Acostado sobra ancho y falta alto: tarjeta y píldora en una fila (DEC-38); sin canción, la píldora queda al centro.
            Row(barra, Arrangement.spacedBy(RolaSpacing.md, Alignment.CenterHorizontally), Alignment.CenterVertically) {
                mini(Modifier.weight(1f, fill = false))
                pildora()
            }
        } else {
            Column(barra, horizontalAlignment = Alignment.CenterHorizontally) {
                mini(Modifier)
                pildora()
            }
        }
        val song = playerState.current
        if (sheet.visible && song != null) {
            val favorita = song.id in favoriteIds
            PlayerOverlay(
                sheet, playerState, song, queue, player, letras, snackbar, avisos, favorita,
                onAddToPlaylist = { elegirLista(song) },
                onActivateLrclib = {
                    pendienteId = song.id
                    llegoAAjustes = false
                    avisos.launch { sheet.close(reduceMotion) }
                    nav.navigate("$RUTA_AJUSTES?resaltar=lrclib")
                },
            ) {
                vm.setFavorite(song.id, !favorita)
            }
        }
        eligiendo?.let { e ->
            ChoosePlaylistSheet(
                e.detalle,
                listas,
                onChoose = { p ->
                    eligiendo = null
                    avisos.launch { agregar(e, p.id, p.name) }
                },
                onNew = {
                    eligiendo = null
                    paraAgregar = e
                    creando = true
                },
                onDismiss = { eligiendo = null },
            )
        }
        if (creando) {
            CreatePlaylistDialog(
                onCreate = { nombre ->
                    creando = false
                    val p = paraAgregar
                    paraAgregar = null
                    avisos.launch {
                        val id = vm.createPlaylist(nombre)
                        if (p == null) nav.navigate("$RUTA_LISTA/$id?agregar=true") else agregar(p, id, nombre)
                    }
                },
                onDismiss = {
                    creando = false
                    paraAgregar = null
                },
            )
        }
        renombrando?.let { (id, nombre) ->
            CreatePlaylistDialog(
                onCreate = { nuevo ->
                    renombrando = null
                    avisos.launch { vm.renamePlaylist(id, nuevo) }
                },
                onDismiss = { renombrando = null },
                initial = nombre,
                title = R.string.renombrar_lista,
                confirm = R.string.guardar,
            )
        }
        borrandoLista?.let { (id, nombre) ->
            DeletePlaylistDialog(
                nombre,
                onConfirm = {
                    borrandoLista = null
                    // Desde su pantalla se vuelve a la raíz de la pestaña antes de que la lista deje de existir.
                    if (!enRaiz) nav.popBackStack(pestana, inclusive = false)
                    avisos.launch {
                        val deshacer = vm.deletePlaylist(id)
                        avisar(res.getString(R.string.borraste_lista, nombre), res.getString(R.string.deshacer), deshacer)
                    }
                },
                onDismiss = { borrandoLista = null },
            )
        }
        // Encima de la capa del reproductor: el aviso de Deshacer de la cola también se ve (DEC-09).
        SnackbarHost(
            snackbar,
            Modifier.align(Alignment.BottomCenter).then(
                if (sheet.visible) Modifier.navigationBarsPadding().padding(bottom = RolaSpacing.md) else Modifier.padding(bottom = abajo),
            ),
        ) {
            // Colores de Figma (SCR-52): acción en primaryContainer.
            Snackbar(it, shape = MaterialTheme.shapes.small, actionColor = MaterialTheme.colorScheme.primaryContainer)
        }
    }
    }
}

/** Entrada de lista, álbum o artista: [px] desde la derecha con fundido; con [reduce], solo fundido corto. */
internal fun entradaHija(reduce: Boolean, px: Int): EnterTransition = if (reduce) {
    fadeIn(tween(RolaMotion.REDUCIDA))
} else {
    fadeIn(tween(RolaMotion.HIJA_ENTRA, easing = RolaMotion.EaseOut)) +
        slideInHorizontally(tween(RolaMotion.HIJA_ENTRA, easing = RolaMotion.EaseOut)) { px }
}

/** Al volver, la hija sale hacia la derecha, más rápido de lo que entró; con [reduce], solo fundido corto. */
internal fun salidaHija(reduce: Boolean, px: Int): ExitTransition = if (reduce) {
    fadeOut(tween(RolaMotion.REDUCIDA))
} else {
    fadeOut(tween(RolaMotion.HIJA_SALE, easing = RolaMotion.EaseOut)) +
        slideOutHorizontally(tween(RolaMotion.HIJA_SALE, easing = RolaMotion.EaseOut)) { px }
}

/** Reproduciendo con Cola y la hoja del temporizador, dentro de la capa que crece desde la tarjeta. */
@Composable
private fun PlayerOverlay(
    sheet: PlayerSheetState,
    state: PlayerState,
    song: Song,
    queue: QueueState,
    player: PlayerConnection,
    lyrics: LyricsViewModel,
    snackbar: SnackbarHostState,
    avisos: CoroutineScope,
    favorite: Boolean,
    onAddToPlaylist: () -> Unit,
    onActivateLrclib: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val reduce = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val res = LocalResources.current
    val colores = rememberCoverColors(song)
    val posicion = rememberPosition(state)
    var temporizador by rememberSaveable { mutableStateOf(false) }
    val estadoLetra by lyrics.state.collectAsStateWithLifecycle()
    // Sin restos de la canción anterior mientras se resuelve la nueva.
    val letra = estadoLetra.takeIf { it.mediaId == song.id } ?: LyricsUiState.Loading(song.id)
    fun aviso(texto: String, accion: String? = null, alAccion: () -> Unit = {}) {
        avisos.launch {
            snackbar.currentSnackbarData?.dismiss() // el aviso nuevo reemplaza al anterior
            if (snackbar.showSnackbar(texto, accion, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) alAccion()
        }
    }
    val lrclib by lyrics.lrclibEnabled.collectAsStateWithLifecycle()
    val elegirCarpeta = rememberLyricsFolderPicker { uri -> lyrics.useFolder(uri, song) }
    // Al abrir, la pantalla no se asoma mientras se resuelve: si no hay nada, sale directo la hoja SCR-61.
    // Ya abierta, se queda al cambiar de canción aunque la nueva no tenga letra; también al girar (DEC-38).
    var letraEnPantalla by rememberSaveable { mutableStateOf(false) }
    val verLetra = sheet.lyricsOpen && when (letra) {
        is LyricsUiState.Options -> false
        is LyricsUiState.Loading -> letraEnPantalla
        else -> true
    }
    SideEffect { letraEnPantalla = verLetra }
    // Se resuelve al abrir y con cada canción mientras está abierta (FR-006).
    LaunchedEffect(song.id, sheet.lyricsOpen) { if (sheet.lyricsOpen) lyrics.load(song, letraEnPantalla) }
    // Atrás siempre cierra Letras, aunque todavía se esté resolviendo y no se vea nada (la capa ya no responde sola).
    BackHandler(sheet.lyricsOpen) { sheet.lyricsOpen = false }
    val cancionActual by rememberUpdatedState(song)
    LaunchedEffect(lyrics) {
        lyrics.events.collect { e ->
            when (e) {
                LyricsEvent.Saved -> aviso(res.getString(R.string.letra_guardada))
                LyricsEvent.Offline -> aviso(res.getString(R.string.letra_sin_conexion), res.getString(R.string.reintentar)) {
                    lyrics.searchOnline(cancionActual)
                }
                LyricsEvent.LrclibOff -> onActivateLrclib()
                LyricsEvent.ChangeOffline -> aviso(res.getString(R.string.letra_sin_conexion))
            }
        }
    }
    PlayerSheet(
        sheet,
        colores.container,
        card = { MiniCardContent(state, song, colores, posicion, onToggle = {}) },
    ) {
        NowPlayingScreen(
            state,
            colores,
            posicion,
            onClose = { scope.launch { sheet.close(reduce) } },
            onToggle = player::togglePlayPause,
            onPrevious = player::previous,
            onNext = player::next,
            onSeek = player::seekTo,
            onShuffle = player::toggleShuffle,
            onRepeat = player::cycleRepeat,
            onOpenQueue = { sheet.queueOpen = true },
            onOpenTimer = { temporizador = true },
            favorite = favorite,
            onToggleFavorite = onToggleFavorite,
            onAddToPlaylist = onAddToPlaylist,
            onOpenLyrics = {
                lyrics.load(song) // antes de abrir: si quedó en «Sin letra» sin buscarla, sale la hoja y no Letras
                sheet.lyricsOpen = true
            },
        )
        AnimatedVisibility(
            verLetra,
            enter = entradaCapa(reduce),
            exit = salidaCapa(reduce),
        ) {
            LyricsScreen(
                state,
                colores,
                posicion,
                letra,
                onClose = { sheet.lyricsOpen = false },
                onToggle = player::togglePlayPause,
                onSeek = player::seekTo,
                onPickFolder = elegirCarpeta,
                onSearchOnline = { lyrics.searchOnline(song) },
                onChange = { lyrics.openChange(song) },
                modifier = Modifier.cerrarDeslizando { sheet.lyricsOpen = false },
                onOffset = lyrics::adjustOffset,
                lrclibEnabled = lrclib,
                onShuffle = player::toggleShuffle,
                onPrevious = player::previous,
                onNext = player::next,
                onRepeat = player::cycleRepeat,
            )
        }
        val cambio by lyrics.change.collectAsStateWithLifecycle()
        if (cambio !is ChangeUi.Hidden) {
            ChangeLyricsSheet(cambio, song.durationMs, onUse = { lyrics.choose(song, it) }, onDismiss = lyrics::closeChange)
        }
        // Nada guardado ni en la carpeta: hoja «Buscar letra» sobre Reproduciendo (FR-003).
        if (sheet.lyricsOpen && letra is LyricsUiState.Options) {
            LyricsOptionsSheet(
                lrclib,
                onPhone = elegirCarpeta,
                onInternet = { lyrics.searchOnline(song) },
                onDismiss = { sheet.lyricsOpen = false },
            )
        }
        AnimatedVisibility(
            sheet.queueOpen,
            enter = entradaCapa(reduce),
            exit = salidaCapa(reduce),
        ) {
            BackHandler { sheet.queueOpen = false }
            QueueScreen(
                song,
                colores,
                queue.upNext,
                onBack = { sheet.queueOpen = false },
                onMove = player::moveUpNext,
                onRemove = { i ->
                    player.removeUpNext(i)?.let { r ->
                        aviso(res.getString(R.string.quitaste, r.item.mediaMetadata.title), res.getString(R.string.deshacer)) {
                            player.undoRemove(r)
                        }
                    }
                },
                onPlay = player::playUpNext,
                onClear = {
                    player.clearUpNext()?.let { c ->
                        aviso(res.getString(R.string.limpiaste), res.getString(R.string.deshacer)) { player.undoClear(c) }
                    }
                },
                modifier = Modifier.cerrarDeslizando { sheet.queueOpen = false },
            )
        }
        if (temporizador) {
            SleepTimerSheet(
                state.timer,
                state.timerEndsAtMs,
                onStart = { o ->
                    player.setSleepTimer(o)
                    temporizador = false
                    aviso(res.timerMessage(o))
                },
                onDismiss = { temporizador = false },
            )
        }
    }
}

/** Cola y Letras suben sobre Reproduciendo; con reducir movimiento, solo fundido (DEC-28). */
private fun entradaCapa(reduce: Boolean) = if (reduce) {
    fadeIn(tween(RolaMotion.MEDIA))
} else {
    slideInVertically(tween(RolaMotion.LENTA, easing = RolaMotion.EaseOut)) { it } + fadeIn(tween(RolaMotion.MEDIA))
}

private fun salidaCapa(reduce: Boolean) = if (reduce) {
    fadeOut(tween(RolaMotion.RAPIDA))
} else {
    slideOutVertically(tween(200, easing = RolaMotion.EaseOut)) { it } + fadeOut(tween(RolaMotion.RAPIDA))
}

/** Lo que se va a añadir a una lista; [detalle] va debajo del título de SCR-55. [grupo]: álbum o artista (el aviso cuenta). */
internal data class ParaLista(val ids: List<Long>, val detalle: String, val grupo: Boolean = false) {
    companion object {
        /** Sobrevive al giro (DEC-38); sin hoja (`null`) no se guarda nada. */
        val Saver = Saver<ParaLista?, List<Any>>(
            save = { p -> p?.let { listOf(it.ids.toLongArray(), it.detalle, it.grupo) } },
            restore = { ParaLista((it[0] as LongArray).toList(), it[1] as String, it[2] as Boolean) },
        )
    }
}

private const val RUTA_LISTA = "lista"
private const val RUTA_AJUSTES = "ajustes"
private const val RUTA_LETRAS = "letras"
private const val RUTA_ALBUM = "album"
private const val RUTA_ARTISTA = "artista"

/** Sin nombre = «Artista desconocido» (sin argumento); el nombre va codificado porque puede traer «/» o «?». */
private fun rutaArtista(nombre: String?) = if (nombre == null) RUTA_ARTISTA else "$RUTA_ARTISTA?nombre=${Uri.encode(nombre)}"
