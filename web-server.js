const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = path.join(__dirname, 'bungee', 'web');
const PORT = process.env.PORT || 3000;
const LOG = path.join(__dirname, 'server', 'logs', 'latest.log');
const LOGS_DIR = path.join(__dirname, 'server', 'logs');

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript',
  '.css': 'text/css',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.ttf': 'font/ttf',
  '.zip': 'application/zip',
};

// The server truncates/rotates latest.log; follow the newest candidate by mtime.
function consoleLogPath() {
  try {
    const latest = LOG;
    const rotated = fs.readdirSync(LOGS_DIR)
      .filter(f => f.startsWith('202') && f.endsWith('.log.gz'))
      .sort()
      .pop();
    if (!fs.existsSync(latest) && rotated) return path.join(LOGS_DIR, rotated);
  } catch (e) {}
  return LOG;
}

function readConsoleText() {
  const active = path.join(__dirname, 'server', 'logs', 'latest.log');
  const gz = path.join(__dirname, 'server', 'logs');
  let text = '';
  try {
    text += fs.readFileSync(active, 'utf8');
  } catch (e) {}
  if (!text.trim()) {
    try {
      const files = fs.readdirSync(gz).filter(f => f.endsWith('.log.gz')).sort();
      if (files.length) {
        text = require('child_process')
          .execSync(`gunzip -c "${path.join(gz, files[files.length - 1])}" | tail -c 200000`, { maxBuffer: 10 * 1024 * 1024 })
          .toString();
      }
    } catch (e) {}
  }
  if (!text.trim()) text = 'No log output yet. Is the Minecraft server running?';
  return text;
}

http.createServer((req, res) => {
  const urlPath = decodeURIComponent((req.url || '/').split('?')[0]);

  if (urlPath === '/api/console') {
    res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store' });
    res.end(readConsoleText());
    return;
  }

  let filePath = path.normalize(path.join(ROOT, urlPath === '/' ? '/index.html' : urlPath));
  if (!filePath.startsWith(ROOT)) {
    res.writeHead(403).end('Forbidden');
    return;
  }
  fs.readFile(filePath, (err, data) => {
    if (err) {
      res.writeHead(404).end('Not found');
      return;
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(filePath).toLowerCase()] || 'application/octet-stream' });
    res.end(data);
  });
}).listen(PORT, () => {
  console.log(`Game preview running on http://localhost:${PORT}`);
});
