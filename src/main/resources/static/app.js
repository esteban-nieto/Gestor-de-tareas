const API_BASE = '/api/tareas';
const CIRCUNFERENCIA = 427.26;

const taskInput = document.getElementById('taskInput');
const addTaskBtn = document.getElementById('addTaskBtn');
const taskError = document.getElementById('taskError');
const pendingTasksList = document.getElementById('pendingTasks');
const completedTasksList = document.getElementById('completedTasks');
const pendingCount = document.getElementById('pendingCount');
const completedCount = document.getElementById('completedCount');
const loader = document.getElementById('loader');
const plusIcon = document.getElementById('plusIcon');
const avisoError = document.getElementById('avisoError');
const avisoTexto = document.getElementById('avisoTexto');

const HEXAGONO = '<svg viewBox="0 0 34 34" aria-hidden="true"><polygon class="hex" points="17,2 30,9.5 30,24.5 17,32 4,24.5 4,9.5" stroke-linejoin="round"/><path class="palomita" d="M11 17.5l4 4 8-9"/></svg>';
const AGARRE = '<svg class="agarre" viewBox="0 0 14 22" aria-hidden="true" fill="currentColor"><circle cx="4" cy="5" r="1.6"/><circle cx="10" cy="5" r="1.6"/><circle cx="4" cy="11" r="1.6"/><circle cx="10" cy="11" r="1.6"/><circle cx="4" cy="17" r="1.6"/><circle cx="10" cy="17" r="1.6"/></svg>';
const ICONO_ELIMINAR = '<svg class="icono" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3"/></svg>';
const ILUSTRACION_VACIA = '<svg viewBox="0 0 44 44" aria-hidden="true" fill="none" stroke="#B1A7FF" stroke-width="2.5" stroke-linejoin="round"><polygon points="22,3 38.5,12.5 38.5,31.5 22,41 5.5,31.5 5.5,12.5"/><path d="M15 22h14" stroke-linecap="round"/></svg>';
const SIN_CONEXION = 'No pudimos conectar con el servidor. Revisa que esté encendido e intenta de nuevo.';

document.getElementById('fechaHoy').textContent = new Date().toLocaleDateString('es-CO', {
    weekday: 'long', day: 'numeric', month: 'long'
});

document.addEventListener('DOMContentLoaded', loadTasks);

addTaskBtn.addEventListener('click', addTask);
taskInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') addTask();
});
taskInput.addEventListener('input', () => mostrarErrorCampo(false));

async function loadTasks() {
    try {
        const response = await fetch(API_BASE);
        if (!response.ok) {
            mostrarAviso(await mensajeDeError(response, 'No pudimos cargar tus tareas.'));
            return;
        }
        const tareas = await response.json();

        renderTaskList(pendingTasksList, tareas.filter(t => !t.completada), false);
        renderTaskList(completedTasksList, tareas.filter(t => t.completada), true);
        updateCounters();
        mostrarAviso(null);
    } catch (error) {
        console.error('Error:', error);
        mostrarAviso(SIN_CONEXION);
    }
}

async function addTask() {
    if (addTaskBtn.disabled) return;
    const titulo = taskInput.value.trim();
    if (!titulo) {
        mostrarErrorCampo(true);
        taskInput.focus();
        return;
    }

    setLoading(true);
    try {
        const response = await fetch(API_BASE, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ titulo })
        });

        if (response.ok) {
            const task = await response.json();
            taskInput.value = '';
            renderTaskItem(pendingTasksList, task, false);
            updateCounters();
            mostrarAviso(null);
        } else {
            mostrarAviso(await mensajeDeError(response, 'No pudimos registrar la tarea. Intenta de nuevo.'));
        }
    } catch (error) {
        console.error('Error:', error);
        mostrarAviso(SIN_CONEXION);
    } finally {
        setLoading(false);
    }
}

async function completeTask(id, el) {
    if (el.dataset.ocupada) return;
    el.dataset.ocupada = 'true';
    try {
        const response = await fetch(`${API_BASE}/${encodeURIComponent(id)}/completar`, { method: 'PATCH' });
        if (!response.ok) {
            delete el.dataset.ocupada;
            await manejarFallo(response, 'No pudimos marcar la tarea.');
            return;
        }
        const task = await response.json();
        el.classList.add('marcando');

        setTimeout(() => {
            el.style.opacity = '0';
            el.style.transform = 'translateX(24px)';
        }, 380);
        setTimeout(() => {
            el.remove();
            renderTaskItem(completedTasksList, task, true);
            updateCounters();
        }, 680);
    } catch (error) {
        delete el.dataset.ocupada;
        console.error('Error:', error);
        mostrarAviso(SIN_CONEXION);
    }
}

async function deleteTask(id, el) {
    if (el.dataset.ocupada) return;
    el.dataset.ocupada = 'true';
    try {
        const response = await fetch(`${API_BASE}/${encodeURIComponent(id)}`, { method: 'DELETE' });
        if (!response.ok) {
            delete el.dataset.ocupada;
            await manejarFallo(response, 'No pudimos eliminar la tarea.');
            return;
        }
        el.style.opacity = '0';
        el.style.transform = 'scale(0.94)';

        setTimeout(() => {
            el.remove();
            updateCounters();
        }, 300);
    } catch (error) {
        delete el.dataset.ocupada;
        console.error('Error:', error);
        mostrarAviso(SIN_CONEXION);
    }
}

// Si la tarea ya no existe (otra pestaña la borró), se recarga la lista para no mostrar datos viejos
async function manejarFallo(response, porDefecto) {
    const mensaje = await mensajeDeError(response, porDefecto);
    if (response.status === 404) {
        await loadTasks();
    }
    mostrarAviso(mensaje);
}

async function mensajeDeError(response, porDefecto) {
    try {
        const cuerpo = await response.json();
        return typeof cuerpo.detail === 'string' ? cuerpo.detail : porDefecto;
    } catch {
        return porDefecto;
    }
}

function renderTaskItem(list, task, isCompleted) {
    const li = document.createElement('li');
    li.className = `task-item ${isCompleted ? 'completed' : ''}`;
    li.dataset.id = task.id;

    li.innerHTML = `
        ${AGARRE}
        ${isCompleted
            ? `<span class="check-hex hecho">${HEXAGONO}</span>`
            : `<button class="check-hex btn-complete" title="Marcar como hecha">${HEXAGONO}</button>`}
        <div class="task-content">
            <span class="task-title"></span>
            ${isCompleted
            ? '<span class="estado estado-hecha"><span aria-hidden="true">■</span> Hecha</span>'
            : '<span class="estado estado-pendiente"><span aria-hidden="true">▲</span> Pendiente</span>'}
        </div>
        <button class="action-btn btn-delete" title="Eliminar">${ICONO_ELIMINAR}</button>
    `;
    // El título lo escribe el usuario: va como texto, nunca como HTML.
    li.querySelector('.task-title').textContent = task.titulo;
    li.querySelectorAll('button[title]').forEach(btn => btn.setAttribute('aria-label', `${btn.title}: ${task.titulo}`));
    li.querySelector('.btn-complete')?.addEventListener('click', () => completeTask(task.id, li));
    li.querySelector('.btn-delete').addEventListener('click', () => deleteTask(task.id, li));

    list.prepend(li);
}

function renderTaskList(list, tasks, isCompleted) {
    list.innerHTML = '';
    tasks.forEach(t => renderTaskItem(list, t, isCompleted));
}

function updateCounters() {
    const pendientes = pendingTasksList.querySelectorAll('.task-item').length;
    const hechas = completedTasksList.querySelectorAll('.task-item').length;
    const total = pendientes + hechas;
    const avance = total ? hechas / total : 0;
    pendingCount.innerText = pendientes;
    completedCount.innerText = hechas;

    document.getElementById('completadasResumen').innerText = hechas;
    document.getElementById('totalResumen').innerText = total;
    document.getElementById('pendientesResumen').innerText = pendientes === 1 ? '1 pendiente' : `${pendientes} pendientes`;
    document.getElementById('porcentajeResumen').innerText = `${Math.round(avance * 100)}%`;
    document.getElementById('anilloAvance').style.strokeDashoffset = CIRCUNFERENCIA * (1 - avance);

    checkEmpty(pendingTasksList, 'Nada pendiente por ahora.');
    checkEmpty(completedTasksList, 'Aún no has completado tareas.');
}

function checkEmpty(list, mensaje) {
    if (list.querySelectorAll('.task-item').length === 0) {
        list.innerHTML = `<li class="empty-state">${ILUSTRACION_VACIA}<span>${mensaje}</span></li>`;
    } else {
        const empty = list.querySelector('.empty-state');
        if (empty) empty.remove();
    }
}

function mostrarErrorCampo(visible) {
    taskError.hidden = !visible;
    if (visible) taskInput.setAttribute('aria-invalid', 'true');
    else taskInput.removeAttribute('aria-invalid');
}

function mostrarAviso(mensaje) {
    avisoError.hidden = !mensaje;
    avisoTexto.textContent = mensaje ?? '';
}

function setLoading(state) {
    addTaskBtn.disabled = state;
    loader.style.display = state ? 'block' : 'none';
    plusIcon.style.display = state ? 'none' : 'block';
}
