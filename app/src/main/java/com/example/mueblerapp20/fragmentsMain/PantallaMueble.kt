package com.example.mueblerapp20.fragmentsMain

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.Button
import android.widget.RatingBar
import android.widget.RatingBar.OnRatingBarChangeListener
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mueblerapp20.R
import com.example.mueblerapp20.VM3DActivity
import com.example.mueblerapp20.adapters.FotosListAdapter
import com.example.mueblerapp20.classes.Calificacion
import com.example.mueblerapp20.classes.Guest
import com.example.mueblerapp20.classes.Mueble
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import java.util.*
import kotlin.collections.ArrayList


class PantallaMueble : Fragment() {

    private lateinit var v : View

    private var userPref : String = ""
    private var permiso : String = ""

    private lateinit var recFotos: RecyclerView

    private var fotos: MutableList<String> = ArrayList()
    private var calificaciones: MutableList<Calificacion> = ArrayList()

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var fotosListAdapter: FotosListAdapter

    private lateinit var txtNombre : TextView
    private lateinit var txtPrecio : TextView
    private lateinit var txtDescripcion : TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var txtCantCalif : TextView
    private lateinit var btn_compra : FloatingActionButton
    private lateinit var btn_addfav : FloatingActionButton
    private lateinit var btn_addcarrito : FloatingActionButton
    private lateinit var btn_perfil_vendedor : FloatingActionButton
    private lateinit var btn_3d : FloatingActionButton

    private lateinit var mueble_seleccionado : String

    private lateinit var mueble : Mueble

    private var yaVoto: Boolean = false
    private var nuevaCalificacion: Calificacion = Calificacion("", "", 0f)

    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_mueble, container, false)

        recFotos = v.findViewById(R.id.rec_fotos)

        txtNombre = v.findViewById(R.id.textNombre)
        txtPrecio = v.findViewById(R.id.textPrecio)
        txtDescripcion = v.findViewById(R.id.textDescripcion)
        ratingBar = v.findViewById(R.id.ratingBar)
        txtCantCalif = v.findViewById(R.id.textCantCalif)
        btn_compra = v.findViewById(R.id.btn_compra)
        btn_addfav = v.findViewById(R.id.btn_addfav)
        btn_addcarrito = v.findViewById(R.id.btn_addcarrito)
        btn_perfil_vendedor = v.findViewById(R.id.btn_perfil_vendedor)
        btn_3d = v.findViewById(R.id.btn_3d)

        return v
    }

    override fun onStart() {
        super.onStart()

        ratingBar.visibility = GONE

        fotos.clear()

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        userPref = sharedPref.getString("USERID", "default")!!
        permiso = sharedPref.getString("Permiso", "default")!!

        if (permiso == "Usuario") {
            var docRefMail = db.collection("usuarios")
            docRefMail.whereEqualTo("email", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var usuarioDataSnapshot = dataSnapshot.documents
                        var usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                        mueble_seleccionado = PantallaMuebleArgs.fromBundle(requireArguments()).idMuebleSeleccionado

                        var docRef = db.collection("muebles")
                        docRef.whereEqualTo("id", mueble_seleccionado).get()
                            .addOnSuccessListener { dataSnapshot ->
                                if (dataSnapshot != null) {
                                    var mueblesDataSnapshot = dataSnapshot.documents

                                    mueble = mueblesDataSnapshot[0].toObject<Mueble>()!!
                                    txtNombre.text = mueble.nombre
                                    txtPrecio.text = mueble.precio.toString()
                                    ratingBar.visibility = VISIBLE
                                    txtCantCalif.text = "votos: ${mueble.cantidadCalificacion}"
                                    txtDescripcion.text = mueble.descripcion
                                    rellenarCalificacion()

                                    for (foto in mueble.listaDeFotos) {
                                        fotos.add(foto)
                                    }

                                    recFotos.setHasFixedSize(true)

                                    linearLayoutManager = LinearLayoutManager(context)
                                    linearLayoutManager.orientation =
                                        androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL
                                    recFotos.layoutManager = linearLayoutManager

                                    fotosListAdapter = FotosListAdapter(fotos, requireContext())

                                    recFotos.adapter = fotosListAdapter

                                    btn_addfav.setOnClickListener() {

                                        if (usuario.favoritos.contains(mueble_seleccionado)) {
                                            usuario.favoritos.remove(mueble_seleccionado)
                                            db.collection("usuarios").document(usuario.email).set(
                                                usuario
                                            )
                                            Snackbar.make(
                                                v,
                                                "Se elimino de favoritos",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                        else {
                                            usuario.favoritos.add(mueble_seleccionado)
                                            db.collection("usuarios").document(usuario.email).set(
                                                usuario
                                            )
                                            Snackbar.make(
                                                v,
                                                "Se añadio a favoritos",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                    }

                                    btn_addcarrito.setOnClickListener() {

                                        if (usuario.carrito.contains(mueble_seleccionado)) {
                                            usuario.carrito.remove(mueble_seleccionado)
                                            db.collection("usuarios").document(usuario.email).set(
                                                usuario
                                            )
                                            Snackbar.make(
                                                v,
                                                "Se elimino del carrito",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                        else {
                                            usuario.carrito.add(mueble_seleccionado)
                                            db.collection("usuarios").document(usuario.email).set(
                                                usuario
                                            )
                                            Snackbar.make(
                                                v,
                                                "Se añadio al carrito",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                    }

                                    btn_3d.setOnClickListener() {
                                        val editor = sharedPref.edit()
                                        editor.putString("Modelo3D",mueble.modelo3d)
                                        editor.apply()

                                        val toVM3D = Intent(this.activity, VM3DActivity::class.java)
                                        startActivity(toVM3D)
                                    }

                                    ratingBar.onRatingBarChangeListener =
                                        OnRatingBarChangeListener { ratingBar, rating, fromUser ->
                                            if (fromUser) {
                                                confirmDialog(rating, usuario.email)
                                            }
                                        }
                                } else {
                                    Log.d("Test", "No such document")
                                }
                            }
                            .addOnFailureListener { exception ->
                                Log.d("Test", "get failed with ", exception)
                            }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
        }
        else if (permiso == "Invitado") {
            var docRefMail = db.collection("guest")
            docRefMail.whereEqualTo("idguest", userPref).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var guestDataSnapshot = dataSnapshot.documents
                        var guest = guestDataSnapshot[0].toObject<Guest>()!!

                        mueble_seleccionado = PantallaMuebleArgs.fromBundle(requireArguments()).idMuebleSeleccionado

                        var docRef = db.collection("muebles")
                        docRef.whereEqualTo("id", mueble_seleccionado).get()
                            .addOnSuccessListener { dataSnapshot ->
                                if (dataSnapshot != null) {
                                    var mueblesDataSnapshot = dataSnapshot.documents

                                    mueble = mueblesDataSnapshot[0].toObject<Mueble>()!!
                                    txtNombre.text = mueble.nombre
                                    txtPrecio.text = mueble.precio.toString()
                                    ratingBar.visibility = VISIBLE
                                    txtCantCalif.text = "votos: ${mueble.cantidadCalificacion}"
                                    txtDescripcion.text = mueble.descripcion
                                    rellenarCalificacion()

                                    for (foto in mueble.listaDeFotos) {
                                        fotos.add(foto)
                                    }

                                    recFotos.setHasFixedSize(true)

                                    linearLayoutManager = LinearLayoutManager(context)
                                    linearLayoutManager.orientation =
                                        androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL
                                    recFotos.layoutManager = linearLayoutManager

                                    fotosListAdapter = FotosListAdapter(fotos, requireContext())

                                    recFotos.adapter = fotosListAdapter

                                    btn_addfav.setOnClickListener() {

                                        if (guest.favoritos.contains(mueble_seleccionado)) {
                                            guest.favoritos.remove(mueble_seleccionado)
                                            db.collection("guest").document(guest.idguest).set(guest)
                                            Snackbar.make(
                                                v,
                                                "Se elimino de favoritos",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                        else {
                                            guest.favoritos.add(mueble_seleccionado)
                                            db.collection("guest").document(guest.idguest).set(guest)
                                            Snackbar.make(
                                                v,
                                                "Se añadio a favoritos",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                    }

                                    btn_addcarrito.setOnClickListener() {

                                        if (guest.carrito.contains(mueble_seleccionado)) {
                                            guest.carrito.remove(mueble_seleccionado)
                                            db.collection("guest").document(guest.idguest).set(guest)
                                            Snackbar.make(
                                                v,
                                                "Se elimino del carrito",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                        else {
                                            guest.carrito.add(mueble_seleccionado)
                                            db.collection("guest").document(guest.idguest).set(guest)
                                            Snackbar.make(
                                                v,
                                                "Se añadio al carrito",
                                                Snackbar.LENGTH_SHORT
                                            ).setDuration(600).show()
                                        }
                                    }

                                    btn_3d.setOnClickListener() {
                                        val editor = sharedPref.edit()
                                        editor.putString("Modelo3D",mueble.modelo3d)
                                        editor.apply()

                                        val toVM3D = Intent(this.activity, VM3DActivity::class.java)
                                        startActivity(toVM3D)
                                    }
                                } else {
                                    Log.d("Test", "No such document")
                                }
                            }
                            .addOnFailureListener { exception ->
                                Log.d("Test", "get failed with ", exception)
                            }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
        }

        btn_perfil_vendedor.setOnClickListener(){

            var docRef = db.collection("muebles")
            docRef.whereEqualTo("id", mueble_seleccionado).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var mueblesDataSnapshot = dataSnapshot.documents
                        mueble = mueblesDataSnapshot[0].toObject<Mueble>()!!

                        var vendedor = mueble.vendedor
                        val editor = sharedPref.edit()
                        editor.putBoolean("PerfilDeVendedor", true)
                        editor.putString("Usuario_vendedor", vendedor)
                        editor.apply()

                        val toScreenPerfil = PantallaMuebleDirections.actionPantallaMuebleToPantallaPerfil()
                        v.findNavController().navigate(toScreenPerfil)
                    }
                    else {
                        Log.d("Test", "No such document")
                    }
                }
                .addOnFailureListener { exception ->
                    Log.d("Test", "get failed with ", exception)
                }
        }

        btn_compra.setOnClickListener {
            var docRef = db.collection("usuarios")
            docRef.whereEqualTo("email", mueble.vendedor).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        var usuariosDataSnapshot = dataSnapshot.documents
                        val vendedor = usuariosDataSnapshot[0].toObject<Usuario>()!!

                        confirmDialogWasap(vendedor.numeroTelefonico.toString())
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

    private fun confirmDialog(rating: Float, usuarioMail: String) {
        val dialogo: AlertDialog.Builder = AlertDialog.Builder(requireContext())

        dialogo.setTitle("Importante")
        dialogo.setMessage("¿Está seguro de cambiar la calificacion del mueble?")
        dialogo.setPositiveButton("Confirmar") { dialogo, id ->
            Calificar(rating, usuarioMail)
        }
        dialogo.setNegativeButton("Cancelar") { dialogo, id ->
            Log.d("Test", "Se cancelo el cambio de calificacion")
        }
        dialogo.show()
    }

    private fun Calificar(rating: Float, usuarioMail: String) {
        var docRef = db.collection("calificaciones")
        docRef.whereEqualTo("codigo", mueble.codigoCalificacion).get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    var calificacionesDataSnapshot = dataSnapshot.documents

                    if (calificaciones.isNotEmpty()) {
                        for (calificacion in calificaciones) {
                            calificaciones.remove(calificacion)
                        }
                    }

                    for (snapshot in calificacionesDataSnapshot) {
                        calificaciones.add(snapshot.toObject<Calificacion>()!!)
                    }
                    
                    for (calificacion in calificaciones) {
                        if (calificacion.mail == usuarioMail) {
                            yaVoto = true
                            val indexDoc = calificaciones.indexOf(calificacion)
                            val documento = calificacionesDataSnapshot[indexDoc].id
                            cambiarCalificacion(calificacion.calificacion, rating, documento, usuarioMail)
                        }
                    }

                    if (!yaVoto) {
                        nuevaCalificacion.codigo = mueble.codigoCalificacion
                        nuevaCalificacion.mail = usuarioMail
                        nuevaCalificacion.calificacion = rating
                        db.collection("calificaciones").document(UUID.randomUUID().toString()).set(nuevaCalificacion)

                        mueble.cantidadCalificacion++
                        mueble.calificacion = mueble.calificacion + rating
                        db.collection("muebles").document(mueble.id).set(mueble)

                        rellenarCalificacion()
                    }
                }
                else {
                    Log.d("Test", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("Test", "get failed with ", exception)
            }
    }

    private fun cambiarCalificacion(viejaCalif: Float, rating: Float, documento: String, usuarioMail: String) {
        mueble.calificacion = mueble.calificacion - viejaCalif
        mueble.calificacion = mueble.calificacion + rating
        db.collection("muebles").document(mueble.id).set(mueble)

        nuevaCalificacion.codigo = mueble.codigoCalificacion
        nuevaCalificacion.mail = usuarioMail
        nuevaCalificacion.calificacion = rating
        db.collection("calificaciones").document(documento).set(nuevaCalificacion)


        rellenarCalificacion()
    }

    private fun rellenarCalificacion() {
        val calificacion = mueble.calificacion / mueble.cantidadCalificacion

        ratingBar.rating = calificacion
        txtCantCalif.text = "votos: ${mueble.cantidadCalificacion}"
    }

    private fun confirmDialogWasap(Telefono: String) {
        val dialogo: AlertDialog.Builder = AlertDialog.Builder(requireContext())

        dialogo.setTitle("¿Esta seguro?")
        dialogo.setMessage("Esta accion te llevara al WhatsApp del vendedor de esta publicacion")
        dialogo.setPositiveButton("Confirmar") { dialogo, id ->
            SolicitarCompra(Telefono)
        }
        dialogo.setNegativeButton("Cancelar") { dialogo, id ->
            Log.d("Test", "Se cancelo la compra")
        }
        dialogo.show()
    }

    private fun SolicitarCompra(Telefono: String) {
        val msj = ""
        val numeroTel = "+$Telefono"
        val intent = Intent(Intent.ACTION_VIEW)
        val uri = "whatsapp://send?phone=$numeroTel&text=$msj"
        intent.data = Uri.parse(uri)

        startActivity(intent)
    }
}