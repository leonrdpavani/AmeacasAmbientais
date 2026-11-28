package br.feevale.ameaasambientais

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.ValueEventListener

class MainActivity : Activity() {
    private lateinit var lvAmeacas: ListView
    private lateinit var listener: ValueEventListener
    private var ameacas: List<Ameaca> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ajustarBarraNavegacao(findViewById(R.id.raiz))

        lvAmeacas = findViewById(R.id.lvAmeacas)
        lvAmeacas.emptyView = findViewById(R.id.txtVazio)

        findViewById<Button>(R.id.btnNovaAmeaca).setOnClickListener {
            startActivity(Intent(this, AdicionarActivity::class.java))
        }

        // Clique curto: abre a ameaça selecionada para edição (só os dados textuais)
        lvAmeacas.setOnItemClickListener { _, _, posicao, _ ->
            val ameaca = ameacas[posicao]
            val intent = Intent(this, EditarActivity::class.java)
            intent.putExtra("id", ameaca.id)
            intent.putExtra("endereco", ameaca.endereco)
            intent.putExtra("data", ameaca.data)
            intent.putExtra("descricao", ameaca.descricao)
            startActivity(intent)
        }

        // Clique longo: exclui a ameaça selecionada e continua na tela inicial
        lvAmeacas.setOnItemLongClickListener { _, _, posicao, _ ->
            BancoFirebase.excluir(ameacas[posicao].id)
            Toast.makeText(this, "Ameaça excluída", Toast.LENGTH_SHORT).show()
            true
        }

        // A lista é atualizada automaticamente sempre que algo muda no Firebase
        listener = BancoFirebase.observar { lista ->
            ameacas = lista
            lvAmeacas.adapter = AmeacaAdapter(this, lista)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        BancoFirebase.pararDeObservar(listener)
    }
}

// No Android 15+ o app ocupa a tela inteira: evita que a barra de status, a barra do título,
// a barra de navegação e o teclado cubram o conteúdo
fun ajustarBarraNavegacao(raiz: View) {
    val paddingSuperior = raiz.paddingTop
    val paddingInferior = raiz.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
        v.setPadding(v.paddingLeft, paddingSuperior + barras.top, v.paddingRight, paddingInferior + barras.bottom)
        insets
    }
}
