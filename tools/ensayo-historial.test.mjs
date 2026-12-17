import { test } from 'node:test'
import assert from 'node:assert/strict'
import { mkdtempSync, writeFileSync, readFileSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { spawnSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'

const script = fileURLToPath(new URL('./ensayo-historial.mjs', import.meta.url))
function tabla(nombre, columnas, filas) {
  const ddl = columnas.split(' ').map(c => '  `' + c + '` varchar(255)').join(',\n')
  return 'CREATE TABLE `' + nombre + '` (\n' + ddl + '\n);\nINSERT INTO `' + nombre + '` VALUES ' + filas.join(',') + ';\n'
}
function fixture({ punto = 14, alerta = 101, solicitud = "'qa-2'" } = {}) {
  return tabla('granjas', 'id nombre', ["(3,'Granja QA')"]) +
    tabla('puntos_medicion', 'id densidad nombre ubicacion actualizado_en codigo critico_alto critico_bajo galpon nivel_actual normal_alto normal_bajo tipo granja_id',
      ["(14,'Media','Estanque',NULL,'2026-12-16 10:00:00','QA-1',6,2,'G1',4,5,3,'Estanque',3)"]) +
    tabla('mediciones', 'id fecha_hora nivel_cloro_mg_l punto_id direccion estado registrada_por solicitud_id',
      ["(101,'2026-12-16 10:00:00',1.5,14,'INSUFICIENTE','CRITICO','qa@example.invalid','qa-1')",
       "(102,'2026-12-16 11:00:00',4," + punto + ",NULL,'NORMAL','qa@example.invalid'," + solicitud + ")"]) +
    tabla('alertas', 'id atendida cerrada_por direccion estado fecha_hora nivel medicion_id medicion_verificada_id punto_id',
      ["(51,1,'qa@example.invalid','INSUFICIENTE','CRITICO','2026-12-16 10:00:00',1.5," + alerta + ",102,14)"])
}
function ejecutar(sql) {
  const dir = mkdtempSync(join(tmpdir(), 'cloro-historial-qa-'))
  try {
    const file = join(dir, 'ficticio.sql')
    writeFileSync(file, sql)
    const result = spawnSync(process.execPath, [script, file], { encoding: 'utf8' })
    assert.equal(readFileSync(file, 'utf8'), sql, 'El respaldo debe permanecer idéntico')
    return result
  } finally { rmSync(dir, { recursive: true, force: true }) }
}
test('ensayo lógico conserva las tres lecturas previas y los vínculos de alerta', () => {
  const result = ejecutar(fixture())
  assert.equal(result.status, 0, result.stderr)
  const out = JSON.parse(result.stdout)
  assert.equal(out.mediciones, 2)
  assert.equal(out.alertas, 1)
  assert.equal(out.medicionesPreviasIntactas, 3)
  assert.equal(out.totalSimulado, 5)
  assert.equal(out.reintentoInsertadas, 0)
  assert.equal(out.erroresDeRelacion, 0)
})
test('rechaza una medición con punto ausente', () => {
  const result = ejecutar(fixture({ punto: 999 }))
  assert.notEqual(result.status, 0)
  assert.match(result.stderr, /Medición huérfana/)
})
test('rechaza una alerta cuyo identificador de medición no existe', () => {
  const result = ejecutar(fixture({ alerta: 999 }))
  assert.notEqual(result.status, 0)
  assert.match(result.stderr, /Alerta sin correspondencia/)
})
test('rechaza una clave de solicitud ya utilizada', () => {
  const result = ejecutar(fixture({ solicitud: "'qa-1'" }))
  assert.notEqual(result.status, 0)
  assert.match(result.stderr, /UNIQUE constraint failed/)
})
