package com.example.a08_04

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a08_04.databinding.ActivityMainBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var movieAdapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupRecyclerView()
        fetchMovies()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter(emptyList()) { movie ->
            bookTicket(movie)
        }
        binding.rvMovies.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = movieAdapter
        }
    }

    private fun fetchMovies() {
        db.collection("movies")
            .get()
            .addOnSuccessListener { result ->
                val movies = result.toObjects(Movie::class.java)
                if (movies.isEmpty()) {
                    seedData()
                } else {
                    movieAdapter.updateMovies(movies)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching movies: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun bookTicket(movie: Movie) {
        val user = auth.currentUser ?: return
        val ticketId = UUID.randomUUID().toString()
        val ticket = Ticket(
            id = ticketId,
            userId = user.uid,
            movieTitle = movie.title,
            theaterName = "Galaxy Cinema",
            time = Timestamp.now(),
            seatNumber = "A1",
            purchaseDate = Timestamp.now()
        )

        db.collection("tickets").document(ticketId)
            .set(ticket)
            .addOnSuccessListener {
                Toast.makeText(this, "Ticket booked for ${movie.title}!", Toast.LENGTH_LONG).show()
                // Giả lập gửi Push Notification nhắc giờ chiếu ngay lập tức
                showLocalNotification(movie.title)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Booking failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showLocalNotification(movieTitle: String) {
        val channelId = "movie_reminders"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Movie Reminders", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🎬 Movie Showtime Reminder")
            .setContentText("Your movie '$movieTitle' is starting soon at Galaxy Cinema!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(movieTitle.hashCode(), notification)
    }

    private fun seedData() {
        val sampleMovies = listOf(
            Movie("1", "Avatar: The Way of Water", "Sci-Fi film", "url1", 192, "Sci-Fi"),
            Movie("2", "John Wick: Chapter 4", "Action thriller", "url2", 169, "Action"),
            Movie("3", "The Super Mario Bros. Movie", "Animation", "url3", 92, "Animation")
        )
        sampleMovies.forEach { movie ->
            db.collection("movies").document(movie.id).set(movie)
        }
        movieAdapter.updateMovies(sampleMovies)
    }
}