package com.example.citasmedicas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.Calendar

// ── Colores ───────────────────────────────────────────────────────────────────
private val Teal       = Color(0xFF00695C)
private val TealLight  = Color(0xFFE0F2F1)
private val TealDark   = Color(0xFF004D40)
private val TealMid    = Color(0xFF26A69A)
private val White      = Color(0xFFFFFFFF)
private val BgColor    = Color(0xFFF0FAF9)
private val DividerC   = Color(0xFFB2DFDB)
private val RedDelete  = Color(0xFFB71C1C)
private val OrangeEdit = Color(0xFFE65100)

// ── Activity ──────────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

// ── Rutas de navegación ───────────────────────────────────────────────────────
object Routes {
    const val PANTALLA1   = "pantalla1"          // Datos personales
    const val PANTALLA2   = "pantalla2/{nombre}/{telefono}"  // Fecha y hora
    const val PANTALLA3   = "pantalla3"          // Lista de citas
    const val PANTALLA4   = "pantalla4/{id}"     // Resumen de cita
    const val EDITAR      = "editar/{id}"        // Editar cita
}

// ── Navegación principal ──────────────────────────────────────────────────────
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context       = LocalContext.current
    val dbHelper      = remember { DatabaseHelper(context) }

    NavHost(navController = navController, startDestination = Routes.PANTALLA1) {

        composable(Routes.PANTALLA1) {
            Pantalla1DatosPersonales(navController)
        }

        composable("pantalla2/{nombre}/{telefono}") { back ->
            val nombre   = back.arguments?.getString("nombre")   ?: ""
            val telefono = back.arguments?.getString("telefono") ?: ""
            Pantalla2FechaHora(navController, dbHelper, nombre, telefono)
        }

        composable(Routes.PANTALLA3) {
            Pantalla3ListaCitas(navController, dbHelper)
        }

        composable("pantalla4/{id}") { back ->
            val id   = back.arguments?.getString("id")?.toIntOrNull() ?: 0
            val cita = dbHelper.obtenerCitas().find { it.id == id }
            if (cita != null) Pantalla4Resumen(navController, cita)
        }

        composable("editar/{id}") { back ->
            val id   = back.arguments?.getString("id")?.toIntOrNull() ?: 0
            val cita = dbHelper.obtenerCitas().find { it.id == id }
            if (cita != null) PantallaEditar(navController, dbHelper, cita)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANTALLA 1 — Datos Personales
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun Pantalla1DatosPersonales(navController: NavController) {

    var nombre        by remember { mutableStateOf("") }
    var telefono      by remember { mutableStateOf("") }
    var nombreError   by remember { mutableStateOf("") }
    var telefonoError by remember { mutableStateOf("") }

    fun validar(): Boolean {
        nombreError   = if (nombre.isBlank()) "El nombre no puede estar vac\u00edo" else ""
        telefonoError = when {
            telefono.isBlank()     -> "El tel\u00e9fono es requerido"
            telefono.length != 10  -> "El tel\u00e9fono debe tener exactamente 10 d\u00edgitos"
            !telefono.all { it.isDigit() } -> "Solo se permiten n\u00fameros"
            else -> ""
        }
        return nombreError.isEmpty() && telefonoError.isEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, Teal)), RoundedCornerShape(20.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\uD83C\uDFE5", fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text("Citas M\u00e9dicas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = White)
                Text("Ingresa tus datos personales", fontSize = 13.sp, color = White.copy(alpha = 0.8f))
            }
        }

        Spacer(Modifier.height(28.dp))

        // Indicador de paso
        StepIndicator(currentStep = 1, totalSteps = 2)

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Text("Datos del Paciente", fontWeight = FontWeight.Bold,
                    fontSize = 17.sp, color = Teal)

                // Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; nombreError = "" },
                    label = { Text("Nombre completo") },
                    leadingIcon = { Text("\uD83D\uDC64", fontSize = 18.sp) },
                    isError = nombreError.isNotEmpty(),
                    supportingText = { if (nombreError.isNotEmpty()) Text(nombreError, color = Color.Red) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal, focusedLabelColor = Teal)
                )

                // Teléfono
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { if (it.length <= 10) { telefono = it; telefonoError = "" } },
                    label = { Text("Tel\u00e9fono (10 d\u00edgitos)") },
                    leadingIcon = { Text("\uD83D\uDCDE", fontSize = 18.sp) },
                    isError = telefonoError.isNotEmpty(),
                    supportingText = {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            if (telefonoError.isNotEmpty()) Text(telefonoError, color = Color.Red)
                            else Text("")
                            Text("${telefono.length}/10", color = if (telefono.length == 10) Teal else Color.Gray,
                                fontSize = 12.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal, focusedLabelColor = Teal)
                )

                Spacer(Modifier.height(4.dp))

                // Botón Continuar
                Button(
                    onClick = {
                        if (validar()) {
                            navController.navigate("pantalla2/$nombre/$telefono")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Text("Continuar \u2192", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Botón ver citas
        OutlinedButton(
            onClick = { navController.navigate(Routes.PANTALLA3) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal)
        ) {
            Text("\uD83D\uDCC5  Ver Citas Agendadas", fontSize = 15.sp)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANTALLA 2 — Fecha y Hora
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun Pantalla2FechaHora(
    navController: NavController,
    dbHelper: DatabaseHelper,
    nombre: String,
    telefono: String
) {
    val context = LocalContext.current
    val cal     = Calendar.getInstance()

    var fecha      by remember { mutableStateOf("") }
    var hora       by remember { mutableStateOf("") }
    var fechaError by remember { mutableStateOf(false) }
    var horaError  by remember { mutableStateOf(false) }

    // DatePickerDialog
    val datePicker = DatePickerDialog(
        context,
        { _, y, m, d -> fecha = "%02d/%02d/%04d".format(d, m + 1, y); fechaError = false },
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
    ).apply { datePicker.minDate = cal.timeInMillis }

    // TimePickerDialog
    val timePicker = TimePickerDialog(
        context,
        { _, h, min -> hora = "%02d:%02d %s".format(if (h % 12 == 0) 12 else h % 12, min, if (h < 12) "AM" else "PM")
            horaError = false },
        cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, Teal)), RoundedCornerShape(20.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\uD83D\uDCC5", fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text("Seleccionar Cita", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = White)
                Text("Elige fecha y hora de tu cita", fontSize = 13.sp, color = White.copy(alpha = 0.8f))
            }
        }

        Spacer(Modifier.height(28.dp))

        StepIndicator(currentStep = 2, totalSteps = 2)

        Spacer(Modifier.height(16.dp))

        // Resumen del paciente
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TealLight),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("\uD83D\uDC64", fontSize = 24.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TealDark)
                    Text(telefono, fontSize = 13.sp, color = Teal)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Text("Fecha y Hora", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Teal)

                // Selector de fecha
                Column {
                    Text("Fecha de la cita", fontSize = 13.sp, color = if (fechaError) Color.Red else Teal,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { datePicker.show() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (fecha.isEmpty()) Color.Gray else TealDark),
                        border = androidx.compose.foundation.BorderStroke(
                            if (fechaError) 2.dp else 1.dp,
                            if (fechaError) Color.Red else if (fecha.isNotEmpty()) Teal else Color(0xFF79747E))
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(if (fecha.isEmpty()) "\uD83D\uDCC5  Seleccionar fecha" else "\uD83D\uDCC5  $fecha",
                                fontSize = 15.sp)
                            if (fecha.isNotEmpty()) Text("\u2705", fontSize = 16.sp)
                        }
                    }
                    if (fechaError) Text("Debes seleccionar una fecha", color = Color.Red, fontSize = 12.sp)
                }

                // Selector de hora
                Column {
                    Text("Hora de la cita", fontSize = 13.sp, color = if (horaError) Color.Red else Teal,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { timePicker.show() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (hora.isEmpty()) Color.Gray else TealDark),
                        border = androidx.compose.foundation.BorderStroke(
                            if (horaError) 2.dp else 1.dp,
                            if (horaError) Color.Red else if (hora.isNotEmpty()) Teal else Color(0xFF79747E))
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(if (hora.isEmpty()) "\u23F0  Seleccionar hora" else "\u23F0  $hora",
                                fontSize = 15.sp)
                            if (hora.isNotEmpty()) Text("\u2705", fontSize = 16.sp)
                        }
                    }
                    if (horaError) Text("Debes seleccionar una hora", color = Color.Red, fontSize = 12.sp)
                }

                Spacer(Modifier.height(4.dp))

                // Botón Confirmar
                Button(
                    onClick = {
                        fechaError = fecha.isEmpty()
                        horaError  = hora.isEmpty()
                        if (!fechaError && !horaError) {
                            val cita = Cita(nombre = nombre, telefono = telefono, fecha = fecha, hora = hora)
                            val ok   = dbHelper.insertarCita(cita)
                            if (ok) {
                                val nuevaCita = dbHelper.obtenerCitas().firstOrNull()
                                Toast.makeText(context, "Cita confirmada!", Toast.LENGTH_SHORT).show()
                                navController.navigate("pantalla4/${nuevaCita?.id ?: 0}") {
                                    popUpTo(Routes.PANTALLA1) { inclusive = false }
                                }
                            } else {
                                Toast.makeText(context, "Error al guardar la cita", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Text("\u2705  Confirmar Cita", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal)
                ) { Text("\u2190  Volver", fontSize = 14.sp) }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANTALLA 3 — Lista de Citas
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun Pantalla3ListaCitas(navController: NavController, dbHelper: DatabaseHelper) {

    val context = LocalContext.current
    var citas   by remember { mutableStateOf(dbHelper.obtenerCitas()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, Teal)))
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Column {
                Text("\uD83D\uDCC5  Citas Agendadas", fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = White)
                Text("${citas.size} cita${if (citas.size != 1) "s" else ""} registrada${if (citas.size != 1) "s" else ""}",
                    fontSize = 13.sp, color = White.copy(alpha = 0.8f))
            }
        }

        if (citas.isEmpty()) {
            // Estado vacío
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83D\uDCC2", fontSize = 60.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No hay citas agendadas", fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp, color = TealDark)
                    Text("Agenda tu primera cita", fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { navController.navigate(Routes.PANTALLA1) {
                            popUpTo(Routes.PANTALLA1) { inclusive = true }
                        }},
                        colors = ButtonDefaults.buttonColors(containerColor = Teal)
                    ) { Text("+ Nueva Cita") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(citas) { cita ->
                    CitaCard(
                        cita = cita,
                        onEditar = { navController.navigate("editar/${cita.id}") },
                        onEliminar = {
                            if (dbHelper.eliminarCita(cita.id)) {
                                citas = dbHelper.obtenerCitas()
                                Toast.makeText(context, "Cita eliminada", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onVer = { navController.navigate("pantalla4/${cita.id}") }
                    )
                }
            }
        }

        // Botón nueva cita
        Box(Modifier.fillMaxWidth().padding(16.dp)) {
            Button(
                onClick = { navController.navigate(Routes.PANTALLA1) {
                    popUpTo(Routes.PANTALLA1) { inclusive = true }
                }},
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) { Text("+ Nueva Cita", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

// ── Tarjeta de cita ───────────────────────────────────────────────────────────
@Composable
fun CitaCard(cita: Cita, onEditar: () -> Unit, onEliminar: () -> Unit, onVer: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(TealLight, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cita.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        fontWeight = FontWeight.Bold, color = Teal, fontSize = 18.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cita.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TealDark)
                    Text(cita.telefono, fontSize = 12.sp, color = Color.Gray)
                }
                Text("ID: ${cita.id}", fontSize = 11.sp, color = Color.LightGray)
            }

            HorizontalDivider(color = DividerC)

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("\uD83D\uDCC5", fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(cita.fecha, fontSize = 13.sp, color = TealDark, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("\u23F0", fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(cita.hora, fontSize = 13.sp, color = TealDark, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onVer,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Teal)
                ) { Text("Ver", fontSize = 12.sp) }
                Button(
                    onClick = onEditar,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeEdit)
                ) { Text("Editar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = onEliminar,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedDelete)
                ) { Text("Eliminar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANTALLA 4 — Resumen de Cita
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun Pantalla4Resumen(navController: NavController, cita: Cita) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icono de éxito
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Brush.radialGradient(listOf(TealMid, Teal)), RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) { Text("\u2705", fontSize = 40.sp) }

        Spacer(Modifier.height(16.dp))

        Text("\u00a1Cita Confirmada!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TealDark)
        Text("Tu cita ha sido agendada exitosamente", fontSize = 14.sp,
            color = Color.Gray, textAlign = TextAlign.Center)

        Spacer(Modifier.height(28.dp))

        // Tarjeta resumen
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Text("Resumen de la Cita", fontWeight = FontWeight.Bold,
                    fontSize = 17.sp, color = Teal)

                HorizontalDivider(color = DividerC)

                ResumenFila(icono = "\uD83C\uDD94", etiqueta = "ID de Cita",   valor = "#${cita.id}")
                ResumenFila(icono = "\uD83D\uDC64", etiqueta = "Paciente",     valor = cita.nombre)
                ResumenFila(icono = "\uD83D\uDCDE", etiqueta = "Tel\u00e9fono", valor = cita.telefono)
                ResumenFila(icono = "\uD83D\uDCC5", etiqueta = "Fecha",        valor = cita.fecha)
                ResumenFila(icono = "\u23F0",       etiqueta = "Hora",         valor = cita.hora)
            }
        }

        Spacer(Modifier.height(28.dp))

        Button(
            onClick = { navController.navigate(Routes.PANTALLA3) {
                popUpTo(Routes.PANTALLA1) { inclusive = false }
            }},
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) { Text("\uD83D\uDCC5  Ver todas las citas", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = { navController.navigate(Routes.PANTALLA1) {
                popUpTo(Routes.PANTALLA1) { inclusive = true }
            }},
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal)
        ) { Text("+ Agendar otra cita", fontSize = 14.sp) }
    }
}

@Composable
private fun ResumenFila(icono: String, etiqueta: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(36.dp).background(TealLight, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) { Text(icono, fontSize = 16.sp) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(etiqueta, fontSize = 11.sp, color = Color.Gray)
            Text(valor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TealDark)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  PANTALLA EDITAR — Modificar cita existente
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun PantallaEditar(navController: NavController, dbHelper: DatabaseHelper, cita: Cita) {

    val context = LocalContext.current
    val cal     = Calendar.getInstance()

    var nombre        by remember { mutableStateOf(cita.nombre) }
    var telefono      by remember { mutableStateOf(cita.telefono) }
    var fecha         by remember { mutableStateOf(cita.fecha) }
    var hora          by remember { mutableStateOf(cita.hora) }
    var nombreError   by remember { mutableStateOf("") }
    var telefonoError by remember { mutableStateOf("") }
    var fechaError    by remember { mutableStateOf(false) }
    var horaError     by remember { mutableStateOf(false) }

    val datePicker = DatePickerDialog(
        context,
        { _, y, m, d -> fecha = "%02d/%02d/%04d".format(d, m + 1, y); fechaError = false },
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
    )
    val timePicker = TimePickerDialog(
        context,
        { _, h, min -> hora = "%02d:%02d %s".format(if (h % 12 == 0) 12 else h % 12, min, if (h < 12) "AM" else "PM")
            horaError = false },
        cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFFE65100), Color(0xFFFF8F00))),
                    RoundedCornerShape(20.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\u270F\uFE0F", fontSize = 36.sp)
                Spacer(Modifier.height(8.dp))
                Text("Editar Cita #${cita.id}", fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = White)
                Text("Modifica los datos de la cita", fontSize = 13.sp, color = White.copy(0.8f))
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

                Text("Datos del Paciente", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = OrangeEdit)

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; nombreError = "" },
                    label = { Text("Nombre completo") },
                    isError = nombreError.isNotEmpty(),
                    supportingText = { if (nombreError.isNotEmpty()) Text(nombreError, color = Color.Red) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeEdit, focusedLabelColor = OrangeEdit)
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = { if (it.length <= 10) { telefono = it; telefonoError = "" } },
                    label = { Text("Tel\u00e9fono (10 d\u00edgitos)") },
                    isError = telefonoError.isNotEmpty(),
                    supportingText = { if (telefonoError.isNotEmpty()) Text(telefonoError, color = Color.Red) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeEdit, focusedLabelColor = OrangeEdit)
                )

                HorizontalDivider(color = DividerC)

                Text("Fecha y Hora", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = OrangeEdit)

                OutlinedButton(
                    onClick = { datePicker.show() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (fechaError) 2.dp else 1.dp,
                        if (fechaError) Color.Red else OrangeEdit),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeEdit)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("\uD83D\uDCC5  $fecha", fontSize = 14.sp)
                        Text("Cambiar", fontSize = 12.sp, color = Color.Gray)
                    }
                }

                OutlinedButton(
                    onClick = { timePicker.show() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (horaError) 2.dp else 1.dp,
                        if (horaError) Color.Red else OrangeEdit),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeEdit)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("\u23F0  $hora", fontSize = 14.sp)
                        Text("Cambiar", fontSize = 12.sp, color = Color.Gray)
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        nombreError = if (nombre.isBlank()) "Campo requerido" else ""
                        telefonoError = when {
                            telefono.isBlank()    -> "Campo requerido"
                            telefono.length != 10 -> "Debe tener 10 d\u00edgitos"
                            else -> ""
                        }
                        fechaError = fecha.isEmpty()
                        horaError  = hora.isEmpty()
                        if (nombreError.isEmpty() && telefonoError.isEmpty() && !fechaError && !horaError) {
                            val ok = dbHelper.actualizarCita(
                                Cita(id = cita.id, nombre = nombre, telefono = telefono, fecha = fecha, hora = hora)
                            )
                            if (ok) {
                                Toast.makeText(context, "Cita actualizada correctamente", Toast.LENGTH_SHORT).show()
                                navController.navigate(Routes.PANTALLA3) {
                                    popUpTo(Routes.PANTALLA3) { inclusive = true }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeEdit)
                ) { Text("Guardar Cambios", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeEdit)
                ) { Text("Cancelar", fontSize = 14.sp) }
            }
        }
    }
}

// ── Componente reutilizable: Indicador de pasos ───────────────────────────────
@Composable
fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..totalSteps) {
            Box(
                modifier = Modifier
                    .size(if (i == currentStep) 36.dp else 28.dp)
                    .background(
                        if (i <= currentStep) Teal else Color.LightGray,
                        RoundedCornerShape(999.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("$i", color = White, fontWeight = FontWeight.Bold,
                    fontSize = if (i == currentStep) 14.sp else 11.sp)
            }
            if (i < totalSteps) {
                Box(
                    modifier = Modifier
                        .width(48.dp).height(3.dp)
                        .background(if (i < currentStep) Teal else Color.LightGray)
                )
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Text("Datos", fontSize = 11.sp, color = if (currentStep >= 1) Teal else Color.Gray)
        Text("Fecha y Hora", fontSize = 11.sp, color = if (currentStep >= 2) Teal else Color.Gray)
    }
}
