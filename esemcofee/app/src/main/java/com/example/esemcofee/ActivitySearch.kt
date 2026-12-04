package com.example.esemcofee

import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import java.net.URL
import kotlin.concurrent.thread

class ActivitySearch : AppCompatActivity() {

    private var allCoffeeJson = JSONArray()
    private lateinit var rvSearch: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        btnBack = findViewById(R.id.btnBack)
        etSearch = findViewById(R.id.etSearch)
        rvSearch = findViewById(R.id.rvSearch)

        rvSearch.layoutManager = LinearLayoutManager(this)


        btnBack.setOnClickListener {
            finish()
        }


        loadCoffeeData()


        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                filterCoffee(s?.toString()?.trim() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCoffeeData() {
        thread {
            try {
                val response = URL("http://192.168.1.124:5000/api/coffee")
                    .openStream()
                    .bufferedReader()
                    .readText()

                allCoffeeJson = JSONArray(response)

                runOnUiThread {
                    displaySearchResults(allCoffeeJson)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun filterCoffee(query: String) {
        if (query.isEmpty()) {
            displaySearchResults(allCoffeeJson)
            return
        }

        val filtered = JSONArray()
        for (i in 0 until allCoffeeJson.length()) {
            val item = allCoffeeJson.getJSONObject(i)
            val name = item.getString("name")
            if (name.contains(query, ignoreCase = true)) {
                filtered.put(item)
            }
        }
        displaySearchResults(filtered)
    }

    private fun displaySearchResults(data: JSONArray) {
        class SearchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val txtName2: TextView = view.findViewById(R.id.txtName2)
            val txtCategory2: TextView = view.findViewById(R.id.txtCategory2)
            val txtRating2: TextView = view.findViewById(R.id.txtRating2)
            val txtPrice2: TextView = view.findViewById(R.id.txtPrice2)
            val imageCofee2: ImageView = view.findViewById(R.id.imageCofee2)
        }

        rvSearch.adapter = object : RecyclerView.Adapter<SearchViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.card_top_pick, parent, false)
                return SearchViewHolder(view)
            }

            override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
                val item = data.getJSONObject(position)
                val imagePath = item.getString("imagePath")
                val name = item.getString("name")
                val coffeeId = item.getInt("id")

                holder.txtName2.text = name
                holder.txtCategory2.text = item.getString("category")
                holder.txtRating2.text = item.getString("rating")
                holder.txtPrice2.text = "$ ${item.getString("price")}"


                holder.itemView.setOnClickListener {
                    Toast.makeText(
                        holder.itemView.context,
                        "Buka detail: $name (ID: $coffeeId)",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                thread {
                    try {
                        val image = URL("http://192.168.1.12:5000/images/$imagePath").openStream()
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
}
