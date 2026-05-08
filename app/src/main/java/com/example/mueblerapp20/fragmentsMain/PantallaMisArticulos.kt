package com.example.mueblerapp20.fragmentsMain

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mueblerapp20.PublishActivity
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.MuebleFavoritoListAdapter
import com.example.mueblerapp20.classes.Mueble
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase

class PantallaMisArticulos : Fragment() {

    lateinit var v: View

    private var userPref : String = ""

    private lateinit var usuario : Usuario

    private lateinit var recMuebles: RecyclerView

    private var muebles: MutableList<Mueble> = ArrayList()

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var muebleFavoritoListAdapter : MuebleFavoritoListAdapter

    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_mis_articulos, container, false)

        recMuebles = v.findViewById(R.id.rec_muebles)

        return v
    }

    override fun onStart() {
        super.onStart()

        muebles.clear()

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        userPref = sharedPref.getString("USERID", "default")!!

        var docRefMail = db.collection("usuarios")
        docRefMail.whereEqualTo("email", userPref).get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    var usuarioDataSnapshot = dataSnapshot.documents
                    usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                    for (muebleventa in usuario.venta) {
                        var docRef = db.collection("muebles").document(muebleventa)
                        docRef.get()
                            .addOnSuccessListener { dataSnapshot ->
                                if (dataSnapshot != null) {
                                    val mueble_venta = dataSnapshot.toObject<Mueble>()
                                    if (mueble_venta != null) {
                                        muebles.add(mueble_venta)
                                    }
                                    recMuebles.setHasFixedSize(true)

                                    linearLayoutManager = LinearLayoutManager(context)
                                    recMuebles.layoutManager = linearLayoutManager

                                    muebleFavoritoListAdapter = MuebleFavoritoListAdapter(
                                        muebles,
                                        requireContext(),
                                        { position ->
                                            onItemClick(
                                                position
                                            )
                                        },
                                        { position -> onButtonClick(position) })

                                    recMuebles.adapter = muebleFavoritoListAdapter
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
            .addOnFailureListener { exception ->
                Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT)
                    .show()
            }
    }

    fun onItemClick(position: Int) {
        val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putBoolean("ArticuloDelVendedor", true)
        editor.putString("MuebleID", muebles[position].id)
        editor.apply()

        val toPublish = Intent(this.activity, PublishActivity::class.java)
        startActivity(toPublish)

        Snackbar.make(v, "Edite su articulo", Snackbar.LENGTH_SHORT).show()
    }

    fun onButtonClick(position: Int) {
        ConfirmDialog(position)
    }

    private fun ConfirmDialog(position: Int) {
        val dialogo: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        dialogo.setTitle("Importante")
        dialogo.setMessage("¿Está seguro de borrar el mueble?")
        dialogo.setPositiveButton("Confirmar") { dialogo, id ->
            BorrarMueble(position)
        }
        dialogo.setNegativeButton("Cancelar") { dialogo, id ->
            Log.d("Test", "Se cancelo el borrado del mueble")
        }
        dialogo.show()
    }

    private fun BorrarMueble(position: Int) {
        db.collection("muebles").document(muebles[position].id).delete()

        usuario.venta.remove(muebles[position].id)
        db.collection("usuarios").document(usuario.email).set(usuario)

        muebles.remove(muebles[position])

        recMuebles.setHasFixedSize(true)

        linearLayoutManager = LinearLayoutManager(context)
        recMuebles.layoutManager = linearLayoutManager

        muebleFavoritoListAdapter = MuebleFavoritoListAdapter(
            muebles,
            requireContext(),
            { position ->
                onItemClick(
                    position
                )
            },
            { position -> onButtonClick(position) })

        recMuebles.adapter = muebleFavoritoListAdapter

        Snackbar.make(v, "Se elimino el mueble", Snackbar.LENGTH_SHORT).setDuration(600).show()
    }
}