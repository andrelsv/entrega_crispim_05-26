package br.com.faculdade.imepac

import android.content.Intent // <-- Import da Intent adicionado!
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log.e
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView // <-- Import do TextView
import android.widget.Toast // <-- Sugiro Toast aqui para a mensagem não sumir com a troca de tela
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FormCadastro : AppCompatActivity() {

    private lateinit var edit_nome: EditText
    private lateinit var edit_email: EditText
    private lateinit var edit_senha: EditText
    private lateinit var btnCadastrar: Button
    private lateinit var textJaTemConta: TextView // <-- Declarando a nova variável

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_cadastro)

        supportActionBar?.hide()

        edit_nome = findViewById(R.id.edit_nome)
        edit_email = findViewById(R.id.edit_email)
        edit_senha = findViewById(R.id.edit_senha)
        btnCadastrar = findViewById(R.id.bt_cadastrar)
        textJaTemConta = findViewById(R.id.text_ja_tem_conta) // <-- Linkando com o XML

        // Ação de clique no texto "Já tem conta? Faça login"
        textJaTemConta.setOnClickListener {
            // Cria a intenção de ir dessa tela (this) para a tela de Login
            val intent = Intent(this, FormLogin::class.java)
            startActivity(intent)
            finish() // Encerra a tela de cadastro para o usuário não voltar pra cá ao apertar o botão de voltar do celular
        }

        btnCadastrar.setOnClickListener {
            val nome = edit_nome.text.toString().trim()
            val email = edit_email.text.toString().trim()
            val senha = edit_senha.text.toString().trim()

            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                val mensagemErro = "Campos não preenchidos, tente novamente"
                val snackbar = Snackbar.make(it, mensagemErro, Snackbar.LENGTH_LONG)
                snackbar.show()
            } else {
                cadastrarUsuario(it)
            }
        }
    }

    fun cadastrarUsuario(it: View){
        val email = edit_email.text.toString().trim()
        val senha = edit_senha.text.toString().trim()

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful){
                    salvarDadosUsuario()

                    // Como vamos mudar de tela, o Snackbar pode desaparecer antes do usuário ler.
                    // O Toast é uma boa alternativa aqui!
                    Toast.makeText(this, "Cadastro realizado com sucesso", Toast.LENGTH_LONG).show()

                    // Redirecionando para o login após cadastrar com sucesso
                    val intent = Intent(this, FormLogin::class.java)
                    startActivity(intent)
                    finish() // Fecha a tela de cadastro

                } else {
                    val mensagemErro = "Usuário Existente"
                    val snackbar = Snackbar.make(it, mensagemErro, Snackbar.LENGTH_LONG)
                    snackbar.show()
                }
            }
    }

    fun salvarDadosUsuario() {
        val db = FirebaseFirestore.getInstance()
        val nome = edit_nome.text.toString().trim()
        val usuarioID = FirebaseAuth.getInstance().currentUser?.uid
        val email = FirebaseAuth.getInstance().currentUser?.email
        if (usuarioID != null && email != null) {
            val usuarios = hashMapOf(
                "nome" to nome,
                "email" to email,
                "uid" to usuarioID
            )
            db.collection("Usuarios")
                .document(usuarioID)
                .set(usuarios)
                .addOnSuccessListener {
                    println("Documento salvo com ID: $usuarioID")
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao salvar perfil: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            println("Erro na autenticação")
        }
    }
}