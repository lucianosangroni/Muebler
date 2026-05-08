package com.example.mueblerapp20.fragmentsMain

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

class PantallaFavoritos : Fragment() {

    private lateinit var v : View

    private var userPref : String = ""
    private var permiso : String = ""

    private lateinit var usuario : Usuario
    private lateinit var guest : Guest

    private lateinit var tv_sin_muebles: TextView

    private lateinit var recMueblesFavoritos : RecyclerView

    private var mueblesfavoritos : MutableList <Mueble> = ArrayList()

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var muebleFavoritoListAdapter : MuebleFavoritoListAdapter

    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_favoritos, container, false)

        tv_sin_muebles = v.findViewById(R.id.tv_sin_muebles)
        recMueblesFavoritos = v.findViewById(R.id.rec_favoritos)

        return v
    }

    override fun onStart() {
        super.onStart()

        mueblesfavoritos.clear()

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
        userPref = sharedPref.getString("USERID","default")!!
        permiso = sharedPref.getString("Permiso","default")!!

        if(permiso == "Usuario") {
            val docRefMail = db.collection("usuarios")
            docRefMail.whereEqualTo("email", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        val usuarioDataSnapshot = dataSnapshot.documents
                        usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                        if (usuario.favoritos.isEmpty())
                        {
                            tv_sin_muebles.text = "No tienes ningún mueble en favoritos"
                        }

                        for (mueblefavorito in usuario.favoritos) {
                            var docRef = db.collection("muebles").document(mueblefavorito)
                            docRef.get()
                                .addOnSuccessListener { dataSnapshot ->
                                    if (dataSnapshot != null) {
                                        val mueble_favorito = dataSnapshot.toObject<Mueble>()
                                        if (mueble_favorito != null) {
                                            mueblesfavoritos.add(mueble_favorito)
                                        }
                                        recMueblesFavoritos.setHasFixedSize(true)

                                        linearLayoutManager = LinearLayoutManager(context)
                                        recMueblesFavoritos.layoutManager = linearLayoutManager

                                        muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblesfavoritos, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

                                        recMueblesFavoritos.adapter = muebleFavoritoListAdapter


                                    }
                                    else {
                                        Log.d("Test", "No such document")
                                    }
                                }
                                .addOnFailureListener { exception ->
                                    Log.d("Test", "get failed with ", exception)
                                }
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT)
                        .show()
                }
        }

        if (permiso == "Invitado"){
            val docRefMail = db.collection("guest")
            docRefMail.whereEqualTo("idguest", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var guestDataSnapshot = dataSnapshot.documents
                        guest = guestDataSnapshot[0].toObject<Guest>()!!

                        if (guest.favoritos.isEmpty())
                        {
                            tv_sin_muebles.text = "No tienes ningún mueble en favoritos"
                        }

                        for (mueblefavorito in guest.favoritos)
                        {
                            val docRef = db.collection("muebles").document(mueblefavorito)
                            docRef.get().addOnSuccessListener { dataSnapshot ->
                                if (dataSnapshot != null) {
                                    val mueble_favorito = dataSnapshot.toObject<Mueble>()
                                    if (mueble_favorito != null) {
                                        mueblesfavoritos.add(mueble_favorito)
                                    }
                                    recMueblesFavoritos.setHasFixedSize(true)

                                    linearLayoutManager = LinearLayoutManager(context)
                                    recMueblesFavoritos.layoutManager = linearLayoutManager

                                    muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblesfavoritos, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

                                    recMueblesFavoritos.adapter = muebleFavoritoListAdapter
                                }
                                else {
                                    Log.d("Test", "No such document")
                                }
                            }
                                .addOnFailureListener { exception ->
                                    Log.d("Test", "get failed with ", exception)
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
        val toScreenMueble = PantallaFavoritosDirections.actionPantallaFavoritosToPantallaMueble(mueblesfavoritos[position].id)
        v.findNavController().navigate(toScreenMueble)
    }

    fun onButtonClick ( position: Int) {
        if (permiso == "Usuario") {
            usuario.favoritos.remove(mueblesfavoritos[position].id)
            db.collection("usuarios").document(usuario.email).set(usuario)
            Snackbar.make(v,"Se elimino de favoritos", Snackbar.LENGTH_SHORT).setDuration(600).show()

            mueblesfavoritos.remove(mueblesfavoritos[position])

            recMueblesFavoritos.setHasFixedSize(true)

            linearLayoutManager = LinearLayoutManager(context)
            recMueblesFavoritos.layoutManager = linearLayoutManager

            muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblesfavoritos, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

            recMueblesFavoritos.adapter = muebleFavoritoListAdapter

            if (usuario.favoritos.isEmpty())
            {
                tv_sin_muebles.text = "No tienes ningún mueble en favoritos"
            }
        }
        if (permiso == "Invitado") {
            guest.favoritos.remove(mueblesfavoritos[position].id)
            db.collection("guest").document(guest.idguest).set(guest)
            Snackbar.make(v,"Se elimino de favoritos", Snackbar.LENGTH_SHORT).setDuration(600).show()

            mueblesfavoritos.remove(mueblesfavoritos[position])

            recMueblesFavoritos.setHasFixedSize(true)

            linearLayoutManager = LinearLayoutManager(context)
            recMueblesFavoritos.layoutManager = linearLayoutManager

            muebleFavoritoListAdapter = MuebleFavoritoListAdapter(mueblesfavoritos, requireContext(),{position -> onItemClick(position)},{position-> onButtonClick(position)})

            recMueblesFavoritos.adapter = muebleFavoritoListAdapter

            if (guest.favoritos.isEmpty())
            {
                tv_sin_muebles.text = "No tienes ningún mueble en favoritos"
            }
        }
    }
}