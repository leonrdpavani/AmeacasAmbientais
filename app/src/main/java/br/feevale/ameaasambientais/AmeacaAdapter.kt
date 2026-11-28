package br.feevale.ameaasambientais

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

// Adaptador que mostra cada ameaça (endereço, data e foto) como uma linha do ListView
class AmeacaAdapter(private val context: Context, private val ameacas: List<Ameaca>) : BaseAdapter() {

    override fun getCount(): Int = ameacas.size

    override fun getItem(position: Int): Ameaca = ameacas[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_ameaca, parent, false)
        val ameaca = ameacas[position]
        view.findViewById<TextView>(R.id.txtEndereco).text = ameaca.endereco
        view.findViewById<TextView>(R.id.txtData).text = ameaca.data

        val imgFoto = view.findViewById<ImageView>(R.id.imgFoto)
        imgFoto.clipToOutline = true   // recorta a foto com os cantos arredondados do fundo
        val foto = BancoFirebase.textoParaImagem(ameaca.imagem)
        imgFoto.setImageBitmap(foto)
        imgFoto.visibility = if (foto == null) View.GONE else View.VISIBLE
        return view
    }
}
