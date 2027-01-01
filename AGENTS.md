# Inicio Fácil — instrucciones de desarrollo

## Seguridad
Trabajar exclusivamente en desarrollo-v2. No modificar main, fusionar, publicar releases ni ejecutar workflows de publicación sin autorización expresa. Revisar triggers de CI antes de compilar remotamente. Conservar identificador, firma, preferencias, PIN, favoritos, orden y URL de Juegos. No exponer secretos ni datos personales. Probar migración y rollback antes de publicar. No instalar pruebas en el teléfono de producción sin permiso.

## Método
Consultar SEGUIMIENTO.md antes de trabajar. Ejecutar bloques pequeños, revisar código existente antes de cambiarlo, reutilizar funciones, evitar dependencias innecesarias. Planificar en Instant; elegir el modelo más económico disponible y esfuerzo bajo para cambios simples, medio para lógica/UI y alto solo para migraciones o problemas complejos. No asumir que una tarea funciona sin pruebas. Actualizar estado, archivos afectados, pruebas, incidencias y commit en seguimiento. No iniciar implementación hasta autorización.

## Diseño aprobado
La referencia visual vigente es el boceto aprobado de pantalla de inicio documentado en SEGUIMIENTO.md y en la conversación «Mejorar launcher móvil». No sustituirla por la cuadrícula anterior de mosaicos grandes de color sólido.

Inicio: el fondo claro del boceto ocupa toda la pantalla del teléfono; el marco oscuro exterior de la demostración no se reproduce dentro de la app (aclaración del usuario tras probar #35). Se muestran fecha, reloj grande y tiempo (icono, temperatura y descripción). Los accesos van en dos columnas de tarjetas blancas con iconos lineales blancos sobre cuadros de color, etiquetas oscuras, sin iconos originales por defecto; Llamar azul y WhatsApp verde. Orden por defecto del boceto: Llamar, WhatsApp, Cámara, Fotos, Internet, Juegos; accesos adicionales después. Conservar las personalizaciones guardadas. El contenido de Inicio se desplaza verticalmente. El indicador doble animado «Desliza hacia abajo» aparece sin fondo propio y solo si queda contenido desplazable. Ajustes permanece como última tarjeta.

Favoritos: dos columnas, seis inicialmente visibles según el dispositivo, foto independiente del nombre, altura estable, máximo dos líneas; alias en mayúsculas sin alterar la agenda. Desplazamiento vertical y todos los contactos arriba. La tarjeta abre confirmación con foto y nombre completo, Videollamada verde vía WhatsApp (sin mostrar la marca) y Llamar azul. Marcar número al final.

Agenda propia alfabética con buscador, fotos, nombres originales e icono de teléfono azul a la derecha; la fila abre confirmación. Marcador: título Marcar, Volver, teclado grande, número en una línea con tamaño adaptativo y Borrar dentro del campo a la derecha; toque borra un dígito, pulsación larga limpia todo; Llamar azul deshabilitado si está vacío.

Cabeceras secundarias fijas con título a la izquierda y Volver con flecha a la derecha, estilo común. Ajustes compactos para administrador salvo botón grande de prueba. Menú definitivo: Accesos directos, Contactos favoritos, Tamaño del texto, Velocidad de pulsación, Indicador de desplazamiento, Información meteorológica, Cambiar PIN, Permisos, Ajustes de Android, Información y actualizaciones. Para criterios restantes consultar SEGUIMIENTO.md. No inventar funciones ni cambiar decisiones sin consultar.