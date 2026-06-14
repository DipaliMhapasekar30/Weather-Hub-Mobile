package com.example.weatherhub

import android.R
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    var cityInput: EditText? = null
    var searchBtn: Button? = null
    var resultText: TextView? = null

    var API_KEY: String = "YOUR_API_KEY"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityInput = findViewById<EditText?>(R.id.cityInput)
        searchBtn = findViewById<Button?>(R.id.searchBtn)
        resultText = findViewById<TextView?>(R.id.resultText)

        searchBtn!!.setOnClickListener(View.OnClickListener { v: View? ->
            val city = cityInput!!.getText().toString()
            if (!city.isEmpty()) {
                getWeather(city)
            } else {
                Toast.makeText(this, "Enter city name", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getWeather(city: String) {
        Thread(Runnable {
            try {
                val urlString = ("https://api.openweathermap.org/data/2.5/weather?q="
                        + city + "&appid=" + API_KEY + "&units=metric")

                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.setRequestMethod("GET")

                val reader = BufferedReader(
                    InputStreamReader(conn.getInputStream())
                )

                val response = StringBuilder()
                var line: String?

                while ((reader.readLine().also { line = it }) != null) {
                    response.append(line)
                }

                val jsonObject = JSONObject(response.toString())

                val temp = jsonObject.getJSONObject("main").getString("temp")
                val humidity = jsonObject.getJSONObject("main").getString("humidity")
                val wind = jsonObject.getJSONObject("wind").getString("speed")
                val desc = jsonObject.getJSONArray("weather")
                    .getJSONObject(0).getString("description")

                runOnUiThread(Runnable {
                    resultText!!.setText(
                        "🌍 Weather: " + desc +
                                "\n🌡 Temp: " + temp + "°C" +
                                "\n💧 Humidity: " + humidity + "%" +
                                "\n🌬 Wind: " + wind + " m/s"
                    )
                })
            } catch (e: Exception) {
                runOnUiThread(Runnable {
                    Toast.makeText(
                        this,
                        "Error fetching weather",
                        Toast.LENGTH_SHORT
                    ).show()
                })
            }
        }).start()
    }
}