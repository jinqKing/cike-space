import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { pathToFileURL } from 'node:url';

const sourceRoot = path.resolve(process.argv[2] || 'D:/cike');
const outDir = path.resolve('app/src/main/assets/campus');
fs.mkdirSync(outDir, { recursive: true });
const mapsModule = await import(pathToFileURL(path.join(sourceRoot, 'dist/data/campus-map-configs.js')).href);
const mapConfigs = mapsModule.CAMPUS_MAP_CONFIGS;
const schoolsResponse = await fetch('https://cikeapp.org/data/schools.js', { headers: { 'User-Agent': 'CIKE-Space-Android/1.0' } });
if (!schoolsResponse.ok) throw new Error(`school registry fetch failed: ${schoolsResponse.status}`);
const schoolsJs = await schoolsResponse.text();
const schoolMarker = schoolsJs.indexOf('const PACKAGED_SCHOOLS');
const schoolStart = schoolsJs.indexOf('[', schoolMarker);
const schoolEnd = schoolsJs.indexOf('\n];', schoolStart);
if (schoolMarker < 0 || schoolStart < 0 || schoolEnd < 0) throw new Error('Could not extract packaged school registry');
const schools = JSON.parse(schoolsJs.slice(schoolStart, schoolEnd + 2));
const catalog = {
  schemaVersion: 1,
  generatedAt: new Date().toISOString(),
  source: 'https://cikeapp.org/data/schools.js',
  schools: schools.map(s => ({
    id: s.id,
    name: s.name,
    short: s.short,
    defaultCampus: s.defaultCampus,
    campuses: s.campuses.map(c => ({
      id: c.id,
      name: c.name,
      mapStatus: c.mapStatus,
      sourceId: c.sourceId ?? c.id,
      center: c.center ?? null,
      bbox: c.bbox ?? null,
      mapAvailable: !!mapConfigs[`${s.id}/${c.id}`],
    })),
  })),
};
fs.writeFileSync(path.join(outDir, 'campus-catalog.json'), JSON.stringify(catalog));
fs.writeFileSync(path.join(outDir, 'campus-map-configs.json'), JSON.stringify(mapConfigs));

const yanyuanConfig = mapConfigs['pku/yanyuan'];
const partText = yanyuanConfig.parts.map(p => fs.readFileSync(path.join(sourceRoot, 'dist', p.replace(/^\.\//, '')), 'utf8').trim()).join('');
const base = JSON.parse(zlib.gunzipSync(Buffer.from(partText, 'base64')).toString('utf8'));
for (const supplement of yanyuanConfig.supplementalGeoJson || []) {
  const extra = JSON.parse(fs.readFileSync(path.join(sourceRoot, 'dist', supplement.replace(/^\.\//, '')), 'utf8'));
  if (Array.isArray(extra.features)) base.features.push(...extra.features);
}
base.source = 'https://cikeapp.org/data/map/yanyuan/';
fs.writeFileSync(path.join(outDir, 'yanyuan-map.geojson'), JSON.stringify(base));

const response = await fetch('https://cikeapp.org/data/events/index.json', { headers: { 'User-Agent': 'CIKE-Space-Android/1.0' } });
if (!response.ok) throw new Error(`events fetch failed: ${response.status}`);
const eventIndex = await response.json();
const events = eventIndex.events.filter(e => e.schoolId === 'pku' && e.campusId === 'yanyuan');
const eventSnapshot = {
  schemaVersion: 1,
  campusId: 'yanyuan',
  generatedAt: eventIndex.generatedAt,
  source: 'https://cikeapp.org/data/events/index.json',
  events,
};
fs.writeFileSync(path.join(outDir, 'yanyuan-events.json'), JSON.stringify(eventSnapshot));
console.log(JSON.stringify({ schools: catalog.schools.length, campuses: catalog.schools.reduce((n,s)=>n+s.campuses.length,0), availableCampuses: catalog.schools.reduce((n,s)=>n+s.campuses.filter(c=>c.mapAvailable).length,0), yanyuanFeatures: base.features.length, yanyuanEvents: events.length, generatedAt: eventIndex.generatedAt, files: fs.readdirSync(outDir).filter(n=>n.startsWith('campus-')||n.startsWith('yanyuan-')).map(n=>({name:n,bytes:fs.statSync(path.join(outDir,n)).size})) }, null, 2));
