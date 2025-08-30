package com.example.apptiendavehiculos;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class Buscar extends AppCompatActivity {

    EditText edtPlacaBuscar, edtMarcaBuscar, edtModeloBuscar, edtColorBuscar, edtPrecioBuscar, edtPlacaBuscarResultado;
    Button btnBuscar, btnActualizar, btnEliminar;
    LinearLayout panelDatos;
    TextView txtMensaje;

    RequestQueue requestQueue;
    String vehiculoId = "";
    private final String URL = "http://192.168.100.37:3000/vehiculos/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar);

        // Inicializar UI
        edtPlacaBuscar = findViewById(R.id.edtPlacaBuscar);
        btnBuscar = findViewById(R.id.btnBuscar);
        panelDatos = findViewById(R.id.panelDatos);
        edtMarcaBuscar = findViewById(R.id.edtMarcaBuscar);
        edtModeloBuscar = findViewById(R.id.edtModeloBuscar);
        edtColorBuscar = findViewById(R.id.edtColorBuscar);
        edtPrecioBuscar = findViewById(R.id.edtPrecioBuscar);
        edtPlacaBuscarResultado = findViewById(R.id.edtPlacaBuscarResultado);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);
        txtMensaje = findViewById(R.id.txtMensaje);

        requestQueue = Volley.newRequestQueue(this);

        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarVehiculo();
            }
        });

        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarVehiculo();
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarVehiculo();
            }
        });
    }

    private void buscarVehiculo() {
        String placa = edtPlacaBuscar.getText().toString().trim();

        if (placa.isEmpty()) {
            Toast.makeText(this, "Ingrese una placa para buscar", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                URL + placa,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Mostrar datos del vehículo
                            vehiculoId = response.getString("id");
                            edtMarcaBuscar.setText(response.getString("marca"));
                            edtModeloBuscar.setText(response.getString("modelo"));
                            edtColorBuscar.setText(response.getString("color"));
                            edtPrecioBuscar.setText(response.getString("precio"));
                            edtPlacaBuscarResultado.setText(response.getString("placa"));

                            panelDatos.setVisibility(View.VISIBLE);
                            txtMensaje.setVisibility(View.GONE);
                        } catch (JSONException e) {
                            Log.e("Error JSON", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        panelDatos.setVisibility(View.GONE);
                        txtMensaje.setVisibility(View.VISIBLE);
                        txtMensaje.setText("Vehículo no encontrado");
                        Log.e("Error búsqueda", error.toString());
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    private void actualizarVehiculo() {
        // Validar campos
        if (edtMarcaBuscar.getText().toString().isEmpty() ||
                edtModeloBuscar.getText().toString().isEmpty() ||
                edtColorBuscar.getText().toString().isEmpty() ||
                edtPrecioBuscar.getText().toString().isEmpty() ||
                edtPlacaBuscarResultado.getText().toString().isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear objeto JSON con los datos actualizados
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("marca", edtMarcaBuscar.getText().toString());
            jsonObject.put("modelo", edtModeloBuscar.getText().toString());
            jsonObject.put("color", edtColorBuscar.getText().toString());
            jsonObject.put("precio", Float.parseFloat(edtPrecioBuscar.getText().toString()));
            jsonObject.put("placa", edtPlacaBuscarResultado.getText().toString());
        } catch (Exception e) {
            Log.e("Error JSON", e.toString());
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.PUT,
                URL + vehiculoId,
                jsonObject,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            boolean success = response.getBoolean("success");
                            if (success) {
                                Toast.makeText(Buscar.this, "Vehículo actualizado correctamente", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(Buscar.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("Error JSON", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (error.networkResponse != null && error.networkResponse.statusCode == 409) {
                            Toast.makeText(Buscar.this, "La placa ya existe", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(Buscar.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                        }
                        Log.e("Error actualización", error.toString());
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    private void eliminarVehiculo() {
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                URL + vehiculoId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            boolean success = response.getBoolean("success");
                            if (success) {
                                Toast.makeText(Buscar.this, "Vehículo eliminado correctamente", Toast.LENGTH_SHORT).show();
                                panelDatos.setVisibility(View.GONE);
                                edtPlacaBuscar.setText("");
                            } else {
                                Toast.makeText(Buscar.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("Error JSON", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Buscar.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                        Log.e("Error eliminación", error.toString());
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }
}