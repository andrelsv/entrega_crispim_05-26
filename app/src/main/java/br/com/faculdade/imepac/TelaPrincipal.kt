package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TelaPrincipal : AppCompatActivity() {

    private lateinit var icPerfil: ImageView

    // Botões da loja
    private lateinit var btBuques: Button
    private lateinit var btPlantas: Button
    private lateinit var btPresentes: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_principal)

        supportActionBar?.hide()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Linkando com o XML
        icPerfil = findViewById(R.id.ic_perfil)
        btBuques = findViewById(R.id.bt_buques)
        btPlantas = findViewById(R.id.bt_plantas)
        btPresentes = findViewById(R.id.bt_presentes)

        // Ação ao clicar no Ícone de Perfil no canto superior: Redireciona para TelaPerfil
        icPerfil.setOnClickListener {
            val intent = Intent(this, TelaPerfil::class.java)
            startActivity(intent)
        }
    }
}