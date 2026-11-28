package br.feevale.ameaasambientais

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.io.ByteArrayOutputStream

// Faz as operações na base Firebase (Realtime Database), no nó "ameacas"
object BancoFirebase {
    private val ameacas = FirebaseDatabase.getInstance().getReference("ameacas")

    fun inserir(ameaca: Ameaca) {
        ameacas.push().setValue(ameaca)
    }

    // Atualiza só os dados textuais: a imagem não é editada
    fun atualizar(ameaca: Ameaca) {
        ameacas.child(ameaca.id).updateChildren(
            mapOf("endereco" to ameaca.endereco, "data" to ameaca.data, "descricao" to ameaca.descricao)
        )
    }

    fun excluir(id: String) {
        ameacas.child(id).removeValue()
    }

    // Avisa a tela sempre que a lista muda no Firebase (inclusive alterações de outros usuários)
    fun observar(aoMudar: (List<Ameaca>) -> Unit): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = snapshot.children.mapNotNull { filho ->
                    filho.getValue(Ameaca::class.java)?.apply { id = filho.key ?: "" }
                }
                aoMudar(lista)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        ameacas.addValueEventListener(listener)
        return listener
    }

    fun pararDeObservar(listener: ValueEventListener) {
        ameacas.removeEventListener(listener)
    }

    // A foto é guardada no próprio banco como texto Base64
    fun imagemParaTexto(foto: Bitmap): String {
        val saida = ByteArrayOutputStream()
        foto.compress(Bitmap.CompressFormat.JPEG, 85, saida)
        return Base64.encodeToString(saida.toByteArray(), Base64.DEFAULT)
    }

    fun textoParaImagem(texto: String): Bitmap? {
        if (texto.isEmpty()) return null
        val bytes = Base64.decode(texto, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
}
