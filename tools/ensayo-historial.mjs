// node tools/ensayo-historial.mjs <respaldo local mysqldump del esquema previo a V1>
// Lee solo cuatro tablas. Nunca evalúa el SQL ni se conecta a un servidor.
import { readFileSync } from 'node:fs'
import { createHash } from 'node:crypto'
import { DatabaseSync } from 'node:sqlite'
import assert from 'node:assert/strict'

const bytes = readFileSync(process.argv[2])
const sql = bytes.toString('utf8')
const hash = value => createHash('sha256').update(value).digest('hex')
const required = (value, message) => { if (!value) throw Error(message) }

// El formato admitido es INSERT INTO ... VALUES sin lista de columnas.
// Rechaza expresiones, comentarios, datos truncados y cambios de orden de columnas.
function readTable(name, expected) {
  const prefix = 'INSERT INTO `' + name + '` VALUES '
  const ddl = sql.split('CREATE TABLE `' + name + '` (')[1]?.split('\n)')[0]
  required(ddl, 'Falta tabla ' + name)
  const columns = Array.from(ddl.matchAll(/^\s*`([a-z_]+)`/gm), m => m[1])
  required(columns.join(' ') === expected, 'Esquema inesperado en ' + name)
  const rows = []
  const literal = /(?:NULL|0x[0-9A-Fa-f]+|-?\d+(?:\.\d+)?|(?:_binary )?'(?:[^'\\]|\\.|'')*')/y
  const statements = sql.replace(/ VALUES\r?\n(?=\()/g, ' VALUES ').replace(/\),\r?\n(?=\()/g, '),')
  for (const line of statements.split(/\r?\n/)) {
    if (!line.startsWith('INSERT INTO `' + name + '`')) continue
    required(line.startsWith(prefix), 'INSERT no compatible')
    let pos = prefix.length
    do {
      required(line[pos++] === '(', 'Inicio de fila no reconocido')
      const row = {}
      for (const col of columns) {
        literal.lastIndex = pos
        const token = literal.exec(line)?.[0]
        required(token !== undefined, 'Literal no admitido en ' + name + '.' + col)
        row[col] = token === 'NULL' ? null : token
        pos = literal.lastIndex
        if (col !== columns.at(-1)) required(line[pos++] === ',', 'Fila incompleta')
      }
      required(line[pos++] === ')', 'Fin de fila no reconocido')
      rows.push(row)
    } while (line[pos++] === ',')
    required(line[pos-1] === ';' && line.slice(pos).trim() === '', 'INSERT incompleto')
  }
  required(rows.length && new Set(rows.map(r => r.id)).size === rows.length, 'Tabla vacía o ID repetido en ' + name)
  return rows
}
const farms = readTable('granjas', 'id nombre')
const points = readTable('puntos_medicion', 'id densidad nombre ubicacion actualizado_en codigo critico_alto critico_bajo galpon nivel_actual normal_alto normal_bajo tipo granja_id')
const readings = readTable('mediciones', 'id fecha_hora nivel_cloro_mg_l punto_id direccion estado registrada_por solicitud_id')
const alerts = readTable('alertas', 'id atendida cerrada_por direccion estado fecha_hora nivel medicion_id medicion_verificada_id punto_id')
const key = p => {
  const farm = farms.find(f => f.id === p.granja_id)
  required(farm && p.codigo && farm.nombre, 'Punto sin granja o código')
  return hash(JSON.stringify([farm.nombre, p.codigo]))
}
function mapPoints(destination) {
  const index = new Map()
  for (const point of destination) {
    required(!index.has(point.key), 'Correspondencia ambigua')
    index.set(point.key, point.id)
  }
  return new Map(points.map(p => {
    required(index.has(key(p)), 'Correspondencia ausente')
    return [p.id, index.get(key(p))]
  }))
}
// Simula otro destino con los mismos nombres y códigos y distintas claves primarias.
// No supone que los ID sean consecutivos para buscar la correspondencia.
const destination = points.map((p,i) => ({key:key(p),id:i+1})).reverse()
assert.throws(() => mapPoints(destination.slice(1)), /ausente/)
assert.throws(() => mapPoints([...destination,destination[0]]), /ambigua/)
const map = mapPoints(destination)
assert.equal(new Set(map.values()).size, points.length)
const db = new DatabaseSync(':memory:')
db.exec(`
PRAGMA foreign_keys = ON;
CREATE TABLE punto(id INTEGER PRIMARY KEY);
CREATE TABLE medicion(id INTEGER PRIMARY KEY, origen TEXT UNIQUE, punto INTEGER REFERENCES punto NOT NULL,
  huella TEXT NOT NULL, solicitud TEXT UNIQUE);
CREATE TABLE alerta(id INTEGER PRIMARY KEY, origen TEXT UNIQUE, punto INTEGER REFERENCES punto NOT NULL,
  medicion INTEGER REFERENCES medicion NOT NULL, verificada INTEGER REFERENCES medicion);
`)
for (const id of map.values()) db.prepare('INSERT INTO punto VALUES (?)').run(id)
for (let i=0;i<3;i++) db.prepare("INSERT INTO medicion(punto,huella) VALUES (1,'previa')").run()
const find = db.prepare('SELECT id,punto,huella FROM medicion WHERE origen=?')
const insert = db.prepare('INSERT INTO medicion(origen,punto,huella,solicitud) VALUES(?,?,?,?)')
const link = db.prepare('INSERT INTO alerta(origen,punto,medicion,verificada) VALUES(?,?,?,?)')
function simulate(rows) {
  db.exec('BEGIN')
  let inserted = 0
  try {
    for (const r of rows) {
      const point = map.get(r.punto_id)
      required(point, 'Medición huérfana')
      const digest = hash(JSON.stringify(r))
      const prev = find.get(r.id)
      if (prev) {
        required(prev.huella === digest && prev.punto === point, 'Conflicto histórico')
        continue
      }
      insert.run(r.id,point,digest,r.solicitud_id)
      inserted++
    }
    for (const a of alerts) {
      const m = find.get(a.medicion_id)
      const v = a.medicion_verificada_id && find.get(a.medicion_verificada_id)
      const p = map.get(a.punto_id)
      required(m && m.punto === p && (!a.medicion_verificada_id || v?.punto === p), 'Alerta sin correspondencia')
      const prior = db.prepare('SELECT * FROM alerta WHERE origen=?').get(a.id)
      if (prior) required(prior.punto===p && prior.medicion===m.id && prior.verificada===(v?.id??null), 'Alerta inconsistente')
      else link.run(a.id,p,m.id,v?.id??null)
    }
    assert.equal(db.prepare('PRAGMA foreign_key_check').all().length,0)
    db.exec('COMMIT')
    return inserted
  } catch(error) {
    db.exec('ROLLBACK')
    throw error
  }
}
const first = simulate(readings)
assert.equal(first,readings.length)
assert.equal(simulate(readings),0)
assert.throws(() => simulate([{...readings[0],estado:'cambio'}]), /Conflicto/)
assert.equal(db.prepare('SELECT COUNT(*) n FROM medicion').get().n,first+3)
assert.equal(db.prepare("SELECT COUNT(*) n FROM medicion WHERE id<=3 AND huella='previa'").get().n,3)
assert.equal(db.prepare('SELECT COUNT(*) n FROM alerta').get().n,alerts.length)
db.close()
console.log(JSON.stringify({
  alcance:'Ensayo lógico en SQLite en memoria con destino simulado. Sin escritura en MySQL ni en el respaldo.',
  sha256:hash(bytes),granjas:farms.length,puntos:points.length,mediciones:first,alertas:alerts.length,
  medicionesPreviasIntactas:3, totalSimulado:first+3, reintentoInsertadas:0,
  erroresDeRelacion:0, rechazosVerificados:['punto ausente','clave ambigua','conflicto histórico']
},null,2))

