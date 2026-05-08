package com.example.mueblerapp20.classes

import android.os.Parcel
import android.os.Parcelable
import java.util.ArrayList

class Mueble(
    id: String?,
    nombre: String?,
    precio: Double,
    descripcion: String?,
    calificacion: Float,
    codigoCalificacion: String?,
    cantidadCalificacion: Int,
    vendedor: String?,
    envio: Boolean,
    costoDeEnvio: Double,
    modelo3d: String?,
    listaDeFotos: MutableList<String>) :

    Parcelable {

    var id : String

    var nombre: String

    var precio: Double

    var descripcion: String

    var calificacion: Float

    var codigoCalificacion: String

    var cantidadCalificacion: Int

    var vendedor: String

    var envio: Boolean

    var costoDeEnvio: Double

    var modelo3d: String

    var listaDeFotos: MutableList<String>

    init {
        this.id = id!!
        this.nombre = nombre!!
        this.precio = precio!!
        this.descripcion = descripcion!!
        this.calificacion = calificacion!!
        this.codigoCalificacion = codigoCalificacion!!
        this.cantidadCalificacion = cantidadCalificacion!!
        this.vendedor = vendedor!!
        this.envio = envio!!
        this.costoDeEnvio = costoDeEnvio!!
        this.modelo3d = modelo3d!!
        this.listaDeFotos = listaDeFotos!!
    }

    constructor(source: Parcel) : this(
        source.readString(),
        source.readString(),
        source.readDouble(),
        source.readString(),
        source.readFloat(),
        source.readString(),
        source.readInt(),
        source.readString(),
        1 == source.readInt(),
        source.readDouble(),
        source.readString(),
        source.createStringArrayList()!!
    )

    constructor() : this("","",0.00,"",0f,"",0,"",false,0.00,"", ArrayList<String>())

    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) = with(dest) {
        writeString(id)
        writeString(nombre)
        writeDouble(precio)
        writeString(descripcion)
        writeFloat(calificacion)
        writeString(codigoCalificacion)
        writeInt(cantidadCalificacion)
        writeString(vendedor)
        writeInt((if (envio) 1 else 0))
        writeDouble(costoDeEnvio)
        writeString(modelo3d)
        writeStringList(listaDeFotos)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Mueble> = object : Parcelable.Creator<Mueble> {
            override fun createFromParcel(source: Parcel): Mueble = Mueble(source)
            override fun newArray(size: Int): Array<Mueble?> = arrayOfNulls(size)
        }
    }
}