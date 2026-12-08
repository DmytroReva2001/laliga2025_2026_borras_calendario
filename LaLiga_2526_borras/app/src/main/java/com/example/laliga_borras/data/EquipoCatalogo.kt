package com.example.laliga_borras.data

data class EquipoCatalogo(
    val nombre: String,
    val logo: Int
)

data class CatalogoEquipos(
    val principales: List<EquipoCatalogo>,
    val extra: List<EquipoCatalogo>,
    val bonus: List<EquipoCatalogo>
)
