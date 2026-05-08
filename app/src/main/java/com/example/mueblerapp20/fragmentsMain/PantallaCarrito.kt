package com.example.mueblerapp20.fragmentsMain

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.MuebleFavoritoListAdapter
import com.example.mueblerapp20.classes.Guest
import com.example.mueblerapp20.classes.Mueble
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import org.w3c.dom.Text

class PantallaCarrito : Fragment() {

    private lateinit var v : View

    private var userPref : String = ""
    private var permiso : String = ""

    private lateinit var usuario : Usuario
    private lateinit var guest : Guest

    private lateinit var recCarrito : RecyclerView

    private var mueblescarrito : MutableList <Mueble> = ArrayList()

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var muebleFavoritoListAdapter : MuebleFavoritoListAdapter

    private lateinit var tv_mueble1: TextView
    private lateinit var tv_mueble2: TextView
    private lateinit var tv_mueble3: TextView
    private lateinit var tv_subtotal: TextView
    private lateinit var tv_total: TextView
    private lateinit var tv_envio: TextView
    private lateinit var precio_subtotal: TextView
    private lateinit var precio_envio: TextView
    private lateinit var precio_total: TextView

    private lateinit var tv_sin_carrito: TextView
    private var sin_carrito: Boolean = false

    private var subtotal: Double = 0.00
    private var envio: Double = 0.00

    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_carrito, container, false)

        tv_mueble1 = v.findViewById(R.id.tv_mueble1)
        tv_mueble2 = v.findViewById(R.id.tv_mueble2)
        tv_mueble3 = v.findViewById(R.id.tv_mueble3)
        tv_subtotal = v.findViewById(R.id.tv_subtotal)
        tv_total = v.findViewById(R.id.tv_total)
        tv_envio = v.findViewById(R.id.tv_envio)
        precio_subtotal = v.findViewById(R.id.precio_subtotal)
        precio_envio = v.findViewById(R.id.precio_envio)
        precio_total = v.findViewById(R.id.precio_total)
        recCarrito = v.findViewById(R.id.rec_carrito)

        tv_sin_carrito = v.findViewById(R.id.tv_sin_carrito)

        return v
    }

    @SuppressLint("SetTextI18n")
    override fun onStart() {
        super.onStart()

        mueblescarrito.clear()

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
        userPref = sharedPref.getString("USERID","default")!!
        permiso = sharedPref.getString("Permiso","default")!!

        if (permiso == "Usuario") {
            val docRefMail = db.collection("usuarios")
            docRefMail.whereEqualTo("email", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        val usuarioDataSnapshot = dataSnapshot.documents
                        usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                        if (usuario.carrito.isEmpty())
                        {
                            tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                        }
                        else {
                            for (mueblecarrito in usuario.carrito)
                            {
                                var docRef = db.collection("muebles").document(mueblecarrito)
                                docRef.get().addOnSuccessListener { dataSnapshot ->
                                    if (dataSnapshot != null) {
                                        val mueble_carrito = dataSnapshot.toObject<Mueble>()
                                        if (mueble_carrito != null) {
                                            mueblescarrito.add(mueble_carrito)
                                        }
                                        recCarrito.setHasFixedSize(true)

                                        linearLayoutManager = LinearLayoutManager(context)
                                        recCarrito.layoutManager = linearLayoutManager

                                        muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblescarrito, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

                                        recCarrito.adapter = muebleFavoritoListAdapter

                                        when (mueblescarrito.size) {
                                            0 -> {
                                                tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                                                tv_mueble1.text = ""
                                                tv_mueble2.text = ""
                                                tv_mueble3.text = ""
                                            }
                                            1 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = ""
                                                tv_mueble3.text = ""
                                            }
                                            2 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = ""
                                            }
                                            3 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = mueblescarrito[2].nombre + " $" + mueblescarrito[2].precio.toString()
                                            }
                                            else -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = (mueblescarrito.size-2).toString() + " muebles más"
                                            }
                                        }

                                        tv_subtotal.text = "Subtotal"
                                        tv_total.text = "Monto total"
                                        tv_envio.text = "Costo de envio"

                                        subtotal = 0.00
                                        envio = 0.00
                                        for (mueble in mueblescarrito)
                                        {
                                            subtotal += mueble.precio
                                            envio += mueble.costoDeEnvio
                                        }
                                        precio_subtotal.text = "$$subtotal"
                                        precio_envio.text = "$$envio"
                                        precio_total.text = "$" + (subtotal+envio).toString()

                                    } else {
                                        Log.d("Test", "No such document")
                                    }
                                }
                                    .addOnFailureListener { exception ->
                                        Log.d("Test", "get failed with ", exception)
                                    }
                            }
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
        }

        if (permiso == "Invitado"){
            var docRefMail = db.collection("guest")
            docRefMail.whereEqualTo("idguest", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var guestDataSnapshot = dataSnapshot.documents
                        guest = guestDataSnapshot[0].toObject<Guest>()!!

                        if (guest.carrito.isEmpty())
                        {
                            tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                        }
                        else {
                            for (mueblecarrito in guest.carrito)
                            {
                                var docRef = db.collection("muebles").document(mueblecarrito)
                                docRef.get().addOnSuccessListener { dataSnapshot ->
                                    if (dataSnapshot != null) {
                                        val mueble_carrito = dataSnapshot.toObject<Mueble>()
                                        if (mueble_carrito != null) {
                                            mueblescarrito.add(mueble_carrito)
                                        }
                                        recCarrito.setHasFixedSize(true)

                                        linearLayoutManager = LinearLayoutManager(context)
                                        recCarrito.layoutManager = linearLayoutManager

                                        muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblescarrito, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

                                        recCarrito.adapter = muebleFavoritoListAdapter

                                        when (mueblescarrito.size) {
                                            0 -> {
                                                tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                                                tv_mueble1.text = ""
                                                tv_mueble2.text = ""
                                                tv_mueble3.text = ""
                                            }
                                            1 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = ""
                                                tv_mueble3.text = ""
                                            }
                                            2 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = ""
                                            }
                                            3 -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = mueblescarrito[2].nombre + " $" + mueblescarrito[2].precio.toString()
                                            }
                                            else -> {
                                                tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                                                tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                                                tv_mueble3.text = (mueblescarrito.size-2).toString() + " muebles más"
                                            }
                                        }

                                        tv_subtotal.text = "Subtotal"
                                        tv_total.text = "Monto total"
                                        tv_envio.text = "Costo de envio"

                                        subtotal = 0.00
                                        envio = 0.00
                                        for (mueble in mueblescarrito)
                                        {
                                            subtotal += mueble.precio
                                            envio += mueble.costoDeEnvio
                                        }
                                        precio_subtotal.text = "$$subtotal"
                                        precio_envio.text = "$$envio"
                                        precio_total.text = "$" + (subtotal+envio).toString()

                                    } else {
                                        Log.d("Test", "No such document")
                                    }
                                }
                                    .addOnFailureListener { exception ->
                                        Log.d("Test", "get failed with ", exception)
                                    }
                            }
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
        }
    }

    fun onItemClick ( position : Int ) {
        val toScreenMueble = PantallaCarritoDirections.actionPantallaCarritoToPantallaMueble(mueblescarrito[position].id)
        v.findNavController().navigate(toScreenMueble)
    }

    fun onButtonClick ( position: Int) {
        if (permiso == "Usuario") {
            usuario.carrito.remove(mueblescarrito[position].id)
            db.collection("usuarios").document(usuario.email).set(usuario)
            Snackbar.make(v,"Se elimino del carrito", Snackbar.LENGTH_SHORT).show()

            mueblescarrito.remove(mueblescarrito[position])

            recCarrito.setHasFixedSize(true)

            linearLayoutManager = LinearLayoutManager(context)
            recCarrito.layoutManager = linearLayoutManager

            muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblescarrito, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

            recCarrito.adapter = muebleFavoritoListAdapter

            when (mueblescarrito.size) {
                0 -> {
                    tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                    tv_mueble1.text = ""
                    tv_mueble2.text = ""
                    tv_mueble3.text = ""
                    tv_subtotal.text = ""
                    tv_total.text = ""
                    tv_envio.text = ""
                    precio_envio.text = ""
                    precio_subtotal.text = ""
                    precio_total.text = ""
                    sin_carrito = true
                }
                1 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = ""
                    tv_mueble3.text = ""
                }
                2 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = ""
                }
                3 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = mueblescarrito[2].nombre + " $" + mueblescarrito[2].precio.toString()
                }
                else -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = (mueblescarrito.size-2).toString() + " muebles más"
                }
            }

            if (!sin_carrito) {
                subtotal = 0.00
                envio = 0.00
                for (mueble in mueblescarrito)
                {
                    subtotal += mueble.precio
                    envio += mueble.costoDeEnvio
                }
                precio_subtotal.text = "$$subtotal"
                precio_envio.text = "$$envio"
                precio_total.text = "$" + (subtotal+envio).toString()
            }
        }
        if (permiso == "Invitado") {
            guest.carrito.remove(mueblescarrito[position].id)
            db.collection("guest").document(guest.idguest).set(guest)
            Snackbar.make(v,"Se elimino del carrito", Snackbar.LENGTH_SHORT).setDuration(600).show()

            mueblescarrito.remove(mueblescarrito[position])

            recCarrito.setHasFixedSize(true)

            linearLayoutManager = LinearLayoutManager(context)
            recCarrito.layoutManager = linearLayoutManager

            muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblescarrito, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

            recCarrito.adapter = muebleFavoritoListAdapter

            when (mueblescarrito.size) {
                0 -> {
                    tv_sin_carrito.text = "No tienes ningún mueble en el carrito"
                    tv_mueble1.text = ""
                    tv_mueble2.text = ""
                    tv_mueble3.text = ""
                    tv_subtotal.text = ""
                    tv_total.text = ""
                    tv_envio.text = ""
                    precio_envio.text = ""
                    precio_subtotal.text = ""
                    precio_total.text = ""
                    sin_carrito = true
                }
                1 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = ""
                    tv_mueble3.text = ""
                }
                2 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = ""
                }
                3 -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = mueblescarrito[2].nombre + " $" + mueblescarrito[2].precio.toString()
                }
                else -> {
                    tv_mueble1.text = mueblescarrito[0].nombre + " $" + mueblescarrito[0].precio.toString()
                    tv_mueble2.text = mueblescarrito[1].nombre + " $" + mueblescarrito[1].precio.toString()
                    tv_mueble3.text = (mueblescarrito.size-2).toString() + " muebles más"
                }
            }

            if (!sin_carrito) {
                subtotal = 0.00
                envio = 0.00
                for (mueble in mueblescarrito)
                {
                    subtotal += mueble.precio
                    envio += mueble.costoDeEnvio
                }
                precio_subtotal.text = "$$subtotal"
                precio_envio.text = "$$envio"
                precio_total.text = "$" + (subtotal+envio).toString()
            }
        }
    }
}