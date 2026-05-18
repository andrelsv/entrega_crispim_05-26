package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TelaPerfil : AppCompatActivity() {

    private lateinit var edit_email: EditText
    private lateinit var edit_usuario: EditText
    private lateinit var bt_sair: Button
    private lateinit var ic_voltar: ImageView
    private lateinit var db: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_perfil)

        supportActionBar?.hide()

        iniciarComponentes()
        recuperarDadosUsuario()

        bt_sair.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this@TelaPerfil, FormLogin::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun iniciarComponentes() {
        edit_email = findViewById(R.id.textEmailUser)
        edit_usuario = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)
        ic_voltar = findViewById(R.id.ic_voltar)
        db = FirebaseFirestore.getInstance()

        ic_voltar.setOnClickListener { finish() }
    }

    private fun recuperarDadosUsuario() {
        val usuarioAtual = FirebaseAuth.getInstance().currentUser ?: return
        edit_email.setText(usuarioAtual.email)

        db.collection("Usuarios").document(usuarioAtual.uid)
            .get()
            .addOnSuccessListener { documento ->
                if (!documento.exists()) {
                    Toast.makeText(this, "Perfil não encontrado para esse usuário", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                edit_usuario.setText(documento.getString("nome"))
                edit_email.setText(documento.getString("email"))
            }
            .addOnFailureListener { e ->
                Log.e("TelaPerfil", "Erro ao ler Usuarios", e)
                Toast.makeText(this, "Erro ao carregar dados do usuário: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}