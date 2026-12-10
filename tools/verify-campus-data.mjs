import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const root = path.resolve('app/src/main/assets/campus');
const catalog = JSON.parse(fs.readFileSync(path.join(root, 'campus-catalog.json'), 'utf8'));
const configs = JSON.parse(fs.readFileSync(path.join(root, 'campus-map-configs.json'), 'utf8'));
const events = JSON.parse(fs.readFileSync(path.join(root, 'yanyuan-events.json'), 'utf8'));
const yanyuan = JSON.parse(fs.readFileSync(path.join(root, 'yanyuan-map.geojson'), 'utf8'));
const buildings = JSON.parse(fs.readFileSync(path.join(root, 'yanyuan-flat-buildings.json'), 'utf8'));
const campuses = catalog.schools.flatMap(s => s.campuses.filter(c => c.mapAvailable).map(c => ({ ...c, schoolId: s.id, schoolName: s.name })));
const errors = [];
if (catalog.schemaVersion !== 1 || catalog.schools.length < 60) errors.push('catalog schema/coverage');
if (campuses.length !== Object.keys(configs).length) errors.push('campus/config count mismatch');
if (events.campusId !== 'yanyuan' || events.events.length < 500) errors.push('Yanyuan event snapshot incomplete');
if (yanyuan.type !== 'FeatureCollection' || yanyuan.features.length < 1000) errors.push('Yanyuan map snapshot incomplete');
if (!buildings.buildings || buildings.buildings.length < 100) errors.push('Yanyuan building index incomplete');
const network = process.argv.includes('--network');
const results = [];
if (network) {
  let cursor = 0;
  const workers = Array.from({ length: 6 }, async () => {
    while (cursor < campuses.length) {
      const campus = campuses[cursor++];
      const config = configs[`${campus.schoolId}/${campus.id}`];
      try {
        let encoded = '';
        for (const part of config.parts || []) {
          const url = 'https://cikeapp.org/' + part.split('?')[0].replace(/^\.\//, '');
          const response = await fetch(url, { headers: { 'User-Agent': 'CIKE-Space-Android/1.0' } });
          if (!response.ok) throw new Error(`${response.status} ${url}`);
          encoded += (await response.text()).replace(/\s/g, '');
        }
        const geo = JSON.parse(zlib.gunzipSync(Buffer.from(encoded, 'base64')).toString('utf8'));
        if (geo.type !== 'FeatureCollection' || !Array.isArray(geo.features)) throw new Error('not FeatureCollection');
        const buildingCount = geo.features.filter(f => f.properties?.layer === 'buildings').length;
        results.push({ campus: `${campus.schoolId}/${campus.id}`, features: geo.features.length, buildings: buildingCount, ok: true });
      } catch (error) {
        results.push({ campus: `${campus.schoolId}/${campus.id}`, ok: false, error: String(error) });
        errors.push(`${campus.schoolId}/${campus.id}: ${error}`);
      }
    }
  });
  await Promise.all(workers);
}
console.log(JSON.stringify({
  catalog: { schools: catalog.schools.length, campuses: catalog.schools.reduce((n,s)=>n+s.campuses.length,0), mapAvailable: campuses.length },
  yanyuan: { mapFeatures: yanyuan.features.length, buildings: buildings.buildings.length, offlineEvents: events.events.length, generatedAt: events.generatedAt },
  networkChecked: network ? results.length : 0,
  networkFailures: results.filter(x => !x.ok),
  networkSamples: results.filter(x => x.ok).slice(0, 8),
  errors,
}, null, 2));
if (errors.length) process.exitCode = 1;
