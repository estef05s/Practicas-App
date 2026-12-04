package com.example.myfirebaseapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myfirebaseapp.models.Persona
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private val listPersona = ArrayList<Persona>()
    private lateinit var arrayAdapterPersona: ArrayAdapter<Persona>

    private lateinit var txtNombrePersona: EditText
    private lateinit var txtAppPersona: EditText
    private lateinit var txtCorreoPersona: EditText
    private lateinit var txtPasswordPersona: EditText
    private lateinit var lv_datosPersonas: ListView

    private lateinit var firebaseDatabase: FirebaseDatabase
    private lateinit var databaseReference: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtNombrePersona = findViewById(R.id.txt_nombrePersona)
        txtAppPersona = findViewById(R.id.txt_appPersona)
        txtCorreoPersona = findViewById(R.id.txt_correoPersona)
        txtPasswordPersona = findViewById(R.id.txt_passwordPersona)
        lv_datosPersonas = findViewById(R.id.lv_datosPersonas)

        inicializarFirebase()
        listarDatos()
    }

    private fun inicializarFirebase() {
        FirebaseApp.initializeApp(this)
        firebaseDatabase = FirebaseDatabase.getInstance()
        databaseReference = firebaseDatabase.reference
    }

    private fun listarDatos() {
        databaseReference.child("Persona").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listPersona.clear()
                for (objSnapshot in snapshot.children) {
                    val persona = objSnapshot.getValue(Persona::class.java)
                    if (persona != null) {
                        listPersona.add(persona)
                    }
                }
                arrayAdapterPersona = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, listPersona)
                lv_datosPersonas.adapter = arrayAdapterPersona
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error al cargar datos: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val nombre = txtNombrePersona.text.toString()
        val app = txtAppPersona.text.toString()
        val correo = txtCorreoPersona.text.toString()
        val password = txtPasswordPersona.text.toString()

        when (item.itemId) {
            R.id.icon_add -> {
                if (validacion()) {
                    val p = Persona(
                        id = UUID.randomUUID().toString(),
                        nombre = nombre,
                        apellidos = app,
                        correo = correo,
                        contrasena = password
                    )
                    databaseReference.child("Persona").child(p.id).setValue(p)
                    Toast.makeText(this, "Agregado", Toast.LENGTH_SHORT).show()
                    limpiarCajas()
                }
            }
            R.id.icon_save -> {
                Toast.makeText(this, "Actualizar", Toast.LENGTH_SHORT).show()
            }
            R.id.icon_delete -> {
                Toast.makeText(this, "Eliminar", Toast.LENGTH_SHORT).show()
            }
        }
        return true
    }

    private fun validacion(): Boolean {
        val nombre = txtNombrePersona.text.toString()
        val app = txtAppPersona.text.toString()
        val correo = txtCorreoPersona.text.toString()
        val password = txtPasswordPersona.text.toString()

        var valido = true

        if (nombre.isEmpty()) {
            txtNombrePersona.error = "Required"
            valido = false
        }
        if (app.isEmpty()) {
            txtAppPersona.error = "Required"
            valido = false
        }
        if (correo.isEmpty()) {
            txtCorreoPersona.error = "Required"
            valido = false
        }
        if (password.isEmpty()) {
            txtPasswordPersona.error = "Required"
            valido = false
        }

        return valido
    }

    private fun limpiarCajas() {
        txtNombrePersona.setText("")
        txtAppPersona.setText("")
        txtCorreoPersona.setText("")
        txtPasswordPersona.setText("")
    }
}
