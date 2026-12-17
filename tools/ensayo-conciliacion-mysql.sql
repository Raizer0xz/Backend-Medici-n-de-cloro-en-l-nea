-- MySQL 8.4. Exclusivamente para las dos copias del contenedor aislado.
-- Ejecutar mediante Ensayar-ConciliacionMySQL.ps1. El ensayo siempre hace ROLLBACK.
USE destino_qa;
DROP PROCEDURE IF EXISTS qa_ensayar_historial;
DELIMITER $$
CREATE PROCEDURE qa_ensayar_historial()
SQL SECURITY INVOKER
BEGIN
  DECLARE max_m BIGINT;
  DECLARE max_a BIGINT;
  DECLARE ronda INT DEFAULT 1;
  DECLARE nuevas_m INT;
  DECLARE nuevas_a INT;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  -- Las cifras corresponden al respaldo y destino restaurados el 16/12.
  IF (SELECT COUNT(*) FROM origen_qa.granjas) <> 3
    OR (SELECT COUNT(*) FROM origen_qa.puntos_medicion) <> 12
    OR (SELECT COUNT(*) FROM origen_qa.mediciones) <> 880
    OR (SELECT COUNT(*) FROM origen_qa.alertas) <> 4
    OR (SELECT COUNT(*) FROM destino_qa.granjas) <> 4
    OR (SELECT COUNT(*) FROM destino_qa.puntos_medicion) <> 13
    OR (SELECT COUNT(*) FROM destino_qa.mediciones) <> 5
    OR (SELECT COUNT(*) FROM destino_qa.alertas) <> 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Conteos inesperados: detener y revisar las dos copias';
  END IF;
  IF (SELECT COUNT(*) FROM information_schema.tables
      WHERE table_schema = 'destino_qa' AND table_name IN ('mediciones','alertas') AND engine = 'InnoDB') <> 2 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Se requieren tablas transaccionales InnoDB';
  END IF;

  CREATE TEMPORARY TABLE qa_previas AS SELECT * FROM destino_qa.mediciones;
  CREATE TEMPORARY TABLE qa_puntos (origen BIGINT PRIMARY KEY, destino BIGINT UNIQUE NOT NULL);
  CREATE TEMPORARY TABLE qa_mediciones (origen BIGINT PRIMARY KEY, destino BIGINT UNIQUE NOT NULL);
  CREATE TEMPORARY TABLE qa_verificadas LIKE qa_mediciones;
  CREATE TEMPORARY TABLE qa_alertas LIKE qa_mediciones;
  START TRANSACTION;

  INSERT INTO qa_puntos
    SELECT p.id, d.id FROM origen_qa.puntos_medicion p
    JOIN origen_qa.granjas g ON g.id = p.granja_id
    JOIN destino_qa.granjas gd ON CAST(gd.nombre AS BINARY) = CAST(g.nombre AS BINARY)
    JOIN destino_qa.puntos_medicion d ON d.granja_id = gd.id
      AND CAST(d.codigo AS BINARY) = CAST(p.codigo AS BINARY);
  IF (SELECT COUNT(*) FROM qa_puntos) <> 12 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Correspondencia faltante o ambigua por granja y codigo';
  END IF;
  -- No adivinar si una lectura previa coincide con una historica.
  IF EXISTS (SELECT 1 FROM origen_qa.mediciones m JOIN qa_puntos p ON p.origen=m.punto_id
     JOIN destino_qa.mediciones d ON d.punto_id=p.destino
      AND d.fecha_hora=m.fecha_hora AND d.nivel_cloro_mg_l=m.nivel_cloro_mg_l
      AND CAST(d.registrada_por AS BINARY)=CAST(m.registrada_por AS BINARY)) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Posible lectura ya existente: requiere revision';
  END IF;
  SELECT COALESCE(MAX(id),0) INTO max_m FROM destino_qa.mediciones;
  SELECT COALESCE(MAX(id),0) INTO max_a FROM destino_qa.alertas;
  INSERT INTO qa_mediciones SELECT id,max_m+ROW_NUMBER() OVER(ORDER BY id) FROM origen_qa.mediciones;
  INSERT INTO qa_verificadas SELECT origen,destino FROM qa_mediciones;
  INSERT INTO qa_alertas SELECT id,max_a+ROW_NUMBER() OVER(ORDER BY id) FROM origen_qa.alertas;

  WHILE ronda <= 2 DO
    INSERT INTO destino_qa.mediciones
      (id,punto_id,nivel_cloro_mg_l,fecha_hora,estado,direccion,registrada_por,solicitud_id,recibida_en,version)
      SELECT mm.destino, p.destino, s.nivel_cloro_mg_l, s.fecha_hora, s.estado,
        s.direccion,s.registrada_por,s.solicitud_id,UTC_TIMESTAMP(6),0
      FROM origen_qa.mediciones s
      JOIN qa_mediciones mm ON mm.origen=s.id
      JOIN qa_puntos p ON p.origen=s.punto_id
      LEFT JOIN destino_qa.mediciones d ON d.id=mm.destino
      WHERE d.id IS NULL;
    SET nuevas_m=ROW_COUNT();

    INSERT INTO destino_qa.alertas
      (id,punto_id,medicion_id,medicion_verificada_id,nivel,fecha_hora,estado,direccion,atendida,cerrada_por)
      SELECT ma.destino,p.destino,mm.destino,mv.destino,s.nivel,s.fecha_hora,
        s.estado,s.direccion,s.atendida,s.cerrada_por
      FROM origen_qa.alertas s
      JOIN qa_alertas ma ON ma.origen=s.id
      JOIN qa_puntos p ON p.origen=s.punto_id
      JOIN qa_mediciones mm ON mm.origen=s.medicion_id
      LEFT JOIN qa_verificadas mv ON mv.origen=s.medicion_verificada_id
      LEFT JOIN destino_qa.alertas d ON d.id=ma.destino
      WHERE d.id IS NULL AND (s.medicion_verificada_id IS NULL OR mv.destino IS NOT NULL);
    SET nuevas_a=ROW_COUNT();

    IF (ronda=1 AND (nuevas_m<>880 OR nuevas_a<>4))
      OR (ronda=2 AND (nuevas_m<>0 OR nuevas_a<>0)) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Insercion o reintento con conteos incorrectos';
    END IF;
    SELECT ronda AS pasada,nuevas_m AS mediciones_insertadas,nuevas_a AS alertas_insertadas;
    SET ronda=ronda+1;
  END WHILE;

  IF (SELECT COUNT(*) FROM destino_qa.mediciones)<>885
    OR (SELECT COUNT(*) FROM destino_qa.alertas)<>4
    OR (SELECT COUNT(*) FROM destino_qa.granjas)<>4
    OR (SELECT COUNT(*) FROM destino_qa.puntos_medicion)<>13 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Conteo final incorrecto';
  END IF;
  IF (SELECT COUNT(*) FROM origen_qa.mediciones s JOIN qa_mediciones mm ON mm.origen=s.id
        JOIN qa_puntos p ON p.origen=s.punto_id JOIN destino_qa.mediciones d ON d.id=mm.destino
        WHERE d.punto_id=p.destino AND d.nivel_cloro_mg_l=s.nivel_cloro_mg_l
          AND d.fecha_hora=s.fecha_hora AND CAST(d.estado AS BINARY)=CAST(s.estado AS BINARY)
          AND CAST(d.direccion AS BINARY)<=>CAST(s.direccion AS BINARY)
          AND CAST(d.registrada_por AS BINARY)<=>CAST(s.registrada_por AS BINARY)
          AND CAST(d.solicitud_id AS BINARY)<=>CAST(s.solicitud_id AS BINARY))<>880 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Diferencia en campos historicos de las mediciones';
  END IF;
  IF (SELECT COUNT(*) FROM origen_qa.alertas s JOIN qa_alertas ma ON ma.origen=s.id
      JOIN qa_puntos p ON p.origen=s.punto_id JOIN qa_mediciones mm ON mm.origen=s.medicion_id
      LEFT JOIN qa_verificadas mv ON mv.origen=s.medicion_verificada_id
      JOIN destino_qa.alertas d ON d.id=ma.destino
      JOIN destino_qa.mediciones dm ON dm.id=d.medicion_id
      LEFT JOIN destino_qa.mediciones dv ON dv.id=d.medicion_verificada_id
      WHERE d.punto_id=p.destino AND d.medicion_id=mm.destino
        AND (s.medicion_verificada_id IS NULL OR mv.destino IS NOT NULL)
        AND (d.medicion_verificada_id<=>mv.destino)
        AND dm.punto_id=d.punto_id AND (dv.id IS NULL OR dv.punto_id=d.punto_id)
        AND d.nivel=s.nivel AND d.fecha_hora=s.fecha_hora
        AND CAST(d.estado AS BINARY)=CAST(s.estado AS BINARY)
        AND CAST(d.direccion AS BINARY)=CAST(s.direccion AS BINARY)
        AND d.atendida=s.atendida AND (CAST(d.cerrada_por AS BINARY)<=>CAST(s.cerrada_por AS BINARY)))<>4 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Diferencia en alertas o relaciones';
  END IF;
  IF (SELECT COUNT(*) FROM qa_previas o JOIN destino_qa.mediciones d ON d.id=o.id
      WHERE SHA2(CAST(JSON_ARRAY(o.id,o.punto_id,o.nivel_cloro_mg_l,o.fecha_hora,o.estado,o.direccion,
        o.registrada_por,o.solicitud_id,o.recibida_en,o.version,o.temperatura_agua_c,o.temperatura_ambiente_c,
        o.humedad_porcentaje,o.latitud,o.longitud,o.precision_gps_metros,o.instrumento,o.metodo,o.observaciones,o.tipo_cloro) AS CHAR),256)
        = SHA2(CAST(JSON_ARRAY(d.id,d.punto_id,d.nivel_cloro_mg_l,d.fecha_hora,d.estado,d.direccion,
        d.registrada_por,d.solicitud_id,d.recibida_en,d.version,d.temperatura_agua_c,d.temperatura_ambiente_c,
        d.humedad_porcentaje,d.latitud,d.longitud,d.precision_gps_metros,d.instrumento,d.metodo,d.observaciones,d.tipo_cloro) AS CHAR),256))<>5 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Las cinco mediciones anteriores deben quedar intactas';
  END IF;
  SELECT 880 AS mediciones_historicas,5 AS previas_intactas,885 AS total_ensayado,
    4 AS alertas_verificadas,0 AS reintentos_insertados;
  ROLLBACK;
  SELECT COUNT(*) AS mediciones_destino_despues_rollback FROM destino_qa.mediciones;
  SELECT COUNT(*) AS alertas_destino_despues_rollback FROM destino_qa.alertas;
END$$
DELIMITER ;
CALL qa_ensayar_historial();
DROP PROCEDURE qa_ensayar_historial;
