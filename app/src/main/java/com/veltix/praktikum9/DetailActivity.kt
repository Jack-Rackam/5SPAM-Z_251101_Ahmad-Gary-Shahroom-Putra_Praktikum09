package com.veltix.praktikum9

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private val repository = FilmRepository()
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        ApiClient.init(this)
        session = SessionManager(this)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        loadDetail(intent.getIntExtra(EXTRA_ID, -1))
    }

    private fun loadDetail(id: Int) {
        if (id <= 0) {
            progress.visibility = View.GONE
            tvStatus.text = "Id film tidak valid"
            return
        }

        progress.visibility = View.VISIBLE
        tvStatus.text = "Memuat detail film..."

        lifecycleScope.launch {
            when (val result = repository.getFilm(id)) {
                is ApiResult.Success -> {
                    tvStatus.text = ""
                    show(result.data)
                }
                is ApiResult.Failure -> {
                    tvStatus.text = result.error.message
                    Log.w("Film", "Detail gagal: ${result.error.message}")
                    if (result.error is ApiError.Unauthorized) {
                        session.clear()
                        startActivity(Intent(this@DetailActivity, LoginActivity::class.java))
                        finish()
                    }
                }
            }
            progress.visibility = View.GONE
        }
    }

    private fun show(film: Film) {
        val info = listOfNotNull(
            film.year?.toString(),
            film.runtime?.let { "$it menit" },
            if (film.rating > 0) "Rating ${film.rating}" else null
        ).joinToString(" • ")

        findViewById<TextView>(R.id.tvTitle).text = film.title
        findViewById<TextView>(R.id.tvInfo).text = info
        findViewById<TextView>(R.id.tvCategories).text =
            film.categories.joinToString(", ") { it.name }
        findViewById<TextView>(R.id.tvTagline).text = film.tagline.orEmpty()
        findViewById<TextView>(R.id.tvOverview).text =
            film.overview?.takeIf { it.isNotBlank() } ?: "Sinopsis belum tersedia"
        findViewById<ImageView>(R.id.ivPoster).load(film.posterUrl) {
            placeholder(android.R.drawable.ic_menu_gallery)
            error(android.R.drawable.ic_menu_gallery)
        }
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}