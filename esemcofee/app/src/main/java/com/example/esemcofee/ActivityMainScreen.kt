package com.example.esemcofee

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.esemcofee.databinding.ActivityMainScreen2Binding
import com.example.esemcofee.databinding.CofeecardBinding
import com.google.android.material.chip.Chip
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class ActivityMainScreen : AppCompatActivity() {

    private lateinit var binding: ActivityMainScreen2Binding
    private var allCoffeeJson = JSONArray()
    private var selectedCategory = "Americano"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainScreen2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Setup LayoutManager
        binding.horizontalRv.layoutManager = LinearLayoutManager(
            this@ActivityMainScreen,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        binding.topPickRv.layoutManager = LinearLayoutManager(
            this@ActivityMainScreen,
            LinearLayoutManager.VERTICAL,
            false
        )

        // 2. Event Klik Shopping Bag (Cart)
        binding.btnCart.setOnClickListener {
            Toast.makeText(this, "Membuka keranjang belanja...", Toast.LENGTH_SHORT).show()
            // val intent = Intent(this, CartActivity::class.java)
            // startActivity(intent)
        }

        // 3. Event Klik Search Bar: Buka Search Screen
        val openSearch = {
            val intent = Intent(this, ActivitySearch::class.java)
            startActivity(intent)
        }
        binding.etSearch.setOnClickListener { openSearch() }
        binding.layoutSearch.setEndIconOnClickListener { openSearch() }

        // 4. Load Data Kategori & Coffee
        loadCategories()
        loadCoffeeData()

        // 5. Listener Chip Kategori: saat diklik, filter list kopi horizontal
        binding.cgP.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId != null) {
                val chip = group.findViewById<Chip>(checkedId)
                selectedCategory = chip?.text?.toString() ?: ""
                Log.d("api", "Kategori dipilih: $selectedCategory")
                filterCoffee(selectedCategory)
            } else {
                displayCoffee(allCoffeeJson)
            }
        }
    }

    private fun loadCategories() {
        thread {
            try {
                val response = URL("http://192.168.0.103:5000/api/coffee-category")
                    .openStream()
                    .bufferedReader()
                    .readText()
                val responseJson = JSONArray(response)

                runOnUiThread {
                    binding.cgP.removeAllViews()

                    val bgStateList = ColorStateList(
                        arrayOf(
                            intArrayOf(android.R.attr.state_checked),
                            intArrayOf(-android.R.attr.state_checked)
                        ),
                        intArrayOf(
                            Color.parseColor("#156545"),
                            Color.parseColor("#EAEAEA")
                        )
                    )

                    val textStateList = ColorStateList(
                        arrayOf(
                            intArrayOf(android.R.attr.state_checked),
                            intArrayOf(-android.R.attr.state_checked)
                        ),
                        intArrayOf(
                            Color.WHITE,
                            Color.parseColor("#757575")
                        )
                    )

                    for (i in 0 until responseJson.length()) {
                        val item = responseJson.getJSONObject(i)
                        val name = item.getString("name")
                        val id = item.getInt("id")

                        val chip = Chip(this@ActivityMainScreen).apply {
                            text = name
                            this.id = id
                            isCheckable = true
                            chipBackgroundColor = bgStateList
                            setTextColor(textStateList)
                            chipStrokeWidth = 0f

                            if (name.equals("Americano", ignoreCase = true)) {
                                isChecked = true
                            }
                        }
                        binding.cgP.addView(chip)
                    }
                }
            } catch (e: Exception) {
                Log.e("api", "Error load categories: ${e.message}")
            }
        }
    }

    // Mengambil semua data Coffee
    private fun loadCoffeeData() {
        thread {
            try {
                val response = URL("http://192.168.0.103:5000/api/coffee")
                    .openStream()
                    .bufferedReader()
                    .readText()

                allCoffeeJson = JSONArray(response)

                runOnUiThread {
                    // Filter kopi horizontal berdasarkan kategori awal (Americano)
                    filterCoffee(selectedCategory)

                    // Tampilkan SEMUA data kopi di Top Pick (vertikal)
                    displayTopPicks(allCoffeeJson)
                }
            } catch (e: Exception) {
                Log.e("api", "Error load coffee: ${e.message}")
            }
        }
    }

    // Filter daftar kopi horizontal berdasarkan kategori
    private fun filterCoffee(categoryName: String) {
        val filtered = JSONArray()
        for (i in 0 until allCoffeeJson.length()) {
            val item = allCoffeeJson.getJSONObject(i)
            if (item.getString("category").equals(categoryName, ignoreCase = true)) {
                filtered.put(item)
            }
        }
        displayCoffee(if (filtered.length() > 0) filtered else allCoffeeJson)
    }

    // Menampilkan daftar kopi horizontal
    private fun displayCoffee(data: JSONArray) {
        class CoffeCardViewHolder(val bind: CofeecardBinding) : RecyclerView.ViewHolder(bind.root)

        binding.horizontalRv.adapter = object : RecyclerView.Adapter<CoffeCardViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoffeCardViewHolder {
                return CoffeCardViewHolder(
                    CofeecardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            override fun onBindViewHolder(holder: CoffeCardViewHolder, position: Int) {
                val item = data.getJSONObject(position)
                val imagePath = item.getString("imagePath")
                val name = item.getString("name")
                val rating = item.getString("rating")

                holder.bind.txtName.text = name
                holder.bind.txtRating.text = rating

                // Buka DetailScreenActivity saat item diklik
                holder.itemView.setOnClickListener {
                    openDetailScreen(item)
                }

                thread {
                    try {
                        val image = URL("http://192.168.0.103:5000/images/$imagePath").openStream()
                        val bitmap = BitmapFactory.decodeStream(image)
                        runOnUiThread {
                            holder.bind.imageCofee.setImageBitmap(bitmap)
                        }
                    } catch (_: Exception) {
                    }
                }
            }

            override fun getItemCount(): Int = data.length()
        }
    }

    // Menampilkan SEMUA data kopi di daftar Top Picks (vertikal)
    private fun displayTopPicks(data: JSONArray) {
        class TopPickViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val txtName2: TextView = view.findViewById(R.id.txtName2)
            val txtCategory2: TextView = view.findViewById(R.id.txtCategory2)
            val txtRating2: TextView = view.findViewById(R.id.txtRating2)
            val txtPrice2: TextView = view.findViewById(R.id.txtPrice2)
            val imageCofee2: ImageView = view.findViewById(R.id.imageCofee2)
        }

        binding.topPickRv.adapter = object : RecyclerView.Adapter<TopPickViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopPickViewHolder {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.card_top_pick, parent, false)
                return TopPickViewHolder(view)
            }

            override fun onBindViewHolder(holder: TopPickViewHolder, position: Int) {
                val item = data.getJSONObject(position)
                val imagePath = item.getString("imagePath")
                val name = item.getString("name")

                holder.txtName2.text = name
                holder.txtCategory2.text = item.getString("category")
                holder.txtRating2.text = item.getString("rating")
                holder.txtPrice2.text = "$ ${item.getString("price")}"

                // Buka DetailScreenActivity saat item diklik
                holder.itemView.setOnClickListener {
                    openDetailScreen(item)
                }

                thread {
                    try {
                        val image = URL("http://192.168.0.103:5000/images/$imagePath").openStream()
                        val bitmap = BitmapFactory.decodeStream(image)
                        runOnUiThread {
                            holder.imageCofee2.setImageBitmap(bitmap)
                        }
                    } catch (_: Exception) {
                    }
                }
            }

            override fun getItemCount(): Int = data.length()
        }
    }

    // Mengirim data kopi terpilih ke DetailScreenActivity
    private fun openDetailScreen(item: JSONObject) {
        val priceValue = item.optString("price").toDoubleOrNull() ?: item.optDouble("price", 0.0)

        val intent = Intent(this, DetailScreenActivity::class.java).apply {
            putExtra("COFFEE_ID", item.optInt("id"))
            putExtra("COFFEE_NAME", item.optString("name"))
            putExtra("COFFEE_CATEGORY", item.optString("category"))
            putExtra("COFFEE_DESCRIPTION", item.optString("description"))
            putExtra("COFFEE_RATING", item.optString("rating"))
            putExtra("COFFEE_PRICE", priceValue)
            putExtra("COFFEE_IMAGE", item.optString("imagePath"))
        }
        startActivity(intent)
    }
}