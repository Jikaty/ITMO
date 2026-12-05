'use strict';

(function () {
    const R_VALUES = [1, 1.5, 2, 2.5, 3];
    const SCALE = 40;
    const SIZE = 440;
    const CX = SIZE / 2;
    const CY = SIZE / 2;

    const byId = (id) => document.getElementById(id);
    const contextPath = () => document.body?.dataset.contextPath || '';

    function num(value, fallback) {
        const parsed = Number(value);
        return Number.isFinite(parsed) ? parsed : fallback;
    }

    function areaFrom(element, fallback) {
        const dataset = element?.dataset || {};
        const base = fallback || { ox: 0, oy: 0, rot: 0 };
        return {
            ox: num(dataset.ox, base.ox),
            oy: num(dataset.oy, base.oy),
            rot: num(dataset.rot, base.rot)
        };
    }

    function selectedR() {
        const radio = document.querySelector('input[name="r"]:checked');
        if (!radio) {
            return null;
        }
        const r = Number(radio.value);
        return R_VALUES.includes(r) ? r : null;
    }

    function worldToScreen(x, y) {
        return [CX + x * SCALE, CY - y * SCALE];
    }

    function drawAxes(ctx, r) {
        ctx.save();
        ctx.strokeStyle = '#000000';
        ctx.beginPath();
        ctx.moveTo(20, CY);
        ctx.lineTo(SIZE - 20, CY);
        ctx.moveTo(SIZE - 25, CY - 5);
        ctx.lineTo(SIZE - 20, CY);
        ctx.lineTo(SIZE - 25, CY + 5);
        ctx.moveTo(CX, SIZE - 20);
        ctx.lineTo(CX, 20);
        ctx.moveTo(CX - 5, 25);
        ctx.lineTo(CX, 20);
        ctx.lineTo(CX + 5, 25);
        ctx.stroke();

        ctx.fillStyle = '#000000';
        ctx.font = '14px Arial';
        ctx.fillText('X', SIZE - 30, CY + 15);
        ctx.fillText('Y', CX + 7, 30);

        const values = [r, r / 2, -r, -r / 2];
        const labels = ['R', 'R/2', '-R', '-R/2'];
        for (let i = 0; i < values.length; i++) {
            const [sx, sy] = worldToScreen(values[i], values[i]);
            ctx.beginPath();
            ctx.moveTo(sx, CY - 3);
            ctx.lineTo(sx, CY + 3);
            ctx.moveTo(CX - 3, sy);
            ctx.lineTo(CX + 3, sy);
            ctx.stroke();
            ctx.fillText(labels[i], sx - 10, CY - 10);
            ctx.fillText(labels[i], CX + 10, sy + 2);
        }
        ctx.restore();
    }

    function drawChart(canvas, area, r, points) {
        if (!canvas) {
            return;
        }
        const ctx = canvas.getContext('2d');
        ctx.clearRect(0, 0, canvas.width, canvas.height);

        ctx.save();
        ctx.translate(CX + area.ox * SCALE, CY - area.oy * SCALE);
        ctx.rotate(-area.rot * Math.PI / 180);
        ctx.scale(SCALE, -SCALE);
        ctx.fillStyle = '#3399ff';

        ctx.fillRect(-r, 0, r, r);

        ctx.beginPath();
        ctx.moveTo(0, 0);
        ctx.arc(0, 0, r, Math.PI, 1.5 * Math.PI);
        ctx.closePath();
        ctx.fill();

        ctx.beginPath();
        ctx.moveTo(0, 0);
        ctx.lineTo(0, r / 2);
        ctx.lineTo(r / 2, 0);
        ctx.closePath();
        ctx.fill();
        ctx.restore();

        drawAxes(ctx, r);

        for (const point of points) {
            const x = Number(point.x);
            const y = Number(point.y);
            if (!Number.isFinite(x) || !Number.isFinite(y)) {
                continue;
            }
            const [sx, sy] = worldToScreen(x, y);
            ctx.fillStyle = point.hit ? 'green' : 'red';
            ctx.beginPath();
            ctx.arc(sx, sy, 4, 0, 2 * Math.PI);
            ctx.fill();
        }
    }

    function historyPoints() {
        const script = byId('history-data');
        if (!script) {
            return [];
        }
        try {
            const parsed = JSON.parse(script.textContent || '[]');
            return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
            return [];
        }
    }

    function drawMain() {
        const canvas = byId('canvas');
        const data = byId('chartData');
        if (!canvas || !data) {
            return;
        }
        const r = selectedR();
        if (r === null) {
            return;
        }
        drawChart(canvas, areaFrom(data), r, historyPoints());
    }

    function drawAdmin() {
        const canvas = byId('adminCanvas');
        const data = byId('adminChart');
        if (!canvas || !data) {
            return;
        }
        const ox = document.querySelector('[data-role="offset-x"]');
        const oy = document.querySelector('[data-role="offset-y"]');
        const rotation = document.querySelector('[data-role="rotation"]');
        const area = {
            ox: num(ox?.value, num(data.dataset.ox, 0)),
            oy: num(oy?.value, num(data.dataset.oy, 0)),
            rot: num(rotation?.value, num(data.dataset.rot, 0))
        };
        drawChart(canvas, area, 2, []);
    }

    function drawVersion() {
        const canvas = byId('versionCanvas');
        const data = byId('versionChart');
        if (!canvas || !data) {
            return;
        }
        drawChart(canvas, areaFrom(data), 2, []);
    }

    function redraw() {
        drawMain();
        drawAdmin();
        drawVersion();
    }

    function syncForm() {
        const xRadio = document.querySelector('input[name="x"]:checked');
        const rRadio = document.querySelector('input[name="r"]:checked');
        const xHidden = byId('pointForm:xHidden');
        const rHidden = byId('pointForm:rHidden');
        if (xRadio && xHidden) {
            xHidden.value = xRadio.value;
        }
        if (rRadio && rHidden) {
            rHidden.value = rRadio.value;
        }
    }

    function setY(value) {
        const input = document.querySelector('[data-role="y-input"]');
        if (!input) {
            return;
        }
        input.value = String(value);
        input.setCustomValidity('');
        input.dispatchEvent(new Event('input', { bubbles: true }));
    }

    function chooseX(value) {
        const radio = document.querySelector('input[name="x"][value="' + value + '"]');
        if (radio) {
            radio.checked = true;
        }
    }

    function validatePointForm() {
        syncForm();
        const message = byId('chartMessage');
        const r = selectedR();
        if (r === null) {
            if (message) {
                message.textContent = 'Выберите корректный R.';
            }
            return false;
        }

        const yInput = document.querySelector('[data-role="y-input"]');
        if (!yInput) {
            return true;
        }
        const value = yInput.value.trim();
        const y = Number(value);
        if (!value || !Number.isFinite(y) || y <= -3 || y >= 5) {
            const text = value ? 'Y должен быть больше -3 и меньше 5.' : 'Введите Y.';
            yInput.setCustomValidity(text);
            yInput.reportValidity();
            if (message) {
                message.textContent = text;
            }
            return false;
        }

        yInput.setCustomValidity('');
        if (message) {
            message.textContent = '';
        }
        return true;
    }

    function onCanvasClick(event) {
        const canvas = event.currentTarget;
        const rect = canvas.getBoundingClientRect();
        const screenX = (event.clientX - rect.left) * (canvas.width / rect.width);
        const screenY = (event.clientY - rect.top) * (canvas.height / rect.height);

        let x = Math.round((screenX - CX) / SCALE);
        x = Math.max(-4, Math.min(4, x));

        let y = (CY - screenY) / SCALE;
        y = Math.round(y * 2) / 2;
        y = Math.max(-2.5, Math.min(4.5, y));

        const message = byId('chartMessage');
        const r = selectedR();
        if (r === null) {
            if (message) {
                message.textContent = 'Выберите корректный R перед кликом по графику.';
            }
            return;
        }

        chooseX(x);
        setY(y);
        syncForm();
        if (message) {
            message.textContent = '';
        }

        if (typeof window.checkPoint === 'function') {
            window.checkPoint();
        } else if (message) {
            message.textContent = 'AJAX ещё не готов, повторите клик.';
        }
    }

    function csrfToken() {
        const meta = document.querySelector('meta[name="csrf-token"]');
        return meta ? meta.content : '';
    }

    async function sha256Hex(text) {
        if (window.crypto && window.crypto.subtle && window.crypto.subtle.digest) {
            const data = new TextEncoder().encode(text);
            const digest = await window.crypto.subtle.digest('SHA-256', data);
            return Array.from(new Uint8Array(digest))
                .map((byte) => byte.toString(16).padStart(2, '0'))
                .join('');
        }
        let hash = 0xcbf29ce484222325n;
        const prime = 0x100000001b3n;
        for (let i = 0; i < text.length; i++) {
            hash ^= BigInt(text.charCodeAt(i));
            hash = (hash * prime) & 0xFFFFFFFFFFFFFFFFn;
        }
        return hash.toString(16).padStart(16, '0');
    }

    async function uploadBatch() {
        const input = byId('batchFile');
        const status = byId('batchStatus');
        if (!input || !status) {
            return;
        }
        if (!input.files || input.files.length === 0) {
            status.textContent = 'Выберите JSON-файл.';
            return;
        }

        let text;
        try {
            text = await input.files[0].text();
        } catch (e) {
            status.textContent = 'Не удалось прочитать файл.';
            return;
        }

        let payload;
        try {
            payload = JSON.parse(text);
        } catch (e) {
            status.textContent = 'Некорректный JSON.';
            return;
        }

        const points = Array.isArray(payload) ? payload : payload.points;
        if (!Array.isArray(points) || points.length === 0) {
            status.textContent = 'Ожидается непустой массив points.';
            return;
        }
        if (points.length > 500) {
            status.textContent = 'Максимум 500 точек в пакете.';
            return;
        }

        const body = JSON.stringify({ points: points });
        const key = await sha256Hex(body);
        status.textContent = 'Отправка…';

        try {
            const response = await fetch(contextPath() + '/api/check', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-CSRF-Token': csrfToken(),
                    'Idempotency-Key': key
                },
                body: body
            });
            let data = {};
            try {
                data = await response.json();
            } catch (e) {
                data = {};
            }
            if (!response.ok) {
                status.textContent = data.error || ('HTTP ' + response.status);
                return;
            }
            const results = data.results || [];
            const hits = results.filter((item) => item.hit).length;
            status.textContent = 'Проверено: ' + results.length
                + ', попаданий: ' + hits
                + ', версия области: ' + (data.area ? data.area.versionNo : '—') + '.';
            if (typeof window.refreshHistory === 'function') {
                window.refreshHistory();
            }
        } catch (e) {
            status.textContent = 'Ошибка сети: ' + e.message;
        }
    }

    let socket = null;
    let reconnectAttempts = 0;
    let reconnectTimer = null;
    let everConnected = false;

    function setWsStatus(ok, text) {
        const status = byId('wsStatus');
        if (!status) {
            return;
        }
        status.textContent = text;
        status.classList.toggle('ok', ok);
        status.classList.toggle('error', !ok);
    }

    function scheduleReconnect() {
        if (reconnectTimer) {
            return;
        }
        const delay = Math.min(30000, 1000 * Math.pow(2, reconnectAttempts++));
        reconnectTimer = window.setTimeout(() => {
            reconnectTimer = null;
            connectWebSocket();
        }, delay);
    }

    function connectWebSocket() {
        if (!('WebSocket' in window)) {
            setWsStatus(false, 'WebSocket: не поддерживается');
            return;
        }
        const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
        const url = protocol + '//' + location.host + contextPath() + '/ws/history';

        try {
            socket = new WebSocket(url);
        } catch (e) {
            scheduleReconnect();
            return;
        }

        socket.onopen = () => {
            reconnectAttempts = 0;
            setWsStatus(true, 'WebSocket: подключён');
            if (everConnected && typeof window.refreshHistory === 'function') {
                window.refreshHistory();
            }
            everConnected = true;
        };

        socket.onmessage = (event) => {
            try {
                const message = JSON.parse(event.data);
                if (message.type === 'history-changed'
                        && typeof window.refreshHistory === 'function') {
                    window.refreshHistory();
                }
            } catch (e) {
            }
        };

        socket.onclose = (event) => {
            if (event.code === 1008) {
                setWsStatus(false, 'WebSocket: сессия завершена');
                return;
            }
            setWsStatus(false, 'WebSocket: переподключение…');
            scheduleReconnect();
        };

        socket.onerror = () => {
            try {
                socket.close();
            } catch (e) {
            }
        };
    }

    function init() {
        syncForm();
        redraw();

        const canvas = byId('canvas');
        if (canvas) {
            canvas.addEventListener('click', onCanvasClick);
        }

        const batchButton = byId('batchButton');
        if (batchButton) {
            batchButton.addEventListener('click', uploadBatch);
        }

        connectWebSocket();
    }

    function afterPointAjax(event) {
        if (event.status === 'success') {
            redraw();
            if (typeof window.refreshHistory === 'function') {
                window.refreshHistory();
            }
        }
    }

    function pointAjaxError() {
        const message = byId('chartMessage');
        if (message) {
            message.textContent = 'Не удалось проверить точку. Обновите страницу и попробуйте ещё раз.';
        }
    }

    function afterHistoryAjax(event) {
        if (event.status === 'success') {
            redraw();
        }
    }

    function afterAdminAjax(event) {
        if (event.status === 'success') {
            drawAdmin();
        }
    }

    window.lab3 = {
        afterPointAjax,
        pointAjaxError,
        afterHistoryAjax,
        afterAdminAjax,
        redraw: redraw,
        redrawAdmin: drawAdmin,
        syncForm: syncForm,
        validatePointForm: validatePointForm
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
