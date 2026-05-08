package com.example.mueblerapp20.fragmentsMain


import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.MuebleListAdapter
import com.example.mueblerapp20.classes.Mueble
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import java.util.*
import kotlin.collections.ArrayList

class PantallaInicio : Fragment() {

    private lateinit var v: View

    private lateinit var searchbar: SearchView

    private lateinit var recMuebles: RecyclerView

    private var muebles: MutableList<Mueble> = ArrayList()
    private var mueblesFiltrados: MutableList<Mueble> = ArrayList()

    private lateinit var gridLayoutManager: GridLayoutManager
    private lateinit var muebleListAdapter: MuebleListAdapter

    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        v = inflater.inflate(R.layout.fragment_pantalla_inicio, container, false)

        searchbar = v.findViewById(R.id.searchbar)
        recMuebles = v.findViewById(R.id.rec_muebles)

        return v
    }

    override fun onStart() {
        super.onStart()

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
        val search = sharedPref.getString("Search", "noseenvioningunfiltrodebusqueda")
        if (search != "noseenvioningunfiltrodebusqueda" && search!!.isNotEmpty()) {
            RecyclerFiltrado(search)
            searchbar.setQuery(search, false)
        }
        else {
            RecyclerNoFiltrado()
        }

        searchbar.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val editor = sharedPref.edit()
                editor.putString("Search", searchbar.query.toString())
                editor.apply()

                RecyclerFiltrado(searchbar.query.toString())

                return true
            }
        })
    }

    private fun RecyclerFiltrado(search: String) {
        var docRef = db.collection("muebles")
        docRef.get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    var mueblesDataSnapshot = dataSnapshot.documents

                    muebles.clear()

                    for (snapshot in mueblesDataSnapshot) {
                        snapshot.toObject<Mueble>()?.let { muebles.add(it) }
                    }

                    mueblesFiltrados.clear()

                    for (mueble in muebles) {
                        if (mueble.nombre.toLowerCase(Locale.ROOT).trim().contains(search.toLowerCase(Locale.ROOT))) {
                            mueblesFiltrados.add(mueble)
                        }
                    }
                    fillRecycler(mueblesFiltrados)
                }
                else {
                    Log.d("Test", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("Test", "get failed with ", exception)
            }
    }

    private fun RecyclerNoFiltrado() {
        var docRef = db.collection("muebles")
        docRef.get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    var mueblesDataSnapshot = dataSnapshot.documents

                    muebles.clear()

                    for (snapshot in mueblesDataSnapshot) {
                        snapshot.toObject<Mueble>()?.let { muebles.add(it) }
                    }
                    fillRecycler(muebles)
                }
                else {
                    Log.d("Test", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("Test", "get failed with ", exception)
            }
    }

    private fun fillRecycler(mueblesR: MutableList<Mueble>) {
        recMuebles.setHasFixedSize(true)

        gridLayoutManager = GridLayoutManager(context, 2)
        recMuebles.layoutManager = gridLayoutManager

        muebleListAdapter = MuebleListAdapter(mueblesR, requireContext()) { position -> onItemClick(position) }

        recMuebles.adapter = muebleListAdapter
    }

    private fun onItemClick (position : Int ) {
        val toScreenMueble = PantallaInicioDirections.actionPantallaInicioToPantallaMueble(muebles[position].id)
        v.findNavController().navigate(toScreenMueble)
    }









    /*private fun pantallaBuscar() {
        class PantallaCategorias : Fragment() {

            private lateinit var v : View

            private lateinit var searchbar: android.widget.SearchView

            private val db = Firebase.firestore

            override fun onCreateView(
                inflater: LayoutInflater, container: ViewGroup?,
                savedInstanceState: Bundle?
            ): View? {
                // Inflate the layout for this fragment
                v = inflater.inflate(R.layout.fragment_pantalla_categorias, container, false)

                searchbar = v.findViewById(R.id.searchbar)

                return v
            }

            override fun onStart() {
                super.onStart()

                val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
                val previousSearch = sharedPref.getString("Search", "noseenvioningunfiltrodebusqueda")

                if (previousSearch != "noseenvioningunfiltrodebusqueda") {
                    searchbar.setQuery(previousSearch, false)
                }

                val editor = sharedPref.edit()
                editor.putString("Search", searchbar.query.toString())
                editor.apply()

                searchbar.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        editor.putString("Search", searchbar.query.toString())
                        editor.apply()

                        val toScreenInicio = PantallaCategoriasDirections.actionPantallaCategoriasToPantallaInicio()
                        v.findNavController().navigate(toScreenInicio)

                        return true
                    }

                    override fun onQueryTextChange(newText: String?): Boolean {
                        editor.putString("Search", searchbar.query.toString())
                        editor.apply()

                        return true
                    }
                })

            }
        }
    }*/
}

