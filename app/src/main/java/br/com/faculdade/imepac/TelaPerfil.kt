package br.com.faculdade.imepac

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast // Adicionado para exibir mensagens de erro, se precisar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore // Import do Firestore!

class TelaPerfil : AppCompatActivity() {

    private lateinit var edit_email: EditText
    private lateinit var edit_usuario: EditText
    private lateinit var bt_sair: Button
    private lateinit var db: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_perfil)

        supportActionBar?.hide()

        iniciarComponentes()
        fetchAllNames();

        // Chama a função para puxar os dados assim que a tela abre
        recuperarDadosUsuario()

        bt_sair.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this@TelaPerfil, FormLogin::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        val userEmail = FirebaseAuth.getInstance().currentUser?.email
        edit_email.setText(userEmail)

        if (userEmail != null) {
            buscarNomeDoEmail(userEmail)
        }
    }
    fun buscarNomeDoEmail(email: String){
        val usuariosRef = db.collection("Usuarios")
        val query = usuariosRef.whereEqualTo("email", email)

        query.get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val documento = querySnapshot.documents[0]
                    val nome = documento.getString("nome")
                    if (nome != null) {
                        edit_usuario.setText(nome)
                    } else {
                        println("Nome não encontrado para o e-mail $email")
                    }
                } else {
                    println("Nenhum documento encontrado para o e-mail $email")
                }
            }
            .addOnFailureListener { e -> println("Erro ao buscar documento: $e")
            }

    }
    fun fetchAllNames() {
        val db = FirebaseFirestore.getInstance()
        val usuariosRef = db.collection("usuarios")
        usuariosRef.get().addOnSuccessListener { querySnapshot ->
            for (document in querySnapshot.documents) {
                val nome = document.getString ("nome")
                println("Nome: $nome")
            }
        }.addOnFailureListener { exception ->
            println("Erro ao buscar os nomes: ${exception.message}")
        }}

    private fun iniciarComponentes() {
        edit_email = findViewById(R.id.textEmailUser)
        edit_usuario = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)
    }

    private fun recuperarDadosUsuario() {
        val usuarioAtual = FirebaseAuth.getInstance().currentUser
        val db = FirebaseFirestore.getInstance()

        if (usuarioAtual != null) {
            val usuarioID = usuarioAtual.uid

            // Faz uma busca na coleção "Usuarios" procurando quem tem esse UID
            db.collection("Usuarios").whereEqualTo("uid", usuarioID)
                .get()
                .addOnSuccessListener { documentos ->
                    // O get() retorna uma lista, então fazemos um for para pegar o documento
                    for (documento in documentos) {
                        val nome = documento.getString("nome")
                        val email = documento.getString("email")

                        // Atualiza os EditTexts com os dados puxados do banco
                        edit_usuario.setText(nome)
                        edit_email.setText(email)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Erro ao carregar dados do usuário", Toast.LENGTH_SHORT).show()
                }
        }
    }

}