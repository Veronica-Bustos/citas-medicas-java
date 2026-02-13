-- ** Consultas de ejemplo **
-- 1. Listar todas las citas de un paciente específico con detalles completos
SELECT 
    c.id_cita,
    c.fecha_hora,
    c.duracion_minutos,
    c.estado,
    c.motivo,
    c.costo,
    CONCAT(p.nombre, ' ', p.apellido) AS paciente,
    CONCAT(m.nombre, ' ', m.apellido) AS medico,
    e.nombre_especialidad,
    h.nombre_hospital,
    h.direccion AS hospital_direccion,
    sm.nombre_seguro,
    sm.numero_poliza
FROM citas c
JOIN pacientes p ON c.id_paciente = p.id_paciente
JOIN medicos m ON c.id_medico = m.id_medico
JOIN especialidades e ON c.id_especialidad = e.id_especialidad
JOIN hospitales h ON c.id_hospital = h.id_hospital
LEFT JOIN seguros_medicos sm ON p.id_paciente = sm.id_paciente AND sm.activo = true
WHERE p.id_paciente = 1
ORDER BY c.fecha_hora ASC;

-- 2. Obtener disponibilidad de médicos para un día y especialidad específica
SELECT 
    m.id_medico,
    CONCAT(m.nombre, ' ', m.apellido) AS medico,
    e.nombre_especialidad,
    h.nombre_hospital,
    mh.dia_semana,
    mh.hora_inicio,
    mh.hora_fin,
    mh.consultorio,
    COUNT(c.id_cita) AS citas_programadas
FROM medicos m
JOIN medico_especialidad me ON m.id_medico = me.id_medico
JOIN especialidades e ON me.id_especialidad = e.id_especialidad
JOIN medico_hospital mh ON m.id_medico = mh.id_medico
JOIN hospitales h ON mh.id_hospital = h.id_hospital
LEFT JOIN citas c ON m.id_medico = c.id_medico 
    AND h.id_hospital = c.id_hospital 
    AND DATE(c.fecha_hora) = '2025-11-25'
    AND c.estado IN ('pendiente', 'confirmada')
WHERE e.nombre_especialidad = 'Cardiología'
AND mh.dia_semana = 'lunes'
GROUP BY m.id_medico, mh.id_hospital, mh.dia_semana, mh.hora_inicio
HAVING citas_programadas < 10  -- Límite de 10 citas por horario
ORDER BY mh.hora_inicio;

-- 3. Historial completo de cambios para una cita específica
SELECT 
    hc.id_historial,
    hc.fecha_modificacion,
    hc.estado_anterior,
    hc.estado_nuevo,
    hc.notas_cambio,
    c.motivo AS motivo_cita,
    CONCAT(p.nombre, ' ', p.apellido) AS paciente,
    CONCAT(m.nombre, ' ', m.apellido) AS medico
FROM historial_citas hc
JOIN citas c ON hc.id_cita = c.id_cita
JOIN pacientes p ON c.id_paciente = p.id_paciente
JOIN medicos m ON c.id_medico = m.id_medico
WHERE hc.id_cita = 1
ORDER BY hc.fecha_modificacion DESC;

-- 4. Pacientes con seguros médicos activos y sus próximas citas
SELECT 
    p.id_paciente,
    CONCAT(p.nombre, ' ', p.apellido) AS paciente,
    p.telefono AS telefono_paciente,
    sm.nombre_seguro,
    sm.numero_poliza,
    sm.vigencia_hasta,
    c.id_cita,
    c.fecha_hora AS proxima_cita,
    c.estado AS estado_cita,
    e.nombre_especialidad,
    h.nombre_hospital
FROM pacientes p
JOIN seguros_medicos sm ON p.id_paciente = sm.id_paciente AND sm.activo = true
LEFT JOIN citas c ON p.id_paciente = c.id_paciente 
    AND c.fecha_hora >= CURDATE()
    AND c.estado IN ('pendiente', 'confirmada')
LEFT JOIN especialidades e ON c.id_especialidad = e.id_especialidad
LEFT JOIN hospitales h ON c.id_hospital = h.id_hospital
WHERE sm.vigencia_hasta >= CURDATE()
ORDER BY p.nombre, c.fecha_hora ASC
LIMIT 10;

-- 5. Reporte de productividad médica (citas completadas por médico)
SELECT 
    m.id_medico,
    CONCAT(m.nombre, ' ', m.apellido) AS medico,
    e.nombre_especialidad,
    COUNT(c.id_cita) AS total_citas,
    SUM(CASE WHEN c.estado = 'completada' THEN 1 ELSE 0 END) AS citas_completadas,
    SUM(CASE WHEN c.estado = 'no_asistio' THEN 1 ELSE 0 END) AS citas_no_asistidas,
    AVG(c.costo) AS promedio_costo,
    SUM(c.costo) AS total_ingresos
FROM medicos m
JOIN medico_especialidad me ON m.id_medico = me.id_medico AND me.principal = true
JOIN especialidades e ON me.id_especialidad = e.id_especialidad
LEFT JOIN citas c ON m.id_medico = c.id_medico 
    AND c.fecha_hora >= '2025-11-01' 
    AND c.fecha_hora <= '2025-11-30'
GROUP BY m.id_medico, e.id_especialidad
ORDER BY total_ingresos DESC;

-- 6. Buscar pacientes por nombre o email con sus seguros activos
SELECT 
    p.id_paciente,
    CONCAT(p.nombre, ' ', p.apellido) AS paciente_completo,
    p.email,
    p.telefono,
    p.fecha_nacimiento,
    TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) AS edad,
    GROUP_CONCAT(
        CONCAT(sm.nombre_seguro, ' (', sm.numero_poliza, ')') 
        SEPARATOR ', '
    ) AS seguros_activos
FROM pacientes p
LEFT JOIN seguros_medicos sm ON p.id_paciente = sm.id_paciente AND sm.activo = true
WHERE p.nombre LIKE '%Ana%' 
   OR p.apellido LIKE '%Hernández%'
   OR p.email LIKE '%ana%'
GROUP BY p.id_paciente
ORDER BY p.nombre, p.apellido;

-- 7. Citas para hoy por hospital con capacidad disponible
SELECT 
    h.id_hospital,
    h.nombre_hospital,
    COUNT(c.id_cita) AS citas_hoy,
    SUM(CASE WHEN c.estado IN ('pendiente', 'confirmada') THEN 1 ELSE 0 END) AS citas_activas,
    SUM(CASE WHEN c.estado = 'completada' THEN 1 ELSE 0 END) AS citas_completadas,
    (SELECT COUNT(*) FROM medico_hospital WHERE id_hospital = h.id_hospital) AS medicos_disponibles,
    ROUND((SUM(CASE WHEN c.estado IN ('pendiente', 'confirmada') THEN 1 ELSE 0 END) / 
          (SELECT COUNT(*) FROM medico_hospital WHERE id_hospital = h.id_hospital) * 100), 2) AS porcentaje_ocupacion
FROM hospitales h
LEFT JOIN citas c ON h.id_hospital = c.id_hospital 
    AND DATE(c.fecha_hora) = CURDATE()
GROUP BY h.id_hospital
HAVING citas_activas < 50  -- Umbral de capacidad
ORDER BY porcentaje_ocupacion ASC;
