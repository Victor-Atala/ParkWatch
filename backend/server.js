/**
 * ParkWatch Backend Server
 * 
 * API REST + WebSocket para la aplicación Android ParkWatch.
 * Almacena los reportes en un archivo JSON local (data/reports.json).
 * 
 * Endpoints:
 *   GET    /api/v1/reports       → Lista todos los reportes
 *   GET    /api/v1/reports/:id   → Obtiene un reporte por ID
 *   POST   /api/v1/reports       → Crea un nuevo reporte
 *   PUT    /api/v1/reports/:id   → Actualiza un reporte existente
 *   DELETE /api/v1/reports/:id   → Elimina un reporte
 * 
 * WebSocket:
 *   ws://HOST:PORT/ws → Conexión en tiempo real
 */

const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
const { v4: uuidv4 } = require('uuid');
const fs = require('fs');
const path = require('path');
const http = require('http');
const { WebSocketServer } = require('ws');

// ── Configuración ──────────────────────────────────────────────────────────────
const PORT = process.env.PORT || 3000;
const DATA_DIR = path.join(__dirname, 'data');
const DATA_FILE = path.join(DATA_DIR, 'reports.json');

// ── Inicializar almacenamiento ─────────────────────────────────────────────────
if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
}
if (!fs.existsSync(DATA_FILE)) {
    fs.writeFileSync(DATA_FILE, JSON.stringify([], null, 2));
}

function loadReports() {
    try {
        const raw = fs.readFileSync(DATA_FILE, 'utf-8');
        return JSON.parse(raw);
    } catch {
        return [];
    }
}

function saveReports(reports) {
    fs.writeFileSync(DATA_FILE, JSON.stringify(reports, null, 2));
}

// ── Express App ────────────────────────────────────────────────────────────────
const app = express();
app.use(cors());
app.use(morgan('dev'));
app.use(express.json({ limit: '10mb' }));
app.use('/images', express.static(path.join(DATA_DIR, 'images')));

function processPhotoUri(photoUri, id, req) {
    if (photoUri && photoUri.startsWith('data:image')) {
        const matches = photoUri.match(/^data:([A-Za-z-+\/]+);base64,(.+)$/);
        if (matches && matches.length === 3) {
            try {
                const buffer = Buffer.from(matches[2], 'base64');
                let ext = matches[1].split('/')[1] || 'jpeg';
                if (ext === 'jpeg') ext = 'jpg';
                const filename = `${id}_${Date.now()}.${ext}`;
                const imagesDir = path.join(DATA_DIR, 'images');
                if (!fs.existsSync(imagesDir)) fs.mkdirSync(imagesDir, { recursive: true });
                fs.writeFileSync(path.join(imagesDir, filename), buffer);
                return `${req.protocol}://${req.get('host')}/images/${filename}`;
            } catch (err) {
                console.error('Error guardando imagen:', err);
                return photoUri;
            }
        }
    }
    return photoUri;
}

// ── Health Check ───────────────────────────────────────────────────────────────
app.get('/', (req, res) => {
    res.json({
        name: 'ParkWatch API',
        version: '1.0.0',
        status: 'running',
        endpoints: {
            reports: '/api/v1/reports',
            websocket: '/ws'
        }
    });
});

// ── GET /api/v1/reports ────────────────────────────────────────────────────────
app.get('/api/v1/reports', (req, res) => {
    const reports = loadReports();
    console.log(`📋 GET /reports → ${reports.length} reportes`);
    res.json(reports);
});

// ── GET /api/v1/reports/:id ────────────────────────────────────────────────────
app.get('/api/v1/reports/:id', (req, res) => {
    const reports = loadReports();
    const report = reports.find(r => r._id === req.params.id);
    if (!report) {
        return res.status(404).json({ error: 'Reporte no encontrado' });
    }
    console.log(`📄 GET /reports/${req.params.id}`);
    res.json(report);
});

// ── POST /api/v1/reports ───────────────────────────────────────────────────────
app.post('/api/v1/reports', (req, res) => {
    const { title, description, category, latitude, longitude, userName, photoUri } = req.body;

    if (!title || !description || !category) {
        return res.status(400).json({ error: 'title, description y category son obligatorios' });
    }

    const now = new Date().toISOString();
    const newId = uuidv4();
    const finalPhotoUri = processPhotoUri(photoUri, newId, req);

    const newReport = {
        _id: newId,
        title: title || '',
        description: description || '',
        category: category || 'Otro',
        status: 'pending',
        latitude: latitude || 0.0,
        longitude: longitude || 0.0,
        userName: userName || 'Anónimo',
        photoUri: finalPhotoUri || null,
        createdAt: now,
        updatedAt: now
    };

    const reports = loadReports();
    reports.push(newReport);
    saveReports(reports);

    console.log(`✅ POST /reports → Creado: "${newReport.title}" (${newReport._id})`);

    // Notificar a clientes WebSocket
    broadcast({ event: 'new_report', data: newReport });

    res.status(201).json(newReport);
});

// ── PUT /api/v1/reports/:id ────────────────────────────────────────────────────
app.put('/api/v1/reports/:id', (req, res) => {
    const reports = loadReports();
    const index = reports.findIndex(r => r._id === req.params.id);
    if (index === -1) {
        return res.status(404).json({ error: 'Reporte no encontrado' });
    }

    const { title, description, category, status, latitude, longitude, userName, photoUri } = req.body;

    const finalPhotoUri = processPhotoUri(photoUri, req.params.id, req);

    reports[index] = {
        ...reports[index],
        title: title ?? reports[index].title,
        description: description ?? reports[index].description,
        category: category ?? reports[index].category,
        status: status ?? reports[index].status,
        latitude: latitude ?? reports[index].latitude,
        longitude: longitude ?? reports[index].longitude,
        userName: userName ?? reports[index].userName,
        photoUri: photoUri !== undefined ? finalPhotoUri : reports[index].photoUri,
        updatedAt: new Date().toISOString()
    };

    saveReports(reports);

    console.log(`✏️ PUT /reports/${req.params.id} → Actualizado`);

    // Notificar a clientes WebSocket
    broadcast({ event: 'update_report', data: reports[index] });

    res.json(reports[index]);
});

// ── DELETE /api/v1/reports/:id ─────────────────────────────────────────────────
app.delete('/api/v1/reports/:id', (req, res) => {
    let reports = loadReports();
    const index = reports.findIndex(r => r._id === req.params.id);
    if (index === -1) {
        return res.status(404).json({ error: 'Reporte no encontrado' });
    }

    const deletedId = reports[index]._id;
    reports.splice(index, 1);
    saveReports(reports);

    console.log(`🗑️ DELETE /reports/${deletedId}`);

    // Notificar a clientes WebSocket
    broadcast({ event: 'delete_report', data: { _id: deletedId } });

    res.status(204).send();
});

// ── HTTP Server + WebSocket ────────────────────────────────────────────────────
const server = http.createServer(app);

const wss = new WebSocketServer({ server, path: '/ws' });

const clients = new Set();

wss.on('connection', (ws, req) => {
    clients.add(ws);
    console.log(`🔌 WebSocket conectado (total: ${clients.size})`);

    ws.on('close', () => {
        clients.delete(ws);
        console.log(`🔌 WebSocket desconectado (total: ${clients.size})`);
    });

    ws.on('error', (err) => {
        console.error('WebSocket error:', err.message);
        clients.delete(ws);
    });
});

function broadcast(message) {
    const payload = JSON.stringify(message);
    for (const client of clients) {
        try {
            if (client.readyState === 1) { // WebSocket.OPEN
                client.send(payload);
            }
        } catch (err) {
            console.error('Error broadcasting:', err.message);
        }
    }
}

// ── Iniciar Servidor ───────────────────────────────────────────────────────────
server.listen(PORT, '0.0.0.0', () => {
    console.log('');
    console.log('╔══════════════════════════════════════════════════════════╗');
    console.log('║           🌿 ParkWatch Backend Server 🌿               ║');
    console.log('╠══════════════════════════════════════════════════════════╣');
    console.log(`║  REST API:   http://0.0.0.0:${PORT}/api/v1/reports`);
    console.log(`║  WebSocket:  ws://0.0.0.0:${PORT}/ws`);
    console.log(`║  Health:     http://0.0.0.0:${PORT}/`);
    console.log('╠══════════════════════════════════════════════════════════╣');
    console.log('║  📱 Para conectar tu teléfono físico usa tu IP local:   ║');
    console.log('║     Ejecuta: ipconfig (Windows) / ifconfig (Mac/Linux) ║');
    console.log('║     Y reemplaza 0.0.0.0 con tu IP de red (192.168...)  ║');
    console.log('╚══════════════════════════════════════════════════════════╝');
    console.log('');
});
