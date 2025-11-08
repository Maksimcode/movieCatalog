package com.example.moviecatalog.movieScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.moviecatalog.R
import com.example.moviecatalog.movieScreen.data.GenreRequest
import com.example.moviecatalog.movieScreen.data.MovieDetailsRequest
import com.example.moviecatalog.movieScreen.data.ReviewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.lerp

private val HEADER_HEIGHT = 250.dp

@Composable
fun MovieScreen(
    viewModel: MovieViewModel,
    onBackClick: () -> Unit
) {
    val movie by viewModel.movieDetails.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isLoading by viewModel.loading.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    val scrollOffset: Float = if (listState.firstVisibleItemIndex == 0) {
        min(1f, listState.firstVisibleItemScrollOffset / (HEADER_HEIGHT.value * 3f))
    } else {
        1f
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF150D0B),
        topBar = {
            MovieAppBar(
                movieTitle = movie?.name ?: "",
                scrollOffset = scrollOffset,
                isFavorite = isFavorite,
                onBackClick = onBackClick,
                onFavoriteClick = viewModel::toggleFavoriteStatus
            )
        }
    ) { paddingValues ->
        if (isLoading && movie == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (movie != null) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding())
            ) {
                item {
                    MovieHeader(movie = movie!!, scrollOffset = scrollOffset)
                }

                item {
                    MovieDescriptionSection(
                        movie = movie!!
                    )
                }

                item {
                    Button(
                        onClick = { /* TODO: Открытие выпадающего меню */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 16.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 0.dp
                            ),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF3A01))
                    ) {
                        Text("Добавить в коллекцию", color = Color.White)
                    }
                }

                item {
                    MovieDetailsSection(movie = movie!!)
                }

                item {
                    MovieGenresSection(genres = movie!!.genres.orEmpty())
                }

                item {
                    MovieReviewsSection(
                        reviews = movie!!.reviews.orEmpty()
                    )
                }
            }
        } else {
            Text(
                "Не удалось загрузить фильм",
                modifier = Modifier.padding(16.dp),
                color = Color.White
            )
        }
    }
}

@Composable
fun MovieAppBar(
    movieTitle: String,
    scrollOffset: Float,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val barAlpha = min(1f, scrollOffset * 2f)
    val titleAlpha = min(1f, (scrollOffset - 0.5f) * 2f)
    val darkBgColor = Color(0xFF150D0B)
    val accentColor = Color(0xFFEF3A01)

    @OptIn(ExperimentalMaterial3Api::class)
    CenterAlignedTopAppBar(
        title = {
            Text(
                movieTitle,
                color = Color.White.copy(alpha = titleAlpha),
                maxLines = 1
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }
        },
        actions = {
            IconButton(onClick = onFavoriteClick) {
                val icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder
                val tintColor = accentColor

                Icon(
                    imageVector = icon,
                    contentDescription = "Избранное",
                    tint = tintColor
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = darkBgColor.copy(alpha = barAlpha),
            scrolledContainerColor = darkBgColor
        )
    )
}

@Composable
fun MovieHeader(movie: MovieDetailsRequest, scrollOffset: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HEADER_HEIGHT)
            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
    ) {
        AsyncImage(
            model = movie.poster,
            contentDescription = movie.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Spacer(
            Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0f),
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = movie.name ?: "Название фильма",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 1f - scrollOffset)
            )
        }
    }
}

@Composable
fun MovieDescriptionSection(movie: MovieDetailsRequest) {
    Column(modifier = Modifier.padding(
        top = 16.dp,
        start = 16.dp,
        end = 16.dp,
        bottom = 0.dp
    )) {
        Text(
            text = movie.description ?: "Описание отсутствует.",
            color = Color.White
        )
    }
}

@Composable
fun MovieDetailsSection(movie: MovieDetailsRequest) {
    Column(modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()) {

        Text(
            "О фильме",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp),
            color = Color.White
        )

        InfoRow(label = "Год", value = movie.year.toString())
        InfoRow(label = "Страна", value = movie.country ?: "—")
        InfoRow(label = "Время", value = "${movie.time} мин.")
        InfoRow(label = "Слоган", value = movie.tagline ?: "—")
        InfoRow(label = "Режиссёр", value = movie.director ?: "—")
        InfoRow(label = "Бюджет", value = movie.budget?.let { "$$it" } ?: "—")
        InfoRow(label = "Сборы в мире", value = movie.fees?.let { "$$it" } ?: "—")
        InfoRow(label = "Возраст", value = "${movie.ageLimit}+")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieGenresSection(genres: List<GenreRequest>) {
    if (genres.isNotEmpty()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Жанры",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                genres.forEach { genre: GenreRequest ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEF3A01)
                    ) {
                        Text(
                            text = genre.name ?: "Жанр",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun ReviewCard(review: ReviewModel) {
    val dateString = try {
        val apiDateString = review.createDateTime
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT)
        var parsedDate: Date? = null
        parsedDate = parser.parse(apiDateString)
        val uiDateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

        if (parsedDate != null) {
            uiDateFormat.format(parsedDate)
        } else {
            "Дата неизвестна"
        }
    } catch (e: Exception) {
        "Дата неизвестна"
    }

    val borderColor = Color(0xFFD1D1D1)
    val cornerRadius = 8.dp
    val paddingInside = 8.dp

    val authorName = if (review.isAnonymous) {
        "Анонимный пользователь"
    } else {
        review.author.nickName ?: "Аноним"
    }

    val redColor = Color(0xFFDF2800)
    val greenColor = Color(0xFF4CAF50)

    val minRating = 1
    val maxRating = 10
    val fraction = (review.rating - minRating).toFloat() / (maxRating - minRating).toFloat()

    val ratingColor = lerp(start = redColor, stop = greenColor, fraction = fraction)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            .background(Color.Transparent)
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            .background(Color.Transparent)
            .padding(paddingInside)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (review.author.avatar.isNullOrEmpty()) {
                Image(
                    painter = painterResource(id = R.drawable.account_logo),
                    contentDescription = authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                AsyncImage(
                    model = review.author.avatar,
                    contentDescription = authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }
            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = authorName,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = review.reviewText ?: "Отзыв отсутствует.",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = dateString,
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.Start)
        )
    }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = paddingInside, end = paddingInside)
                .width(42.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ratingColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = review.rating.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun MovieReviewsSection(reviews: List<ReviewModel>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Отзывы",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            // TODO: Кнопка "Добавить отзыв"
        }

        Spacer(Modifier.height(16.dp))

        if (reviews.isEmpty()) {
            Text(
                "Пока нет отзывов.",
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reviews.forEach { review ->
                    ReviewCard(review = review)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color(0xFFB3B3B3),
            modifier = Modifier.width(100.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}