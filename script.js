//StockMarket Predict Front
//Works with Spring Boot /api/stock/{symbol} and /api/forecast/{symbol}.
'use strict';
let chart = null;
let forecastChart = null;
let latest = null;
let watchlist = [];
const el = (id) => document.getElementById(id);
function money(value) {
    if (value === null || value === undefined || value === '') {
        return 'Data unavailable';
    }
    const number = Number(value);
    if(!Number.isFinite(number)) {
        return 'Data unavailable';
    }
    return '$' + number.toLocaleString('en-US', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}
function errorMessage(data, fallback) {
    return data?.detail || date?.message || data?.message || fallback;
}
function readWatch() {
    try {
        const saved = JSON.parse(localStorage.getItem('stock-watchlist') || '[]');
        watchlist = Array.isArray(saved) ? saved.filter((item) => typeof item === 'string') : [];
    } catch (error) {
        console.warn('Watchlist storage unavailable', error);
        watchlist = [];
    }
}
function saveWatchlist() {
    try {
        localStorage.setItem('stock-watchlist', JSON.stringify(watchlist));
    } catch (error) {
        console.warn('Watchlist could not be saved', error); }
}
function renderWatch() {
    const container = el('watchlist');
    container.replaceChildren();
    if (watchlist.length === 0) {
        container.textContent = 'No stocks saved yet.';
        return;}
    for (const symbol of watchlist) {
        const row = document.createElement('div');
        row.className = 'watch-entry';
        const open = document.createElement('button');
        open.type = 'button';
        open.textContent = symbol + '↗';
        open.addEventListener('click', () => {
            el('symbol').value = symbol;// function
            setView('analysis');
            leadStock();
        });
        const remove = document.createElement('button');
        remove.type = 'button';
        remove.className = 'remove-stock';
        remove.textContent = 'Remove ' + symbol;
        remove.addEventListener('click', () => {
            watchlist = watchlist.filter((item) => item !== symbol);
            saveWatchlist();
            renderWatch();
        });
        row.append(open, remove);
        container.append(row);
    }
            //70
}
function setView(view) {
    const views = {
        overview: ['searchPanel', 'metricsPanel', 'analysisPanel', 'advisorPanel', 'forecastPanel', 'watchPanel'],
        analysis: ['searchPanel', 'metricsPanel', 'analysisPanel', 'forecastPanel', 'advisorPanel'],
        watchlist: ['watchPanel'],
        forecast: ['searchPanel', 'metricsPanel', 'forecastPanel'],
        advisor: ['searchPanel', 'metricsPanel', 'advisorPanel']
    };
const headings = {
    overview: ['MARKET INTELLIGENCE / OVERVIEW', 'Market Dashboard'],
    analysis: ['MARKET INTELLIGENCE / ANALYSIS', 'Stock Analysis'],
    watchlist: ['MARKET INTELLIGENCE / WATCHLIST', 'Your Watchlist'],
    forecast: ['MARKET INTELLIGENCE / FORECAST', 'Stock Prediction'],
    advisor: ['MARKET INTELLIGENCE / ADVISOR', 'Buy / Sell Advisor']
    };
const selected = views[view] ? view : 'overview';
for (const id of ['searchPanel', 'metricsPanel', 'analysisPanel','forecastPanel', 'watchPanel']:
    el(id).hidden = !views[selected].includes(id);
    }
for (const button of document.querySelectorAll('[data-view]')) {
    const active = button.dataset.view === selected;
    button.classList.toggle('active', active);
    button.setAttribute('aria-current', active ? 'page' : 'false');}
document.querySelector('header .eyebrow').textContent = headings[selected][0];
    document.querySelector('header h1').textContent = headings[selected][1];
    el('status').hidden = selected === 'watchlist';
if (latest && (selected === 'analysis' || selected == 'overview')) {
    requestAnimationFrame(() => drawChart(activeRange()));
    }
if (forecastChart && (selected === 'forecast' || selected === 'overview')) {
        requestAnimationFrame(() => forecastChart.resize());
    }}
function activeRange() {
    return Number(document.querySelector('.range.active')?.dataset.count || 30);}
function movingAverage(points, index) {
    if (index < 19) {
        return null;}
    const window = points.slice(index - 19, index + 1);
    const sum = window.reduce((total, point) => total + Number(point.close), 0);
    return sum / 20;}
function drawChart(count) {
    if (!latest || typeof Chart === 'undefined') {
        return;}
    const all = latest.points;
    const points = all.slice(-count);

    const average = all.map((point, index) => movingAverage(all, index)).slice(-count);

    if (chart) {
        chart.destory();}
    chart = new Chart(el('chart'), {
        type: 'line',
        data: {
            label: points.map((point) => point.date),
            datasets: [
                {
                    label: 'Closing price',
                    data: points.map((point) => Number(point.close)),
                    borderColor: '#40d9a5',
                    backgroundColor: 'rgba(64,217,165,.09)',
                    fill: true,
                    tension: 0.22,
                    pointRadius: 0,
                    borderWidth: 2.5
                },
                {
                    label: '20-session SMA',
                    data: average,
                    borderColor: '#f2b66d',
                    borderRadius: 0,
                    borderWidth: 1.5
                }
            ]
        },
        options: {
            responsive: true,
        }

        }
        ]
    })
    }


}
