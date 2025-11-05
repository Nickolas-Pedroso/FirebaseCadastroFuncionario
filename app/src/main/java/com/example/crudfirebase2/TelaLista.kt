package com.example.crudfirebase2

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class TelaLista : AppCompatActivity() {

    private val db = Firebase.firestore
    private val nomes = mutableListOf<String>()
    private val ids = mutableListOf<String>()
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_lista)

        val listView = findViewById<ListView>(R.id.listViewFuncionarios)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nomes)
        listView.adapter = adapter
        carregarNomes()
        listView.setOnItemClickListener { _, _, pos, _ ->
            confirmarExclusao(pos)
            true
        }
    }
    private fun carregarNomes(){
        //Lê todos os documentos da coleção "funcionarios"
        db.collection("funcionarios")
            .get()
            .addOnSuccessListener { result ->
                for (doc in result) {
                    doc.getString("nome")?.let { nomes.add(it) }
                }
                adapter.notifyDataSetChanged()
                if (nomes.isEmpty()) {
                    Toast.makeText(this, "Nenhum funcionário cadastrado", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Erro ao ler os funcionários", Toast.LENGTH_SHORT).show()
            }
    }

    private fun confirmarExclusao(pos: Int){
        val nome = nomes[pos]
        AlertDialog.Builder(this)
            .setTitle("Excluir")
            .setMessage("Deseja excluir o funcionário \"$nome\"?")
            .setPositiveButton("Sim") { _, _ -> excluir(pos) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun excluir(pos: Int) {
        val isDoc = ids[pos]
        db.collection("funcionarios").document(isDoc).delete()
            .addOnSuccessListener {
                nomes.removeAt(pos); ids.removeAt(pos)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Funcionário excluído com sucesso", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao excluir o funcionário", Toast.LENGTH_SHORT).show()
            }
    }
}