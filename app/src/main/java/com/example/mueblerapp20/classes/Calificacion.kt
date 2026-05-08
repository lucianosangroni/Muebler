package com.example.mueblerapp20.classes

import android.os.Parcel
import android.os.Parcelable

class Calificacion(
    codigo: String?,

    mail: String?,

    calificacion: Float

) : Parcelable {
    var codigo: String

    var mail: String

    var calificacion: Float

    init {
        this.codigo = codigo!!
        this.mail = mail!!
        this.calificacion = calificacion
    }

    constructor(source: Parcel) : this(
        source.readString(),
        source.readString(),
        source.readFloat()
    )

    constructor() : this ("", "", 0f)

    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) = with(dest) {
        writeString(codigo)
        writeString(mail)
        writeFloat(calificacion)
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Guest> = object : Parcelable.Creator<Guest> {
            override fun createFromParcel(source: Parcel): Guest = Guest(source)
            override fun newArray(size: Int): Array<Guest?> = arrayOfNulls(size)
        }
    }
}