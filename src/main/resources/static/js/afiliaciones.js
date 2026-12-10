const API = "/api/afiliaciones";
const token = localStorage.getItem("jwt_token");
if (!token) {
    window.location.href = "/index.html";
}

(function aplicarRol() {
    if (!token) return;
    try {
        const payload = JSON.parse(atob(token.split(".")[1]));
        document.body.dataset.role = (payload.rol || payload.cargo || "EMPLEADO").toLowerCase();
    } catch {
    }
})();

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

let empleadosCache = [];

async function cargarEmpleados() {
    try {
        const lista = await consumirApi("/api/empleados");
        if (!lista) return;
        empleadosCache = lista;
        const datalist = document.getElementById("listaEmpleados");
        if (datalist) {
            datalist.innerHTML = lista.map(e => {
                const nombre = `${e.nombres || ""} ${e.apellidos || ""}`.trim();
                const doc = e.documento ? `Doc: ${e.documento}` : "";
                return `<option value="${e.idEmpleado} - ${nombre}${doc ? ` (${doc})` : ""}"></option>`;
            }).join("");
        }
    } catch (e) {
        console.warn("No se pudieron cargar los empleados:", e);
    }
}

function resolverIdEmpleado(valorInput) {
    const texto = String(valorInput || "").trim();
    if (!texto) {
        throw new Error("Debe indicar un empleado (ID, documento o nombre).");
    }

    const prefijoId = texto.match(/^(\d+)\s*-/);
    if (prefijoId) {
        return Number(prefijoId[1]);
    }

    if (/^\d+$/.test(texto)) {
        const porDoc = empleadosCache.find(e => String(e.documento || "").trim() === texto);
        if (porDoc) return porDoc.idEmpleado;
        const porId = empleadosCache.find(e => String(e.idEmpleado) === texto);
        if (porId) return porId.idEmpleado;
        return Number(texto);
    }

    const q = texto.toLowerCase();
    const porNombre = empleadosCache.find(e =>
        `${e.nombres || ""} ${e.apellidos || ""}`.trim().toLowerCase().includes(q)
    );
    if (porNombre) {
        return porNombre.idEmpleado;
    }

    throw new Error("No se encontró un empleado con ese ID, documento o nombre.");
}

async function cargarAfiliaciones() {
    try {
        const lista = await consumirApi(API);
        if (!lista) return;

        const contador = document.getElementById("contadorAfiliaciones");
        if (contador) {
            contador.textContent = lista.length;
        }

        const tbody = document.getElementById("tablaAfiliaciones");
        if (!lista.length) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="5" class="px-6 py-10 text-center text-slate-400">
                        Aún no hay afiliaciones registradas.
                    </td>
                </tr>`;
            return;
        }

        tbody.innerHTML = lista.map(a => `
            <tr>
                <td class="px-6 py-3">${a.idAfiliacion}</td>
                <td class="px-6 py-3">${a.idEmpleado}</td>
                <td class="px-6 py-3">${a.fechaAfiliacion || ""}</td>
                <td class="px-6 py-3 text-right">${formatoCOP.format(a.aporteMensual)}</td>
                <td class="px-6 py-3 text-right"><strong>${formatoCOP.format(a.saldoAhorro)}</strong></td>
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
            idEmpleado: resolverIdEmpleado(document.getElementById("afIdEmpleado").value),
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
        const idEmp = resolverIdEmpleado(document.getElementById("apIdEmpleado").value);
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
    const vacio = document.getElementById("estadoCuentaVacio");
    try {
        const idEmp = resolverIdEmpleado(document.getElementById("ecIdEmpleado").value);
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
                    <td class="px-3 py-2">${p.idPrestamo}</td>
                    <td class="px-3 py-2">${p.nombreTipoPrestamo || p.tipoPrestamoNombre || p.idTipo}</td>
                    <td class="px-3 py-2 text-right">${formatoCOP.format(p.monto)}</td>
                    <td class="px-3 py-2 text-right">${p.plazoMeses} meses</td>
                    <td class="px-3 py-2 text-right">${formatoCOP.format(p.cuotaMensual)}</td>
                    <td class="px-3 py-2">${badgeEstado(p.estado)}</td>
                </tr>
            `).join("")
            : `<tr><td colspan="6" class="px-3 py-6 text-center text-slate-400">El afiliado no tiene préstamos vigentes actualmente.</td></tr>`;

        if (vacio) vacio.classList.add("oculto");
        document.getElementById("resultadoEstadoCuenta").classList.remove("oculto");
        mostrarAlerta("Estado de cuenta cargado correctamente.");
    } catch (err) {
        if (vacio) vacio.classList.remove("oculto");
        document.getElementById("resultadoEstadoCuenta").classList.add("oculto");
        mostrarAlerta(err.message, true);
    }
});

document.getElementById("btnRecargar").addEventListener("click", cargarAfiliaciones);
document.addEventListener("DOMContentLoaded", () => {
    pintarUsuarioDesdeToken();
    cargarEmpleados();
    cargarAfiliaciones();
});

/* ===== Helper de toasts ===== */
function toast(mensaje, tipo = "ok", duracion = 3500) {
    const cont = document.getElementById("toasts");
    if (!cont) return;
    const t = document.createElement("div");
    t.className = `toast ${tipo}`;
    t.textContent = mensaje;
    cont.appendChild(t);
    setTimeout(() => {
        t.classList.add("toast-out");
        setTimeout(() => t.remove(), 200);
    }, duracion);
}

/* ===== Helper de userBadge desde JWT ===== */
function pintarUsuarioDesdeToken() {
    try {
        const jwt = localStorage.getItem("jwt_token") || localStorage.getItem("fem_token") || sessionStorage.getItem("fem_token");
        if (!jwt) return;
        const payload = JSON.parse(atob(jwt.split(".")[1]));
        const nombre = payload.nombre || payload.name || payload.sub || localStorage.getItem("usuario_nombre") || "Usuario";
        const rol = payload.rol || payload.role || payload.cargo || localStorage.getItem("usuario_cargo") || "—";
        const inicial = nombre.charAt(0).toUpperCase();

        const avatar = document.querySelector("#userBadge .user-avatar") || document.querySelector("#userBadge > span:first-child");
        if (avatar) avatar.textContent = inicial;
        document.getElementById("userName")?.replaceChildren(nombre);
        document.getElementById("userRole")?.replaceChildren(rol);

        document.body.dataset.role = rol.toLowerCase();
    } catch (e) {
        console.warn("JWT no disponible o inválido", e);
    }
}

/* ===== Helper de badge de estado ===== */
function badgeEstado(estado) {
    const mapa = {
        "solicitado": "badge-solicitado",
        "aprobado": "badge-aprobado",
        "en_pago": "badge-en-pago",
        "pagado": "badge-pagado",
        "pendiente": "badge-pendiente",
        "firmado": "badge-firmado",
        "vencido": "badge-vencido"
    };
    const cls = mapa[estado] || "badge-pendiente";
    return `<span class="badge ${cls}">${estado}</span>`;
}
