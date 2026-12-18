package com.veltix.praktikum9

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: FilmViewModel by viewModels()
    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvSession: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnLoad: Button
    private lateinit var btnLogout: Button
    private var films: List<Film> = emptyList()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        ApiClient.init(this)
        session = SessionManager(this)
        super.onCreate(savedInstanceState)
        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        tvSession = findViewById(R.id.tvSession)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnLoad = findViewById(R.id.btnLoad)
        btnLogout = findViewById(R.id.btnLogout)
        adapter = FilmAdapter(this)

        tvSession.text = "Masuk sebagai ${session.name()}"
        val listView = findViewById<ListView>(R.id.listFilm)
        listView.adapter = adapter
        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra(DetailActivity.EXTRA_ID, films[position].id)
            startActivity(intent)
        }
        btnSearch.setOnClickListener { search() }
        btnLoad.setOnClickListener { search() }
        btnLogout.setOnClickListener { logout() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state -> render(state) }
            }
        }
    }

    private fun search() {
        viewModel.load(etSearch.text.toString().trim())
    }

    private fun render(state: FilmUiState) {
        when (state) {
            is FilmUiState.Loading -> {
                progress.visibility = View.VISIBLE
                btnLoad.isEnabled = false
                btnSearch.isEnabled = false
                tvStatus.text = "Memuat data film.."
            }

            is FilmUiState.Success -> {
                progress.visibility = View.GONE
                btnLoad.isEnabled = true
                btnSearch.isEnabled = true
                films = state.films
                adapter.submit(state.films)
                tvStatus.text = if (state.films.isEmpty()) {
                    "Tidak ada film yang cocok"
                } else {
                    "Menampilkan ${state.films.size} dari ${state.total} film"
                }
            }

            is FilmUiState.Error -> {
                progress.visibility = View.GONE
                btnLoad.isEnabled = true
                btnSearch.isEnabled = true
                tvStatus.text = state.error.message
                Log.w("Film", "Permintaan gagal: ${state.error.message}")
                if (state.error is ApiError.Unauthorized) {
                    session.clear()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
        }
    }

    private fun logout() {
        lifecycleScope.launch {
            try {
                ApiClient.filmApi.logout()
            } catch (e: Exception) {
                Log.w("Login", "Logout server gagal, salinan lokal tetap dihapus", e)
            }
            session.clear()
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }
}