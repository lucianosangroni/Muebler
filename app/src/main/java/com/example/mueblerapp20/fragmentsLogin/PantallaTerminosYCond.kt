package com.example.mueblerapp20.fragmentsLogin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.navigation.findNavController
import com.example.mueblerapp20.R

class PantallaTerminosYCond : Fragment() {

    private lateinit var v : View

   private lateinit var btn_siguiente: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_terminos_y_cond, container, false)

        btn_siguiente = v.findViewById(R.id.btn_siguiente)

        return v
    }

    override fun onStart() {
        super.onStart()

        btn_siguiente.setOnClickListener{

            val toScreenRegistrarse = PantallaTerminosYCondDirections.actionPantallaTerminosYCondToPantallaRegistrarse()
            v.findNavController().navigate(toScreenRegistrarse)
        }
    }
}