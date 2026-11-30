// Solo se muestran las fotografías originales disponibles.
document.querySelectorAll('img[hidden]').forEach(image => {
  const show = () => { image.hidden = false; };
  image.addEventListener('load', show);
  if (image.complete && image.naturalWidth) show();
});

const form = document.querySelector('#sessionForm');
if (form) startAgenda();

function startAgenda() {
  const client = document.querySelector('#client');
  const service = document.querySelector('#service');
  const date = document.querySelector('#date');
  const list = document.querySelector('#sessions');
  const status = document.querySelector('#status');
  const save = document.querySelector('#save');
  const cancel = document.querySelector('#cancel');
  const title = document.querySelector('#formTitle');
  let database;
  let editingId = null;

  function reportError() {
    status.textContent = 'No se pudo acceder a la agenda. Comprueba que el navegador permita guardar datos para esta página.';
  }

  try {
    const open = indexedDB.open('DavidLeonAgenda', 1);
    open.onupgradeneeded = () => {
      open.result.createObjectStore('sesiones', { keyPath: 'id', autoIncrement: true });
    };
    open.onerror = reportError;
    open.onsuccess = () => {
      database = open.result;
      save.disabled = false;
      refresh();
    };
  } catch (error) {
    reportError();
  }

  function resetForm() {
    form.reset();
    client.setCustomValidity('');
    editingId = null;
    title.textContent = 'Nueva sesión';
    save.textContent = 'Guardar sesión';
    cancel.hidden = true;
  }

  function edit(session) {
    resetForm();
    editingId = session.id;
    client.value = session.client;
    service.value = session.service;
    date.value = session.date;
    title.textContent = 'Editar sesión';
    save.textContent = 'Guardar cambios';
    cancel.hidden = false;
    status.textContent = '';
    client.focus();
  }

  function action(label, callback) {
    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = label;
    button.addEventListener('click', callback);
    return button;
  }

  // Leer la agenda y mostrar primero las sesiones con fecha más próxima.
  function refresh() {
    const request = database.transaction('sesiones').objectStore('sesiones').getAll();
    request.onerror = reportError;
    request.onsuccess = () => {
      const sessions = request.result.sort((a, b) => a.date.localeCompare(b.date));
      list.replaceChildren();
      if (!sessions.length) list.textContent = 'Todavía no hay sesiones guardadas.';
      for (const session of sessions) {
        const row = document.createElement('div');
        row.className = 'record';
        const name = document.createElement('strong');
        name.textContent = session.client;
        const detail = document.createElement('p');
        detail.textContent = session.service + ' · ' + session.date.split('-').reverse().join('/');
        const actions = document.createElement('div');
        actions.className = 'actions';
        actions.append(action('Editar', () => edit(session)), action('Eliminar', () => {
          if (!confirm('¿Eliminar la sesión de ' + session.client + '?')) return;
          const tx = database.transaction('sesiones', 'readwrite');
          tx.objectStore('sesiones').delete(session.id);
          tx.onabort = reportError;
          tx.oncomplete = () => {
            if (editingId === session.id) resetForm();
            status.textContent = 'Sesión eliminada.';
            refresh();
          };
        }));
        row.append(name, detail, actions);
        list.append(row);
      }
    };
  }

  cancel.addEventListener('click', resetForm);
  client.addEventListener('input', () => client.setCustomValidity(''));
  form.addEventListener('submit', event => {
    event.preventDefault();
    if (save.disabled) return;
    const session = { client: client.value.trim(), service: service.value, date: date.value };
    if (!session.client) {
      client.setCustomValidity('Escribe el nombre del cliente.');
      client.reportValidity();
      return;
    }

    const tx = database.transaction('sesiones', 'readwrite');
    const store = tx.objectStore('sesiones');
    const id = editingId;
    let missing = false;
    if (id === null) {
      store.add(session);
    } else {
      const request = store.get(id);
      request.onsuccess = () => {
        if (request.result) store.put({ ...session, id });
        else missing = true;
      };
    }
    save.disabled = true;
    tx.onabort = () => { save.disabled = false; reportError(); };
    tx.oncomplete = () => {
      save.disabled = false;
      resetForm();
      status.textContent = missing ? 'Esta sesión ya fue eliminada.' :
        (id === null ? 'Sesión guardada.' : 'Cambios guardados.');
      refresh();
    };
  });
}
