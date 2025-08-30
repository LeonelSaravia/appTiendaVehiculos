package com.example.apptiendavehiculos;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class Registrar extends AppCompatActivity {

    EditText edtMarca, edtModelo, edtColor, edtPrecio, edtPlaca;
    Button btnGuardar;

    private final String URL = "http://192.168.100.37:3000/vehiculos";

    RequestQueue requestQueue;

    private void loadUI(){
        edtMarca = findViewById(R.id.edtMarca);
        edtModelo = findViewById(R.id.edtModelo);
        edtColor = findViewById(R.id.edtColor);
        edtPrecio = findViewById(R.id.edtPrecio);
        edtPlaca = findViewById(R.id.edtPlaca);
        btnGuardar = findViewById(R.id.btnGuardar);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            return insets;
        });

        loadUI();

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendDataWS();
            }
        });
    }

    private void sendDataWS(){
        requestQueue = Volley.newRequestQueue(this);

        // Validar campos vacíos
        if (edtMarca.getText().toString().isEmpty() ||
                edtModelo.getText().toString().isEmpty() ||
                edtColor.getText().toString().isEmpty() ||
                edtPrecio.getText().toString().isEmpty() ||
                edtPlaca.getText().toString().isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear un objeto JSON con los datos requeridos
        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("marca", edtMarca.getText().toString());
            jsonObject.put("modelo", edtModelo.getText().toString());
            jsonObject.put("color", edtColor.getText().toString());
            jsonObject.put("precio", Float.parseFloat(edtPrecio.getText().toString()));
            jsonObject.put("placa", edtPlaca.getText().toString());
        } catch (Exception error){
            Log.e("Error en JSON", error.toString());
            Toast.makeText(this, "Error en los datos", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                URL,
                jsonObject, // Aquí estaba el error - faltaba enviar el objeto JSON
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        try{
                            String id = jsonObject.getString("id");
                            Toast.makeText(getApplicationContext(), "Vehículo registrado con ID: " + id, Toast.LENGTH_SHORT).show();
                            finish(); // Cerrar actividad después de registrar
                        } catch (Exception error){
                            Log.e("Error en JSON:", error.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Error en WS:", volleyError.toString());
                        if (volleyError.networkResponse != null) {
                            if (volleyError.networkResponse.statusCode == 409) {
                                Toast.makeText(getApplicationContext(), "La placa ya existe", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getApplicationContext(), "Error en el servidor", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getApplicationContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Ejecutar la solicitud
        requestQueue.add(jsonObjectRequest);
    }
}