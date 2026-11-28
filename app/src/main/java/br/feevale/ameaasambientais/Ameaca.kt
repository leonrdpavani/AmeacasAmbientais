package br.feevale.ameaasambientais

import com.google.firebase.database.Exclude

// Representa uma ameaça ambiental (um registro do nó "ameacas" no Firebase).
// Os valores padrão e o "var" são exigidos pelo Firebase para montar o objeto a partir do banco.
data class Ameaca(
    @get:Exclude var id: String = "",   // chave gerada pelo Firebase (não é gravada como campo)
    var endereco: String = "",
    var data: String = "",
    var descricao: String = "",
    var imagem: String = ""             // foto em Base64 (vazio quando não há foto)
)
