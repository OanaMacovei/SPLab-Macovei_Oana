const state = { cookbookId: null, recipeId: null, portions: new Map(), photos: [], photoIndex: 0 };

const $ = (id) => document.getElementById(id);

const esc = (value) => String(value ?? '').replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
}[c]));

let statusTimer;
function setStatus(message, isError = false) {
    const el = $('status');
    el.textContent = message;
    el.classList.toggle('error', isError);
    clearTimeout(statusTimer);
    statusTimer = setTimeout(() => { el.textContent = ''; }, 5000);
}

async function api(path, method = 'GET') {
    const response = await fetch(path, { method });
    if (!response.ok) {
        let message = `${response.status} ${response.statusText}`;
        try {
            const body = await response.json();
            if (body.message) message = body.message;
        } catch (ignored) {
            // keep the status line
        }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

function query(params) {
    const clean = {};
    Object.entries(params).forEach(([key, value]) => {
        if (value !== undefined && value !== null) clean[key] = value;
    });
    return new URLSearchParams(clean).toString();
}

function portionsOf(recipeId) {
    return state.portions.get(String(recipeId)) ?? 2;
}

/* ---------------- cookbooks ---------------- */

async function loadCookbooks() {
    const cookbooks = await api('/api/cookbooks');
    const list = $('cookbook-list');
    list.innerHTML = '';
    if (!cookbooks.length) {
        list.innerHTML = '<li class="empty">No cookbooks yet</li>';
        return;
    }
    for (const cookbook of cookbooks) {
        const li = document.createElement('li');
        li.textContent = cookbook.name;
        li.className = cookbook.id === state.cookbookId ? 'active' : '';
        li.addEventListener('click', () => selectCookbook(cookbook.id));
        list.append(li);
    }
}

async function selectCookbook(id) {
    state.cookbookId = id;
    state.recipeId = null;
    resetRecipeForm();
    updatePhotoPanel(null);
    await loadCookbooks();
    await loadRecipes();
}

/* ---------------- recipes accordion ---------------- */

let recipeLoad = 0;

async function loadRecipes() {
    const list = $('recipe-list');
    const cookbookId = state.cookbookId;
    $('recipe-hint').hidden = cookbookId !== null;
    if (cookbookId === null) {
        list.innerHTML = '';
        return;
    }

    const load = ++recipeLoad;
    const recipes = await api(`/api/cookbooks/${cookbookId}/recipes`);
    if (load !== recipeLoad || cookbookId !== state.cookbookId) {
        return;
    }

    list.replaceChildren();
    if (!recipes.length) {
        list.innerHTML = '<p class="empty">No recipes yet.</p>';
        return;
    }

    for (const recipe of recipes) {
        const details = document.createElement('details');
        details.className = 'recipe';
        details.dataset.id = recipe.id;
        details.innerHTML = `
            <summary>
                <span class="recipe-name">${esc(recipe.name)}</span>
                <span class="recipe-meta">${portionsOf(recipe.id)} servings</span>
            </summary>
            <div class="recipe-body"></div>`;
        details.addEventListener('toggle', () => onRecipeToggle(details, recipe.id));
        details.querySelector('summary').append(
            trashButton(`Delete recipe "${recipe.name}"`, (event) => {
                event.preventDefault();
                event.stopPropagation();
                removeRecipe(recipe.id, recipe.name);
            })
        );
        list.append(details);
    }

    if (state.recipeId !== null) {
        const active = list.querySelector(`details[data-id="${state.recipeId}"]`);
        if (active) active.open = true;
    }
}

async function onRecipeToggle(details, id) {
    const body = details.querySelector('.recipe-body');
    if (!details.open) {
        body.innerHTML = '';
        if (state.recipeId === id) {
            state.recipeId = null;
            updatePhotoPanel(null);
        }
        return;
    }

    state.recipeId = id;
    for (const other of document.querySelectorAll('details.recipe[open]')) {
        if (other !== details) other.open = false;
    }

    body.innerHTML = '<p class="empty">Loading…</p>';
    try {
        await refreshRecipe(id, details);
    } catch (error) {
        body.innerHTML = `<p class="empty">${esc(error.message)}</p>`;
        setStatus(error.message, true);
    }
}

async function refreshRecipe(id, details) {
    const body = details.querySelector('.recipe-body');
    const [view, summary] = await Promise.all([
        api(`/api/recipes/${id}/view`),
        api(`/api/recipes/${id}/summary?portions=${portionsOf(id)}`)
    ]);
    if (!details.open) return;

    const reload = () => refreshRecipe(id, details).catch((error) => setStatus(error.message, true));
    const nextComponentIndex = Math.max(0, ...view.components.map((c) => c.orderIndex)) + 1;

    body.innerHTML = `
        <p class="recipe-desc">${esc(view.description || '')}</p>
        <div class="recipe-tools">
            <label for="portions-${id}">Portions</label>
            <input id="portions-${id}" class="portions" type="number" min="1" value="${portionsOf(id)}">
        </div>
        <div class="summary">${summaryHtml(summary)}</div>
        <div class="components"></div>
        <form class="stack-form component-form">
            <input name="name" placeholder="Component name" required>
            <input name="description" placeholder="Description">
            <button type="submit">Add component</button>
        </form>`;

    updatePhotoPanel(view);

    const components = body.querySelector('.components');
    if (!view.components.length) {
        components.innerHTML = '<p class="empty">No components yet.</p>';
    } else {
        for (const component of view.components) {
            components.append(componentCard(component, reload));
        }
    }

    const apply = () => applyPortions(id, details);
    body.querySelector('.portions').addEventListener('change', apply);

    const form = body.querySelector('.component-form');
    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = new FormData(form);
        try {
            await api(`/api/recipes/${id}/components?${query({
                name: data.get('name'),
                description: data.get('description'),
                orderIndex: nextComponentIndex
            })}`, 'POST');
            setStatus('Component added');
            await reload();
        } catch (error) {
            setStatus(error.message, true);
        }
    });
}

async function applyPortions(id, details) {
    const body = details.querySelector('.recipe-body');
    const input = body.querySelector('.portions');
    const value = Number(input.value);
    if (!Number.isFinite(value) || value < 1) {
        setStatus('Portions must be at least 1', true);
        input.value = portionsOf(id);
        return;
    }
    state.portions.set(String(id), Math.floor(value));
    const meta = details.querySelector('.recipe-meta');
    if (meta) meta.textContent = `${portionsOf(id)} servings`;
    try {
        await refreshRecipe(id, details);
    } catch (error) {
        setStatus(error.message, true);
    }
}

/* ---------------- components and leaves ---------------- */

function summaryHtml(summary) {
    const stats = [
        ['Grams', summary.totalGrams.toFixed(1)],
        ['Time', formatSeconds(summary.totalSeconds)],
        ['Steps', summary.instructionCount],
        ['Photos', summary.photoCount],
        ['Ingredients', summary.ingredientCount]
    ];
    return stats
        .map(([label, value]) => `
            <div class="stat">
                <span class="stat-value">${esc(value)}</span>
                <span class="stat-label">${esc(label)}</span>
            </div>`)
        .join('');
}

function formatSeconds(total) {
    const minutes = Math.floor(total / 60);
    const seconds = total % 60;
    if (minutes === 0) return `${seconds}s`;
    return seconds === 0 ? `${minutes}m` : `${minutes}m ${seconds}s`;
}

function updatePhotoPanel(view) {
    const photos = view
        ? view.components.flatMap((component) => component.items).filter((item) => item.nodeType === 'PHOTO')
        : [];
    const previous = state.photos[state.photoIndex];
    state.photos = photos;
    const kept = previous ? photos.findIndex((photo) => photo.id === previous.id) : -1;
    state.photoIndex = kept >= 0 ? kept : 0;
    renderPhoto();
}

function renderPhoto() {
    const hint = $('photo-hint');
    const figure = $('photo-figure');
    const img = $('recipe-photo');
    const caption = $('photo-caption');
    const nav = $('photo-nav');
    const counter = $('photo-counter');

    if (!state.photos.length) {
        figure.hidden = true;
        nav.hidden = true;
        img.removeAttribute('src');
        caption.textContent = '';
        hint.hidden = false;
        hint.textContent = state.recipeId === null
            ? 'Select a recipe to see its photo.'
            : 'No photo for this recipe yet.';
        return;
    }

    const photo = state.photos[state.photoIndex];
    img.src = `/api/photos/${photo.id}`;
    img.alt = photo.caption || photo.name;
    caption.textContent = photo.caption || photo.name;
    counter.textContent = `${state.photoIndex + 1} / ${state.photos.length}`;
    nav.hidden = state.photos.length < 2;
    figure.hidden = false;
    hint.hidden = true;
}

function movePhoto(delta) {
    if (state.photos.length < 2) return;
    state.photoIndex = (state.photoIndex + delta + state.photos.length) % state.photos.length;
    renderPhoto();
}

function componentCard(component, reload) {
    const card = document.createElement('div');
    card.className = 'card';

    const head = document.createElement('div');
    head.className = 'card-head';

    const title = document.createElement('h4');
    title.textContent = `${component.orderIndex}. ${component.name}`;
    head.append(title, trashButton(`Delete component "${component.name}"`, () =>
        removeNode(component.id, component.name, reload)));

    const description = document.createElement('p');
    description.className = 'muted';
    description.textContent = component.description || '';

    const items = document.createElement('ul');
    items.className = 'items';
    if (!component.items.length) {
        items.innerHTML = '<li class="empty">No items</li>';
    }
    let step = 0;
    for (const item of component.items) {
        if (item.nodeType === 'INSTRUCTION') {
            step += 1;
        }
        items.append(renderItem(item, reload, step));
    }

    const form = leafForm(component, reload);

    card.append(head, description, items, form);
    return card;
}

function trashButton(label, onClick) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'icon-btn';
    button.title = label;
    button.setAttribute('aria-label', label);
    button.innerHTML = '<svg viewBox="0 0 24 24" width="14" height="14" aria-hidden="true">'
        + '<path d="M3 6h18M8 6V4h8v2M6 6l1 14h10l1-14" fill="none" stroke="currentColor" '
        + 'stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    button.addEventListener('click', onClick);
    return button;
}

async function removeNode(id, label, reload) {
    if (!window.confirm(`Delete "${label}"?`)) {
        return;
    }
    try {
        await api(`/api/nodes/${id}`, 'DELETE');
        setStatus('Deleted');
        await reload();
    } catch (error) {
        setStatus(error.message, true);
    }
}

async function removeRecipe(id, name) {
    if (!window.confirm(`Delete recipe "${name}"?`)) {
        return;
    }
    try {
        await api(`/api/nodes/${id}`, 'DELETE');
        if (state.recipeId === id) {
            state.recipeId = null;
            updatePhotoPanel(null);
        }
        state.portions.delete(String(id));
        setStatus('Recipe deleted');
        await loadRecipes();
    } catch (error) {
        setStatus(error.message, true);
    }
}

function renderItem(item, reload, step) {
    const li = document.createElement('li');
    li.className = 'item';

    const badge = document.createElement('span');
    badge.className = `badge badge-${item.nodeType.toLowerCase()}`;
    badge.textContent = item.nodeType;

    if (item.nodeType === 'INSTRUCTION') {
        const index = document.createElement('span');
        index.className = 'item-index';
        index.textContent = `${step}.`;

        const text = document.createElement('span');
        text.className = 'item-detail';
        text.textContent = item.text || item.name;

        li.append(badge, index, text, trashButton(`Delete instruction ${step}`, () =>
            removeNode(item.id, `instruction ${step}`, reload)));
        return li;
    }

    const name = document.createElement('span');
    name.className = 'item-name';
    name.textContent = item.name;

    const detail = document.createElement('span');
    detail.className = 'item-detail';
    detail.textContent = detailOf(item);

    li.append(badge, name, detail, trashButton(`Delete ${item.name}`, () =>
        removeNode(item.id, item.name, reload)));
    return li;
}

function detailOf(item) {
    switch (item.nodeType) {
        case 'INGREDIENT': return `${item.grams} g`;
        case 'TIMER': return formatSeconds(item.seconds);
        case 'INSTRUCTION': return item.text;
        case 'PHOTO': return item.caption || '';
        default: return '';
    }
}

const LEAF_TYPES = [
    ['ingredient', 'Ingredient'],
    ['instruction', 'Instruction'],
    ['timer', 'Timer'],
    ['photo', 'Photo']
];

function leafForm(component, reload) {
    const form = document.createElement('form');
    form.className = 'leaf-form';
    const nextInstruction = component.items.filter((item) => item.nodeType === 'INSTRUCTION').length + 1;
    form.innerHTML = `
        <select name="type">
            ${LEAF_TYPES.map(([value, label]) => `<option value="${value}">${label}</option>`).join('')}
        </select>
        <input name="name" placeholder="Name" required>
        <span class="fields"></span>
        <button type="submit">Add item</button>`;

    const typeSelect = form.querySelector('select');
    const fields = form.querySelector('.fields');
    const nameInput = form.querySelector('input[name="name"]');

    const renderFields = () => {
        switch (typeSelect.value) {
            case 'ingredient':
                fields.innerHTML = '<input name="grams" type="number" step="0.1" min="0" placeholder="Grams" required>';
                break;
            case 'instruction':
                fields.innerHTML = `<span class="step-hint">Step ${nextInstruction}</span>`
                    + '<input name="text" placeholder="Instruction text" required>';
                break;
            case 'timer':
                fields.innerHTML = '<input name="seconds" type="number" min="1" placeholder="Seconds" required>';
                break;
            default:
                fields.innerHTML = '<input name="imageUrl" placeholder="Image file or URL (e.g. carbonara.svg)" required>'
                    + '<input name="caption" placeholder="Caption">';
        }
        const instruction = typeSelect.value === 'instruction';
        nameInput.hidden = instruction;
        nameInput.required = !instruction;
    };
    typeSelect.addEventListener('change', renderFields);
    renderFields();

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = new FormData(form);
        const type = data.get('type');
        const text = data.get('text') || '';
        const name = type === 'instruction' ? text.slice(0, 120) : data.get('name');
        const base = `/api/components/${component.id}`;
        try {
            if (type === 'ingredient') {
                await api(`${base}/ingredients?${query({ name, grams: data.get('grams') })}`, 'POST');
            } else if (type === 'instruction') {
                await api(`${base}/instructions?${query({ name, text, orderIndex: nextInstruction })}`, 'POST');
            } else if (type === 'timer') {
                await api(`${base}/timers?${query({ name, seconds: data.get('seconds'), label: name })}`, 'POST');
            } else {
                await api(`${base}/photos?${query({ name, imageUrl: data.get('imageUrl'), caption: data.get('caption') })}`, 'POST');
            }
            setStatus('Item added');
            await reload();
        } catch (error) {
            setStatus(error.message, true);
        }
    });

    return form;
}

/* ---------------- forms ---------------- */

function resetRecipeForm() {
    $('recipe-form').reset();
}

$('cookbook-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const data = new FormData(event.target);
    try {
        const created = await api(`/api/cookbooks?${query({
            name: data.get('name'),
            description: data.get('description')
        })}`, 'POST');
        event.target.reset();
        setStatus('Cookbook added');
        await selectCookbook(created.id);
    } catch (error) {
        setStatus(error.message, true);
    }
});

$('recipe-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    if (state.cookbookId === null) {
        setStatus('Select a cookbook first', true);
        return;
    }
    const form = $('recipe-form');
    const data = new FormData(form);
    try {
        const created = await api(`/api/cookbooks/${state.cookbookId}/recipes?${query({
            name: data.get('name'),
            description: data.get('description')
        })}`, 'POST');
        resetRecipeForm();
        state.portions.set(String(created.id), 2);
        state.recipeId = created.id;
        setStatus('Recipe saved');
        await loadRecipes();
    } catch (error) {
        setStatus(error.message, true);
    }
});

loadCookbooks().catch((error) => setStatus(error.message, true));
updatePhotoPanel(null);
$('photo-prev').addEventListener('click', () => movePhoto(-1));
$('photo-next').addEventListener('click', () => movePhoto(1));

/* ---------------- live updates (observer over SSE) ---------------- */

function connectEvents() {
    const source = new EventSource('/api/events');
    source.addEventListener('node-changed', () => {
        const details = state.recipeId === null
            ? null
            : document.querySelector(`details.recipe[data-id="${state.recipeId}"]`);
        if (details && details.open) {
            refreshRecipe(state.recipeId, details)
                .catch((error) => setStatus(error.message, true));
        } else if (state.cookbookId !== null) {
            loadRecipes().catch((error) => setStatus(error.message, true));
        }
    });
}

connectEvents();
