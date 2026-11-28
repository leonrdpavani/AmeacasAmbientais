package br.feevale.ameaasambientais

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast

class AdicionarActivity : Activity() {
    private val codigoCamera = 1
    private lateinit var imgFoto: ImageView
    private var foto: Bitmap? = null

    // Seta de voltar da barra do topo: volta para a tela inicial sem salvar
    override fun onNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_adicionar)
        ajustarBarraNavegacao(findViewById(R.id.raiz))
        actionBar?.setDisplayHomeAsUpEnabled(true)

        val edtEndereco = findViewById<EditText>(R.id.edtEndereco)
        val edtData = findViewById<EditText>(R.id.edtData)
        val edtDescricao = findViewById<EditText>(R.id.edtDescricao)
        imgFoto = findViewById(R.id.imgFoto)
        imgFoto.clipToOutline = true   // recorta a foto com os cantos arredondados do fundo

        // Mantém a foto se a tela for recriada (ex.: ao girar o aparelho)
        @Suppress("DEPRECATION")
        savedInstanceState?.getParcelable<Bitmap>("foto")?.let { mostrarFoto(it) }

        findViewById<Button>(R.id.btnTirarFoto).setOnClickListener {
            try {
                startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), codigoCamera)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Nenhum app de câmera encontrado", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAdicionar).setOnClickListener {
            val endereco = edtEndereco.text.toString().trim()
            val data = edtData.text.toString().trim()
            val descricao = edtDescricao.text.toString().trim()

            if (endereco.isEmpty() || data.isEmpty() || descricao.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imagem = foto?.let { BancoFirebase.imagemParaTexto(it) } ?: ""
            BancoFirebase.inserir(Ameaca(endereco = endereco, data = data, descricao = descricao, imagem = imagem))
            Toast.makeText(this, "Ameaça adicionada", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // A câmera devolve uma miniatura da foto, que é exibida no ImageView
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == codigoCamera && resultCode == RESULT_OK) {
            @Suppress("DEPRECATION")
            (data?.extras?.get("data") as? Bitmap)?.let { mostrarFoto(it) }
        }
    }

    // Troca o ícone da câmera pela foto tirada
    private fun mostrarFoto(bitmap: Bitmap) {
        foto = bitmap
        imgFoto.scaleType = ImageView.ScaleType.CENTER_CROP
        imgFoto.setImageBitmap(bitmap)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        foto?.let { outState.putParcelable("foto", it) }
    }
}
