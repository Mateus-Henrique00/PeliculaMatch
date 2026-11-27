const $ = (selector) => document.querySelector(selector);
const search = $('#search');
const filter = $('#filter');
const suggestions = $('#suggestions');
const modelList = $('#models-list');
const compatList = $('#compat-list');
let models = [];
let selected = null;
let brand = '';
let searchToken = 0;
let timer;

function normalized(value) { return String(value ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim(); }
function displayName(item) { return String(item.modelo || 'Modelo desconhecido'); }
function showEmpty(target, message, isError = false) {
  target.replaceChildren();
  const el = document.createElement('div');
  el.className = 'empty' + (isError ? ' error' : '');
  el.textContent = message;
  target.append(el);
}
function validItems(data) {
  // API currently returns JSON arrays; avoid displaying unexpected response formats.
  return Array.isArray(data) ? data.filter(x => x && typeof x.modelo === 'string') : [];
}
async function request(path, params) {
  const url = new URL(path, window.location.origin);
  for (const [key, value] of Object.entries(params)) url.searchParams.set(key, value);
  const response = await fetch(url, { headers: { Accept: 'application/json' } });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return response.json();
}
function currentModels() {
  const term = normalized(filter.value);
  return models.filter(m => (!brand || normalized(m.marca) === brand) && (!term || normalized(m.modelo).includes(term)));
}
function renderModels() {
  const items = currentModels();
  $('#model-count').textContent = `${items.length} ${items.length === 1 ? 'modelo' : 'modelos'}`;
  showEmpty(modelList, models.length ? 'Nenhum aparelho corresponde ao filtro selecionado.' : 'Pesquise um modelo para começar.');
  if (!items.length) return;
  modelList.replaceChildren();
  for (const item of items) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'model-row' + (selected?.id === item.id ? ' selected' : '');
    const icon = document.createElement('span'); icon.className = 'device'; icon.textContent = '▯';
    const name = document.createElement('span'); name.textContent = displayName(item);
    const arrow = document.createElement('span'); arrow.className = 'arrow'; arrow.textContent = '›';
    button.append(icon, name, arrow);
    button.addEventListener('click', () => selectModel(item));
    modelList.append(button);
  }
}
function hideSuggestions() { suggestions.hidden = true; search.setAttribute('aria-expanded', 'false'); }
function renderSuggestions(items) {
  suggestions.replaceChildren();
  if (!items.length) { hideSuggestions(); return; }
  for (const item of items.slice(0, 8)) {
    const button = document.createElement('button'); button.type = 'button';
    button.textContent = `${item.modelo} · ${item.marca || 'Marca não informada'}`;
    button.addEventListener('click', () => { search.value = item.modelo; hideSuggestions(); selectModel(item); });
    suggestions.append(button);
  }
  suggestions.hidden = false;
  search.setAttribute('aria-expanded', 'true');
}
async function findModels(query) {
  const token = ++searchToken;
  if (!query.trim()) { models = []; renderModels(); hideSuggestions(); return; }
  showEmpty(modelList, 'Buscando aparelhos...');
  try {
    const found = validItems(await request('/peliculas/pesquisar', { modelo: query }));
    if (token !== searchToken) return;
    models = found;
    renderModels();
    renderSuggestions(currentModels());
  } catch (err) {
    if (token !== searchToken) return;
    models = [];
    $('#model-count').textContent = '0 modelos';
    showEmpty(modelList, 'Não foi possível pesquisar. Verifique se o backend está rodando e se o endpoint /peliculas/pesquisar está disponível.', true);
    hideSuggestions();
  }
}
async function selectModel(item) {
  selected = item;
  renderModels();
  hideSuggestions();
  $('#selected-header').querySelector('h2').textContent = displayName(item);
  $('#compat-count').textContent = 'Consultando...';
  showEmpty(compatList, 'Consultando películas compatíveis...');
  try {
    const compatible = validItems(await request('/peliculas/compativeis', { modelo: item.modelo }));
    if (selected !== item) return;
    $('#compat-count').textContent = `${compatible.length} ${compatible.length === 1 ? 'modelo' : 'modelos'}`;
    if (!compatible.length) { showEmpty(compatList, 'Nenhuma compatibilidade cadastrada para este aparelho.'); return; }
    compatList.replaceChildren();
    for (const match of compatible) {
      const chip = document.createElement('span'); chip.className = 'compat-chip';
      chip.textContent = match.modelo;
      compatList.append(chip);
    }
  } catch (err) {
    if (selected !== item) return;
    $('#compat-count').textContent = 'Erro';
    showEmpty(compatList, 'Falha ao consultar compatibilidades. Confirme o nome exato do modelo e o endpoint no Swagger.', true);
  }
}
search.addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(() => findModels(search.value), 280); });
search.addEventListener('keydown', e => { if (e.key === 'Escape') hideSuggestions(); if (e.key === 'Enter') { const first = currentModels()[0]; if (first) selectModel(first); } });
filter.addEventListener('input', renderModels);
document.addEventListener('click', e => { if (!e.target.closest('.search-wrap')) hideSuggestions(); });
for (const button of document.querySelectorAll('[data-brand]')) {
  button.addEventListener('click', () => {
    brand = button.dataset.brand;
    document.querySelectorAll('[data-brand]').forEach(b => b.classList.toggle('active', b === button));
    $('#brand-title').textContent = brand ? `(${button.textContent.trim()})` : 'encontrados';
    renderModels();
    renderSuggestions(currentModels());
    // Brand filters apply to current search results. Listing an entire brand requires a dedicated API endpoint.
  });
}
