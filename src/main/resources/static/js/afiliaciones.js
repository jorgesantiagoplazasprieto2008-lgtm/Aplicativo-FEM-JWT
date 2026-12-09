const API = "/api/afiliaciones";
const token = localStorage.getItem("jwt_token");
if (!token) {
    window.location.href = "/index.html";
}

const formatoCOP = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP" });

function cerrarSesion() {
    localStorage.clear();
    window.location.href = "/index.html";
}

function mostrarAlerta(mensaje, esError = false) {
    const box = document.getElementById("alerta");
    box.textContent = mensaje;
    box.className = `alerta ${esError ? "err" : "ok"}`;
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

async function cargarAfiliaciones() {
    try {
        const lista = await consumirApi(API);
        if (!lista) return;
        const tbody = document.getElementById("tablaAfiliaciones");
        tbody.innerHTML = lista.map(a => `
            <tr>
                <td>${a.idAfiliacion}</td>
                <td>${a.idEmpleado}</td>
                <td>${a.fechaAfiliacion || ""}</td>
                <td>${formatoCOP.format(a.aporteMensual)}</td>
                <td><strong>${formatoCOP.format(a.saldoAhorro)}</strong></td>
            </tr>
        `).join("");
    } catch (e) {
        mostrarAlerta(e.message, true);
    }
}

document.getElementById("formAfiliar").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const payload = {
            idEmpleado: Number(document.getElementById("afIdEmpleado").value),
            aporteMensual: Number(document.getElementById("afAporte").value),
            fechaAfiliacion: document.getElementById("afFecha").value || null
        };
        const creada = await consumirApi(API, { method: "POST", body: JSON.stringify(payload) });
        if (!creada) return;
        mostrarAlerta(`Afiliación #${creada.idAfiliacion} registrada correctamente.`);
        e.target.reset();
        cargarAfiliaciones();
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("formAporte").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const idEmp = Number(document.getElementById("apIdEmpleado").value);
        const montoStr = document.getElementById("apMonto").value;
        const payload = {
            periodo: document.getElementById("apPeriodo").value.trim(),
            montoAporte: montoStr ? Number(montoStr) : null
        };
        const act = await consumirApi(`${API}/${idEmp}/aportes`, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        if (!act) return;
        mostrarAlerta(`Aporte registrado. Nuevo saldo de ahorro: ${formatoCOP.format(act.saldoAhorro)}`);
        e.target.reset();
        cargarAfiliaciones();
    } catch (err) {
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("formEstadoCuenta").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const idEmp = Number(document.getElementById("ecIdEmpleado").value);
        const ec = await consumirApi(`${API}/${idEmp}/estado-cuenta`);
        if (!ec) return;

        document.getElementById("kpiSaldo").textContent = formatoCOP.format(ec.afiliacion.saldoAhorro);
        document.getElementById("kpiAporte").textContent = formatoCOP.format(ec.afiliacion.aporteMensual);
        document.getElementById("kpiCuotas").textContent = formatoCOP.format(ec.totalCuotasVigentes);
        document.getElementById("kpiCompromiso").textContent = formatoCOP.format(ec.compromisoMensualTotal);

        const tbody = document.getElementById("tablaPrestamosVigentes");
        tbody.innerHTML = ec.prestamosVigentes.length
            ? ec.prestamosVigentes.map(p => `
                <tr>
                    <td>${p.idPrestamo}</td>
                    <td>${p.nombreTipoPrestamo || p.tipoPrestamoNombre || p.idTipo}</td>
                    <td>${formatoCOP.format(p.monto)}</td>
                    <td>${p.plazoMeses} meses</td>
                    <td>${formatoCOP.format(p.cuotaMensual)}</td>
                    <td>${p.estado}</td>
                </tr>
            `).join("")
            : `<tr><td colspan="6">El afiliado no tiene préstamos vigentes actualmente.</td></tr>`;

        document.getElementById("resultadoEstadoCuenta").classList.remove("oculto");
        mostrarAlerta("Estado de cuenta cargado correctamente.");
    } catch (err) {
        document.getElementById("resultadoEstadoCuenta").classList.add("oculto");
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("btnRecargar").addEventListener("click", cargarAfiliaciones);
document.addEventListener("DOMContentLoaded", cargarAfiliaciones);