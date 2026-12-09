const API_PRESTAMOS = "/api/prestamos";
const API_TIPOS = "/api/tipos-prestamo";
const API_EMPLEADOS = "/api/empleados";

const token = localStorage.getItem("jwt_token");
if (!token) {
    window.location.href = "/index.html";
}

const formatoCOP = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP" });
let tiposCache = [];

function cerrarSesion() {
    localStorage.clear();
    window.location.href = "/index.html";
}

function mostrarAlerta(mensaje, esError = false) {
    const box = document.getElementById("alerta");
    box.textContent = mensaje;
    box.className = `alerta ${esError ? "err" : "ok"}`;
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function consumirApi(url, opciones = {}) {
    const resp = await fetch(url, {
        ...opciones,
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + token,
            ...(opciones.headers || {})
        }
    });

    if (resp.status === 401) {
        cerrarSesion();
        return null;
    }

    const text = await resp.text();
    const data = text ? JSON.parse(text) : null;

    if (!resp.ok) {
        throw new Error(data?.error || "Ocurrió un error al procesar la solicitud.");
    }
    return data;
}

async function cargarEmpleados() {
    const lista = await consumirApi(`${API_EMPLEADOS}?incluirInactivos=false`);
    if (!lista) return;

    const select = document.getElementById("prEmpleado");
    select.innerHTML = `<option value="">-- Seleccione un empleado activo --</option>` +
        lista.map(e => `<option value="${e.idEmpleado}">${e.nombres} ${e.apellidos} (${e.documento}) - Salario: ${formatoCOP.format(e.salario)}</option>`).join("");
}

async function cargarTiposPrestamo() {
    const tipos = await consumirApi(API_TIPOS);
    if (!tipos) return;

    tiposCache = tipos;

    const selectSolicitud = document.getElementById("prTipo");
    selectSolicitud.innerHTML = `<option value="">-- Seleccione tipo de préstamo --</option>` +
        tipos.map(t => `<option value="${t.idTipo}">${t.nombre} (Máx: ${formatoCOP.format(t.montoMax)} | ${t.plazoMax} meses | ${t.tasa}% mes)</option>`).join("");

    const selectParam = document.getElementById("tpSelect");
    const valorPrevio = selectParam.value;
    selectParam.innerHTML = `<option value="">-- Seleccione línea a editar --</option>` +
        tipos.map(t => `<option value="${t.idTipo}">${t.nombre}</option>`).join("");

    if (valorPrevio) {
        selectParam.value = valorPrevio;
        llenarFormularioTipo(valorPrevio);
    }
}

function llenarFormularioTipo(idTipo) {
    const tipo = tiposCache.find(t => String(t.idTipo) === String(idTipo));
    if (!tipo) {
        document.getElementById("formTipoPrestamo").reset();
        return;
    }
    document.getElementById("tpNombre").value = tipo.nombre;
    document.getElementById("tpMontoMax").value = tipo.montoMax;
    document.getElementById("tpPlazoMax").value = tipo.plazoMax;
    document.getElementById("tpTasa").value = tipo.tasa;
}

function renderizarPlanPagos(titulo, cuotas) {
    document.getElementById("tituloPlanPagos").textContent = titulo;
    const tbody = document.getElementById("tablaPlanPagos");
    tbody.innerHTML = cuotas.map(c => `
        <tr>
            <td>${c.numeroCuota}</td>
            <td>${formatoCOP.format(c.valorCuota)}</td>
            <td>${formatoCOP.format(c.interes)}</td>
            <td>${formatoCOP.format(c.abonoCapital)}</td>
            <td><strong>${formatoCOP.format(c.saldoRestante)}</strong></td>
        </tr>
    `).join("");
    document.getElementById("panelPlanPagos").classList.remove("oculto");
}

async function verPlanGuardado(idPrestamo) {
    try {
        const cuotas = await consumirApi(`${API_PRESTAMOS}/${idPrestamo}/plan-pagos`);
        if (!cuotas) return;
        document.getElementById("panelResumenSimulacion").classList.add("oculto");
        renderizarPlanPagos(`Plan de Pagos Guardado — Préstamo #${idPrestamo}`, cuotas);
        document.getElementById("panelPlanPagos").scrollIntoView({ behavior: "smooth" });
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
}

async function cargarPrestamos() {
    try {
        const lista = await consumirApi(API_PRESTAMOS);
        if (!lista) return;

        const tbody = document.getElementById("tablaPrestamos");
        tbody.innerHTML = lista.map(p => `
            <tr>
                <td>#${p.idPrestamo}</td>
                <td>${p.nombreEmpleado || p.idEmpleado}</td>
                <td>${p.nombreTipoPrestamo || p.tipoPrestamoNombre || p.idTipo}</td>
                <td>${formatoCOP.format(p.monto)}</td>
                <td>${p.plazoMeses} m</td>
                <td>${p.tasa}%</td>
                <td><strong>${formatoCOP.format(p.cuotaMensual)}</strong></td>
                <td>${p.descuentaNomina ? "Sí" : "No"}</td>
                <td><span class="badge ${p.estado}">${p.estado}</span></td>
                <td>
                    <button type="button" class="btn btn-sec btn-sm" onclick="verPlanGuardado(${p.idPrestamo})">Ver Plan</button>
                    <a href="/firmas.html" class="btn btn-sm">Firmas</a>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
}

function obtenerPayloadSolicitud() {
    return {
        idEmpleado: Number(document.getElementById("prEmpleado").value),
        idTipo: Number(document.getElementById("prTipo").value),
        monto: Number(document.getElementById("prMonto").value),
        plazoMeses: Number(document.getElementById("prPlazo").value),
        descuentaNomina: document.getElementById("prDescuentaNomina").checked
    };
}

document.getElementById("tpSelect").addEventListener("change", (e) => {
    llenarFormularioTipo(e.target.value);
});

document.getElementById("formTipoPrestamo").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const idTipo = document.getElementById("tpSelect").value;
        if (!idTipo) {
            mostrarAlerta("Seleccione un tipo de préstamo para actualizar.", true);
            return;
        }
        const payload = {
            nombre: document.getElementById("tpNombre").value.trim(),
            montoMax: Number(document.getElementById("tpMontoMax").value),
            plazoMax: Number(document.getElementById("tpPlazoMax").value),
            tasa: Number(document.getElementById("tpTasa").value)
        };
        const act = await consumirApi(`${API_TIPOS}/${idTipo}`, {
            method: "PUT",
            body: JSON.stringify(payload)
        });
        if (!act) return;
        mostrarAlerta(`Parámetros de "${act.nombre}" actualizados correctamente.`);
        await cargarTiposPrestamo();
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("btnSimular").addEventListener("click", async () => {
    try {
        const payload = obtenerPayloadSolicitud();
        const sim = await consumirApi(`${API_PRESTAMOS}/simular`, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        if (!sim) return;

        const compromisoPrevio = Number(sim.aporteMensual) + Number(sim.cuotasVigentesActuales);
        document.getElementById("simCuota").textContent = formatoCOP.format(sim.cuotaMensual);
        document.getElementById("simCompromisoPrevio").textContent = formatoCOP.format(compromisoPrevio);
        document.getElementById("simCompromisoTotal").textContent = formatoCOP.format(sim.compromisoTotalConNuevo);
        document.getElementById("simLimite").textContent = formatoCOP.format(sim.limiteEndeudamiento);
        document.getElementById("panelResumenSimulacion").classList.remove("oculto");

        renderizarPlanPagos(
            `Simulación de Amortización — ${sim.tipoPrestamo.nombre} (${sim.plazoMeses} cuotas)`,
            sim.planPagos
        );
        mostrarAlerta("Simulación aprobada: cumple con los límites y la capacidad de endeudamiento (RN-04 / RN-05).");
    } catch (err) {
        document.getElementById("panelResumenSimulacion").classList.add("oculto");
        document.getElementById("panelPlanPagos").classList.add("oculto");
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("formPrestamo").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const payload = obtenerPayloadSolicitud();
        const creado = await consumirApi(API_PRESTAMOS, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        if (!creado) return;

        mostrarAlerta(`Préstamo #${creado.idPrestamo} solicitado en estado "${creado.estado}". Ya puede pasar al módulo de Firmas OTP.`);
        e.target.reset();
        document.getElementById("prDescuentaNomina").checked = true;
        await cargarPrestamos();
        await verPlanGuardado(creado.idPrestamo);
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("btnRecargarPrestamos").addEventListener("click", cargarPrestamos);

document.addEventListener("DOMContentLoaded", async () => {
    try {
        await Promise.all([cargarEmpleados(), cargarTiposPrestamo(), cargarPrestamos()]);
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
});