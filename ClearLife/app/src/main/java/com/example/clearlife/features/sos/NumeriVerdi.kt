package com.example.clearlife.features.sos

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.clearlife.R

class NumeriVerdi : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_numeri_verdi)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupDialer(R.id.numFumo, "800554088")
        setupDialer(R.id.numAlcol, "800632000")
        setupDialer(R.id.numAzzardo, "800558822")
    }

    private fun setupDialer(viewId: Int, number: String) {
        findViewById<TextView>(viewId).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
            startActivity(intent)
        }
    }
}