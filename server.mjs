import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.dirname(fileURLToPath(import.meta.url));
const PORT = Number(process.env.PORT) || 3000;
const HOST = '0.0.0.0';

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function safeRead(relPath) {
  const full = path.resolve(ROOT, relPath);
  if (!full.startsWith(ROOT + path.sep) && full !== ROOT) return '';
  try {
    return fs.readFileSync(full, 'utf8');
  } catch {
    return '';
  }
}

function listDirs(relPath) {
  const full = path.resolve(ROOT, relPath);
  if (!full.startsWith(ROOT + path.sep) && full !== ROOT) return [];
  try {
    return fs
      .readdirSync(full, { withFileTypes: true })
      .filter((d) => d.isDirectory())
      .map((d) => d.name)
      .sort();
  } catch {
    return [];
  }
}

function listModulesFromGitmodules() {
  const raw = safeRead('.gitmodules');
  const names = [];
  for (const line of raw.split(/\r?\n/)) {
    const match = line.match(/^\s*path\s*=\s*modules\/(.+?)\s*$/);
    if (match) names.push(match[1]);
  }
  return names.sort();
}

function renderPage() {
  const checkedOutModules = listDirs('modules');
  const modules = checkedOutModules.length > 0 ? checkedOutModules : listModulesFromGitmodules();
  const packManifestRaw = safeRead('bedrock-pack/manifest.json');
  let packVersion = '1.0.0';
  let minEngine = '1.21.0';
  try {
    const manifest = JSON.parse(packManifestRaw);
    packVersion = (manifest.header?.version ?? [1, 0, 0]).join('.');
    minEngine = (manifest.header?.min_engine_version ?? [1, 21, 0]).join('.');
  } catch {
    // Keep defaults if manifest cannot be parsed.
  }

  const readme = safeRead('README.md');
  const workflowExists = fs.existsSync(path.join(ROOT, '.github', 'workflows', 'build.yml'));

  const targets = [
    ['NeoForge Server', 'server-neoforge/', 'MC 26.3 / NeoForge 26.3.0.119', 'Geyser, Hydraulic, Floodgate-NeoForge, extensions, Bedrock pack zip'],
    ['NeoForge Client (26.3)', 'client-neoforge/', 'MC 26.3 / NeoForge 26.3.0.119', 'CrossConnect client + Hydraulic client support'],
    ['NeoForge Client (26.2)', 'modules/Connector-26.2.x/', 'MC 26.2 / NeoForge 26.2.0.93', 'Sinytra Connector (pair with ViaFabric mc26-2)'],
    ['Fabric Clients', 'modules/ViaFabric*, Rainbow, Geyser, Hydraulic', 'MC 26.1 / 26.2 / 26.3 / 26.4.1', 'ViaFabricPlus, ViaFabric, Geyser-Fabric, Hydraulic-Fabric, Rainbow'],
    ['Protocol Addons', 'modules/Via*', 'MC 1.7 – 26.4.1', 'ViaVersion, ViaBackwards, ViaRewind, ViaAprilFools, PackConverter, Floodgate'],
    ['Bedrock Pack (.zip)', 'bedrock-pack/', `Pack v${packVersion} (min engine ${minEngine})`, 'Validated Bedrock resource pack for Geyser servers'],
  ];

  const targetRows = targets
    .map(
      ([name, dir, ver, notes]) => `
      <tr>
        <td><strong>${escapeHtml(name)}</strong></td>
        <td><code>${escapeHtml(dir)}</code></td>
        <td>${escapeHtml(ver)}</td>
        <td>${escapeHtml(notes)}</td>
      </tr>`
    )
    .join('');

  const moduleBadges = modules
    .map((m) => `<span class="mod-item">${escapeHtml(m)}</span>`)
    .join('');

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>JavaBedrockCrossConnectionNeoForgeMod</title>
  <style>
    :root {
      color-scheme: dark;
      --bg: #0f1419;
      --panel: #171e26;
      --border: #2a3441;
      --text: #e6edf3;
      --muted: #8b949e;
      --accent: #3ecf8e;
      --link: #58a6ff;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background: var(--bg);
      color: var(--text);
      line-height: 1.5;
    }
    main {
      max-width: 1080px;
      margin: 0 auto;
      padding: 32px 20px 64px;
    }
    header {
      display: flex;
      gap: 18px;
      align-items: center;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 1px solid var(--border);
    }
    header img {
      width: 64px;
      height: 64px;
      border-radius: 8px;
      image-rendering: pixelated;
      border: 1px solid var(--border);
    }
    h1 { margin: 0 0 4px; font-size: 1.45rem; }
    h2 { margin: 28px 0 12px; font-size: 1.1rem; color: var(--text); }
    .sub { color: var(--muted); font-size: 0.92rem; margin: 0; }
    .card {
      background: var(--panel);
      border: 1px solid var(--border);
      border-radius: 10px;
      padding: 18px;
      overflow-x: auto;
    }
    table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
    th, td { text-align: left; padding: 10px 12px; border-bottom: 1px solid var(--border); vertical-align: top; }
    tr:last-child td { border-bottom: none; }
    th { color: var(--muted); font-weight: 600; font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.04em; }
    code { background: #0b0f14; padding: 2px 6px; border-radius: 4px; font-size: 0.84rem; color: var(--accent); }
    .mods { display: flex; flex-wrap: wrap; gap: 8px; }
    .mod-item {
      background: #0b0f14;
      border: 1px solid var(--border);
      border-radius: 6px;
      padding: 5px 10px;
      font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 0.82rem;
    }
    pre {
      background: #0b0f14;
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 16px;
      overflow-x: auto;
      font-size: 0.83rem;
      white-space: pre-wrap;
      word-break: break-word;
      margin: 0;
    }
    a { color: var(--link); text-decoration: none; }
    a:hover { text-decoration: underline; }
    .meta-line { font-size: 0.88rem; color: var(--muted); margin-top: 8px; }
  </style>
</head>
<body>
  <main>
    <header>
      <img src="/pack_icon.png" alt="Bedrock pack icon" />
      <div>
        <h1>JavaBedrockCrossConnectionNeoForgeMod</h1>
        <p class="sub">Multi-target Minecraft Java &amp; Bedrock workspace · GitHub Actions workflow: ${workflowExists ? 'configured (<code>.github/workflows/build.yml</code>)' : 'missing'}</p>
      </div>
    </header>

    <h2>Build Targets</h2>
    <div class="card">
      <table>
        <thead>
          <tr><th>Target</th><th>Path</th><th>Version</th><th>Contents</th></tr>
        </thead>
        <tbody>${targetRows}</tbody>
      </table>
      <p class="meta-line">View raw docs: <a href="/README.md">README.md</a> · <a href="/THIRD_PARTY_NOTICES.md">THIRD_PARTY_NOTICES.md</a> · <a href="/workflow">build.yml</a> · <a href="/bedrock-manifest">bedrock-pack/manifest.json</a></p>
    </div>

    <h2>Included Upstream Modules (${modules.length})</h2>
    <div class="card">
      <div class="mods">${moduleBadges}</div>
    </div>

    <h2>README.md</h2>
    <div class="card">
      <pre>${escapeHtml(readme)}</pre>
    </div>
  </main>
</body>
</html>`;
}

const server = http.createServer((req, res) => {
  const urlPath = (req.url || '/').split('?')[0];

  if (urlPath === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
    res.end(JSON.stringify({ ok: true }));
    return;
  }

  if (urlPath === '/pack_icon.png') {
    try {
      const icon = fs.readFileSync(path.join(ROOT, 'bedrock-pack', 'pack_icon.png'));
      res.writeHead(200, { 'Content-Type': 'image/png' });
      res.end(icon);
    } catch {
      res.writeHead(404);
      res.end('Not found');
    }
    return;
  }

  const textRoutes = {
    '/README.md': 'README.md',
    '/THIRD_PARTY_NOTICES.md': 'THIRD_PARTY_NOTICES.md',
    '/workflow': '.github/workflows/build.yml',
    '/bedrock-manifest': 'bedrock-pack/manifest.json',
  };

  if (Object.hasOwn(textRoutes, urlPath)) {
    const content = safeRead(textRoutes[urlPath]);
    if (!content) {
      res.writeHead(404);
      res.end('Not found');
      return;
    }
    const contentType = urlPath === '/bedrock-manifest'
      ? 'application/json; charset=utf-8'
      : 'text/plain; charset=utf-8';
    res.writeHead(200, { 'Content-Type': contentType });
    res.end(content);
    return;
  }

  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
  res.end(renderPage());
});

server.listen(PORT, HOST, () => {
  console.log(`JavaBedrockCrossConnectionNeoForgeMod preview server running on http://${HOST}:${PORT}`);
});
