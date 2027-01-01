# Inicio Fácil — instrucciones de desarrollo

## Seguridad
Trabajar exclusivamente en desarrollo-v2. No modificar main, fusionar, publicar releases ni ejecutar workflows de publicación sin autorización expresa. Revisar triggers de CI antes de compilar remotamente. Conservar identificador, firma, preferencias, PIN, favoritos, orden y URL de Juegos. No exponer secretos ni datos personales. Probar migración y rollback antes de publicar. No instalar pruebas en el teléfono de producción sin permiso.

## Método
Consultar SEGUIMIENTO.md antes de trabajar. Ejecutar bloques pequeños, revisar código existente antes de cambiarlo, reutilizar funciones, evitar dependencias innecesarias. Planificar en Instant; elegir el modelo más económico disponible y esfuerzo bajo para cambios simples, medio para lógica/UI y alto solo para migraciones o problemas complejos. No asumir que una tarea funciona sin pruebas. Actualizar estado, archivos afectados, pruebas, incidencias y commit en seguimiento. No iniciar implementación hasta autorización.

## Diseño
Interfaz principal moderna, tarjetas grandes redondeadas en dos columnas, iconos blancos sobre colores. Fecha, reloj grande independiente del tamaño de texto, tiempo. Scroll vertical de toda la pantalla de inicio. Ajustes fijo como última tarjeta. Cabeceras secundarias fijas con título izquierda y Volver con flecha, fondo y estilo común a derecha. Indicador animado de doble flecha y texto Desliza hacia abajo sin fondo blanco, solo si queda contenido, en inicio, favoritos y agenda.
Favoritos: seis inicialmente visibles según pantalla, dos columnas, foto independiente del nombre, dos líneas máximo, alias en mayúsculas sin alterar agenda. Tarjeta abre confirmación con foto, nombre completo, Videollamada verde (WhatsApp) y Llamar azul. Todos los contactos arriba; Marcar número al final. Agenda propia alfabética con buscador, fotos, nombres originales e icono teléfono azul, fila abre confirmación.
Marcador: título Marcar, Volver, teclado grande, número en una línea con tamaño adaptativo, Borrar a derecha dentro del campo; toque borra dígito, pulsación larga limpia todo; Llamar azul deshabilitado si vacío.
Ajustes compactos para administrador salvo botón grande de prueba. Menú definitivo: Accesos directos, Contactos favoritos, Tamaño del texto, Velocidad de pulsación, Indicador de desplazamiento, Información meteorológica, Cambiar PIN, Permisos, Ajustes de Android, Información y actualizaciones. Detalles y aceptación en SEGUIMIENTO.md. No inventar funciones ni cambiar decisiones sin consultar.
