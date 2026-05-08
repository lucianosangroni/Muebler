package com.example.mueblerapp20.classes

import android.os.Parcel
import android.os.Parcelable
import java.util.ArrayList

class Usuario(
    foto: String?,
    nombre: String?,
    descripcion: String?,
    email: String?,
    numeroTelefonico: Long,
    venta: MutableList<String>,
    carrito: MutableList<String>,
    favoritos: MutableList<String>) :

    Parcelable {

    var foto: String

    var nombre: String

    var descripcion: String

    var email: String

    var numeroTelefonico: Long

    var venta: MutableList<String>

    var carrito: MutableList<String>

    var favoritos: MutableList<String>

    init {
        this.foto = foto!!
        this.nombre = nombre!!
        this.descripcion = descripcion!!
        this.email = email!!
        this.numeroTelefonico = numeroTelefonico
        this.venta = venta!!
        this.carrito = carrito!!
        this.favoritos = favoritos!!
    }

    constructor(source: Parcel) : this(
        source.readString(),
        source.readString(),
        source.readString(),
        source.readString(),
        source.readLong(),
        source.createStringArrayList()!!,
        source.createStringArrayList()!!,
        source.createStringArrayList()!!
    )

    constructor() : this ("","","","",0, ArrayList<String>(),ArrayList<String>(),ArrayList<String>())

    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) = with(dest) {
        writeString(foto)
        writeString(nombre)
        writeString(descripcion)
        writeString(email)
        writeLong(numeroTelefonico)
        writeStringList(venta)
        writeStringList(carrito)
        writeStringList(favoritos)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Usuario> = object : Parcelable.Creator<Usuario> {
            override fun createFromParcel(source: Parcel): Usuario = Usuario(source)
            override fun newArray(size: Int): Array<Usuario?> = arrayOfNulls(size)
        }
    }
}