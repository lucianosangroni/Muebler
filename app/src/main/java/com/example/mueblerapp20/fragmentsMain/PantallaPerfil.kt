package com.example.mueblerapp20.fragmentsMain

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.*
import android.view.View.VISIBLE
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.appcompat.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mueblerapp20.LoginActivity
import com.example.mueblerapp20.PublishActivity
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.MuebleFavoritoListAdapter
import com.example.mueblerapp20.adapters.MuebleListAdapter
import com.example.mueblerapp20.classes.Mueble
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.android.synthetic.main.fragment_pantalla_perfil.*
import org.w3c.dom.Text

class PantallaPerfil : Fragment() {

    private lateinit var v : View

    private var userPref : String = ""
    private var permiso : String = ""
    private var perfil_de_vendedor : Boolean = false
    private var usuario_vendedor : String = ""

    private lateinit var recVenta: RecyclerView


    private var mueblesventa : MutableList <Mueble> = ArrayList()

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var muebleListAdapter : MuebleListAdapter

    private lateinit var img_foto_de_perfil: ImageView
    private lateinit var tv_nombre: TextView
    private lateinit var tv_descripcion: TextView
    private lateinit var divider: View
    private lateinit var tv_articulos: TextView

    private lateinit var tv_invitado: TextView

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_perfil, container, false)

        img_foto_de_perfil = v.findViewById(R.id.img_foto_de_perfil)
        tv_nombre = v.findViewById(R.id.tv_nombre)
        tv_descripcion = v.findViewById(R.id.tv_descripcion)
        divider = v.findViewById(R.id.divider)
        tv_articulos = v.findViewById(R.id.tv_articulos)
        recVenta = v.findViewById(R.id.rec_venta)

        tv_invitado = v.findViewById(R.id.tv_invitado)

        auth = FirebaseAuth.getInstance()

        val toolbar = v.findViewById<Toolbar>(R.id.toolbar)
        (activity as AppCompatActivity?)!!.setSupportActionBar(toolbar)
        setHasOptionsMenu(true)

        return v
    }

    override fun onStart() {
        super.onStart()

        mueblesventa.clear()

        Glide
            .with(this)
            .load("https://firebasestorage.googleapis.com/v0/b/muebler-app.appspot.com/o/Foto%20de%20perfil%20predeterminada.png?alt=media&token=3e270f5d-a696-4d47-a9e7-c03ef6c982e1")
            .centerInside()
            .into(img_foto_de_perfil)

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
        userPref = sharedPref.getString("USERID", "default")!!
        permiso = sharedPref.getString("Permiso", "default")!!
        perfil_de_vendedor = sharedPref.getBoolean("PerfilDeVendedor",false)

        if (perfil_de_vendedor) {
            usuario_vendedor = sharedPref.getString("Usuario_vendedor", "default")!!

            var docRefMail = db.collection("usuarios")
            docRefMail.whereEqualTo("email", usuario_vendedor).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var usuarioDataSnapshot = dataSnapshot.documents
                        var usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                        Glide
                            .with(this)
                            .load(usuario.foto)
                            .centerInside()
                            .into(img_foto_de_perfil)

                        tv_nombre.text = usuario.nombre
                        tv_descripcion.text = usuario.descripcion
                        divider.visibility = VISIBLE
                        tv_articulos.text = "Articulos del vendedor que podrían interesarte:"

                        for (muebleventa in usuario.venta) {
                            var docRef = db.collection("muebles").document(muebleventa)
                            docRef.get()
                                .addOnSuccessListener { dataSnapshot ->
                                    if (dataSnapshot != null) {
                                        val mueble_venta = dataSnapshot.toObject<Mueble>()
                                        if (mueble_venta != null) {
                                            mueblesventa.add(mueble_venta)
                                        }
                                        recVenta.setHasFixedSize(true)

                                        linearLayoutManager = LinearLayoutManager(context)
                                        linearLayoutManager.orientation =
                                            LinearLayoutManager.HORIZONTAL
                                        recVenta.layoutManager = linearLayoutManager

                                        muebleListAdapter = MuebleListAdapter(
                                            mueblesventa,
                                            requireContext()
                                        ) { position -> onItemClick(position) }

                                        recVenta.adapter = muebleListAdapter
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
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
            val editor = sharedPref.edit()
            editor.putBoolean("PerfilDeVendedor", false)
            editor.apply()
        }
        else {
            if (permiso == "Usuario") {
                var docRefMail = db.collection("usuarios")
                docRefMail.whereEqualTo("email", userPref).get()
                    .addOnSuccessListener { dataSnapshot ->
                        if (dataSnapshot != null) {
                            var usuarioDataSnapshot = dataSnapshot.documents
                            var usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                            Glide
                                .with(this)
                                .load(usuario.foto)
                                .centerInside()
                                .into(img_foto_de_perfil)

                            tv_nombre.text = usuario.nombre
                            tv_descripcion.text = usuario.descripcion
                            divider.visibility = VISIBLE
                            tv_articulos.text = "Articulos del vendedor que podrían interesarte:"

                            for (muebleventa in usuario.venta) {
                                var docRef = db.collection("muebles").document(muebleventa)
                                docRef.get()
                                    .addOnSuccessListener { dataSnapshot ->
                                        if (dataSnapshot != null) {
                                            val mueble_venta = dataSnapshot.toObject<Mueble>()
                                            if (mueble_venta != null) {
                                                mueblesventa.add(mueble_venta)
                                            }
                                            recVenta.setHasFixedSize(true)

                                            linearLayoutManager = LinearLayoutManager(context)
                                            linearLayoutManager.orientation =
                                                LinearLayoutManager.HORIZONTAL
                                            recVenta.layoutManager = linearLayoutManager

                                            muebleListAdapter = MuebleListAdapter(
                                                mueblesventa,
                                                requireContext()
                                            ) { position -> onItemClick(position) }

                                            recVenta.adapter = muebleListAdapter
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
            else {
                tv_invitado.text = "Inicie sesión para poder realizar mas funciones"
            }
        }
    }

        override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
            inflater.inflate(R.menu.perfil_toolbar, menu)
            super.onCreateOptionsMenu(menu, inflater)
        }

        override fun onOptionsItemSelected(item: MenuItem): Boolean {

            when (item.itemId) {

                R.id.action_edit -> {
                    if (permiso == "Usuario") {
                        val toScreenEditarPerfil = PantallaPerfilDirections.actionPantallaPerfilToPantallaEditarPerfil()
                        v.findNavController().navigate(toScreenEditarPerfil)
                    } else {
                        Snackbar.make(v, "Debe iniciar sesion", Snackbar.LENGTH_SHORT).setDuration(700).show()
                    }
                }

                R.id.action_add -> {
                    if (permiso == "Usuario") {
                        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
                        val editor = sharedPref.edit()
                        editor.putBoolean("ArticuloDelVendedor", false)
                        editor.apply()

                        val toPublish = Intent(this.activity, PublishActivity::class.java)
                        startActivity(toPublish)
                    } else {
                        Snackbar.make(v, "Debe iniciar sesion", Snackbar.LENGTH_SHORT).setDuration(700).show()
                    }
                }

                R.id.action_logout -> {
                    auth.signOut()

                    val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.clear()
                    editor.apply()

                    val toLogin = Intent(this.activity, LoginActivity::class.java)
                    startActivity(toLogin)
                }

                R.id.action_mis_articulos -> {
                    if (permiso == "Usuario") {
                        val toScreenMisArticulos = PantallaPerfilDirections.actionPantallaPerfilToPantallaMisArticulos()
                        v.findNavController().navigate(toScreenMisArticulos)
                    } else {
                        Snackbar.make(v, "Debe iniciar sesion", Snackbar.LENGTH_SHORT).setDuration(700).show()
                    }
                }
            }
            return super.onOptionsItemSelected(item)
        }

        fun onItemClick(position: Int) {
            val toScreenMueble = PantallaPerfilDirections.actionPantallaPerfilToPantallaMueble(mueblesventa[position].id)
            v.findNavController().navigate(toScreenMueble)
        }
}