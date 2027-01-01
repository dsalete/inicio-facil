# Seguimiento — Inicio Fácil v2
Diseño aprobado. Implementación autorizada; publicación y fusión requieren autorización expresa. Rama exclusiva: desarrollo-v2. No publicar ni fusionar main. Planificar en Instant; esfuerzo B=bajo, M=medio, A=alto, modelo más económico disponible. Todas las tareas sin marcar están pendientes de implementación o verificación. Registrar por tarea commit, pruebas y resultado antes de marcarla.

## Preparación
- [x] P01 Crear rama desarrollo-v2 desde main.
- [x] P02 Incorporar AGENTS.md.
- [ ] P03 Verificar baseline, firma, identificador, triggers de publicación y estrategia de recuperación (M).
- [ ] P04 Inventariar preferencias y comportamiento existente; verificar compilación de referencia sin publicar (M).

## Diseño aprobado — tareas originales
- [ ] 01 Estilo moderno: tarjetas redondeadas, dos columnas, iconos blancos sobre colores (M).
- [ ] 02 Fecha encima del reloj (B).
- [ ] 03 Reloj grande independiente del ajuste de texto (B).
- [ ] 04 Tiempo con icono, temperatura y descripción; conservar detalle al pulsar (M).
- [ ] 05 Inicio con scroll vertical, sin paginación (M).
- [ ] 06 Ajustes siempre última tarjeta (B).
- [ ] 07 Volver conspicuo con flecha, texto y fondo común (B).
- [ ] 08 Favoritos: seis inicialmente visibles según dispositivo, dos columnas (M).
- [ ] 09 Foto independiente del nombre, altura estable, máximo dos líneas sin solapamiento (M).
- [ ] 10 Scroll de favoritos; Todos los contactos arriba (M).
- [ ] 11 Confirmación al pulsar tarjeta o fila de agenda, foto y nombre completo (M).
- [ ] 12 Videollamada verde vía WhatsApp sin mostrar marca; verificar intent, números y ausencia de WhatsApp (M).
- [ ] 13 Llamar azul; coherencia del icono teléfono en inicio y agenda (M).
- [ ] 14 Marcar número al final de favoritos (B).
- [ ] 15 Agenda propia alfabética con búsqueda, fotos y nombres originales (M).
- [ ] 16 Cabecera de inicio incluida en scroll (B).
- [ ] 17 Título secundario izquierda, Volver derecha (B).
- [ ] 18 Doble flecha animada y texto Desliza hacia abajo, solo si queda contenido (M).
- [ ] 19 Alias de favorito editable sin alterar agenda (M).
- [ ] 20 Alias o nombre de favorito en mayúsculas (B).
- [ ] 21 Quitar etiqueta WhatsApp de confirmación (B).
- [ ] 22 Icono teléfono azul a derecha de fila de agenda (B).
- [ ] 23 Indicador sin fondo blanco (B).
- [ ] 24 Cabeceras secundarias fijas (M).
- [ ] 25 Ajustes compactos para administrador (M).
- [ ] 26 Conservar botón grande de prueba de pulsaciones (B).
- [ ] 27 Selector automático de apps instaladas lanzables, multiselección, orden alfabético (M).
- [ ] 28 Ordenación por arrastre en cuadrícula, sin flechas (M).
- [ ] 29 Buscador de aplicaciones (B).
- [ ] 30 Biblioteca de iconos personalizables (M).
- [ ] 31 Paleta de colores (B).
- [ ] 32 Nombre visible editable (B).
- [ ] 33 Opción icono original (M).
- [ ] 34 Coherencia de colores de acciones (B).
- [ ] 35 Vista previa y restablecimiento de acceso (M).
- [ ] 36 Marcador propio, título Marcar y Volver (M).
- [ ] 37 Teclado grande 1–9,*0#, botón azul Llamar deshabilitado vacío (M).
- [ ] 38 Borrar dentro del campo a derecha, icono y texto (B).
- [ ] 39 Número siempre en una línea (B).
- [ ] 40 Reducir tamaño del número automáticamente para encajar (M).
- [ ] 41 Toque Borrar elimina último dígito; pulsación larga limpia todo (M).

## Ajustes — ampliaciones aprobadas
- [ ] 42 Menú definitivo de diez apartados: Personalización (Accesos directos, Contactos favoritos, Tamaño del texto), Accesibilidad (Velocidad de pulsación, Indicador de desplazamiento), Configuración (Información meteorológica, Cambiar PIN, Permisos), Sistema (Ajustes de Android, Información y actualizaciones). Cabecera común (M).
- [ ] 43 Accesos directos en dos columnas como Inicio; tirador arriba izquierda, lápiz arriba derecha, arrastre horizontal y vertical, reordenación automática; Ajustes fijo último. Eliminar solo dentro de edición, rojo y confirmación; no desinstalar (M).
- [ ] 44 Añadir acceso directo: apps instaladas, página web o funciones propias. URL editable y botón Probar enlace; conservar URL de Juegos existente. Sin apartado Juegos independiente (M).
- [ ] 45 Favoritos en dos columnas como pantalla real; tirador arriba izquierda y lápiz arriba derecha; arrastre real, scroll, selección múltiple de agenda con búsqueda; foto original, alias editable, quitar en edición con confirmación; sin límite artificial (M).
- [ ] 46 Tamaño del texto: deslizador compacto, vista previa Inicio y favoritos, guardado automático, restablecer. Afecta textos de usuario, no ajustes, reloj, iconos ni fotos; rango orientativo 80–150%, validar dispositivo (M).
- [ ] 47 Velocidad de pulsación: conservar lógica y valores existentes, deslizador compacto tortuga izquierda/liebre derecha, intervalo discreto en segundos, botón grande, contadores aceptadas/ignoradas y reiniciar; aplicar al marcador (M).
- [ ] 48 Indicador de desplazamiento: interruptor único activado por defecto para Inicio, Favoritos y Agenda; animación suave, desaparece al final (M).
- [ ] 49 Meteorología: mostrar/ocultar, ubicación automática del teléfono por defecto, localidad fija alternativa, Celsius, Open-Meteo, actualización automática, detalle al pulsar; sin localidad en inicio (M).
- [ ] 50 Cambiar PIN: actual, nuevo y repetición, mantener protección sin desactivar; verificar restricciones actuales (B).
- [ ] 51 Permisos: estados reales verde/rojo, explicación, solicitar solo faltantes y necesarios, abrir ajustes Android y refrescar al volver (M).
- [ ] 52 Ajustes Android: Wi-Fi, Bluetooth, pantalla, sonido, batería, aplicaciones, accesibilidad, cambiar launcher mostrando actual y selector oficial directo, abrir todos; validar intents según versión/fabricante (M).
- [ ] 53 Información y actualizaciones unificadas: icono real, versión, estado, búsqueda manual, última comprobación, auto activado por defecto cada 12 h, historial/novedades, descarga e instalación según permisos; conservar sistema GitHub sin enlace visible al repositorio (M).
- [ ] 54 Información técnica: compilación, fecha publicación, modelo, Android, copiar diagnóstico sin PIN, contactos, teléfonos ni datos personales (B).

- [ ] 60 Apariencia: apartado en Personalización; fondo y acento configurables, paleta y color personalizado, vista previa, guardado automático, contraste legible, restablecer originales. Conservar colores individuales de accesos. (M)

## Integración y publicación
- [ ] 55 Migrar preferencias sin perder PIN, favoritos, orden, accesos, URL, ajustes ni datos existentes; conservar firma e identificador; probar actualización sobre copia de versión estable (A).
- [ ] 56 Pruebas UI: tamaños de pantalla y texto, scroll, nombres largos, arrastre, persistencia tras reinicio, permisos denegados, navegación y accesibilidad (M).
- [ ] 57 Pruebas funcionales: llamadas y vídeo con autorización, marcador, meteorología sin red/ubicación, actualizador sin publicar, PIN y launcher (M).
- [ ] 58 Verificar compilación de prueba aislada, sin release ni instalación en teléfono de producción; preparar recuperación compatible con datos y restricciones de downgrade (A).
- [ ] 59 Presentar resultados y solicitar autorización expresa antes de fusionar o publicar; validar actualización final (M).

## Dependencias
P03–P04 antes de implementación. 01/07/17/24 antes de pantallas. 19/20/45 junto con 08–11. 27–35 junto con 43–44. 36–41 junto con 47. 55 durante todo el desarrollo y antes de 56–58. 59 solo tras pruebas y autorización.

## Registro
- Diseño aprobado; no se ha compilado ni validado en dispositivo. No marcar tareas por mera existencia parcial de código.
- Los valores de ejemplo de los bocetos no son datos reales ni restricciones definitivas.

- Validación de referencia: ejecución 53144268428, versión 1.0.8, compilación y firma correctas, publicación omitida. P03 y P04 parcialmente verificadas; falta inventario de preferencias y recuperación. Sin pruebas en dispositivo.

## Inventario de preferencias verificado en Prefs.kt
Almacén privado SharedPreferences inicio. Mantener claves y tipos: pin (String), show_<id> (Boolean), text_size (Int 0/1/2), debounce_ms (Long, milisegundos), games_url (String), update_auto (Boolean), update_last_check (Long), tile_order (String CSV), custom_apps (JSON con pkg/label), contacts (JSON con id/name/number), weather (String JSON), lat/lon (Long bits Double), game_icon_stamp (String).
Migración propuesta: añadir claves nuevas sin borrar las anteriores; alias opcional por contacto, metadatos de accesos separados, tamaño porcentual nuevo con equivalencia de los tres valores antiguos tras revisar UI. Mantener URL de Juegos y orden. No cambiar identificador ni firma. No registrar valores personales. Probar lectura de datos antiguos y escritura compatible. Los lectores JSON actuales silencian excepciones: no sobrescribir datos si la lectura falla. Recuperación: conservar APK estable y preparar compilación de código estable con versionCode superior si es necesario revertir; verificar compatibilidad de datos antes de instalar. No se ha probado aún actualización real ni recuperación.

- Compilación 11 (53155625095): éxito, APK guardado, publicación omitida. Protección de listas y preferencia scroll_hint implementadas; falta aviso de error y pruebas reales.
- Inicio: fecha encima del reloj y scroll (37a7058), indicador animado (c570d0f); Ajustes: cabecera fija (e413b20). Pendientes validaciones de compilación y dispositivo.
- Compilación 31 (53175436423): falló en `app/build.gradle.kts` por referencia sin resolver `java.time.Instant` al generar la fecha de compilación.
- Corrección en commit 8bb94ad: import explícito `java.time.Instant` y uso `Instant.now()`.
- Compilación 32 (53175695471) sobre commit 8bb94ad: Gradle finalizó correctamente; APK guardado como artefacto de Actions; paso de publicación omitido en `desarrollo-v2`. Sin instalación en el teléfono de producción.

## Auditoría de implementación — 1 de enero de 2027
Revisión estática de la rama desarrollo-v2 en el commit 3db7a7b. Los cambios descritos abajo se encuentran en código, pero no se marcan como terminados hasta verificar su comportamiento en el dispositivo. Las casillas de las tareas 01–54 y 60 continúan pendientes de esa validación y de revisar los criterios completos.

- Inicio, favoritos, agenda, marcador, personalización de accesos, meteorología, PIN, permisos, ajustes Android y actualizaciones tienen pantallas o lógica implementada en la rama. Las llamadas, videollamadas, permisos, navegación real y estados de red siguen sin prueba en el teléfono.
- Tarea 48: la preferencia del indicador existía y se aplicaba en Inicio, pero faltaba en Favoritos y Agenda. Commit 3db7a7b añade a ambas pantallas el mismo indicador animado, visible solo si queda contenido desplazable y controlado por la preferencia única. La compilación de ese cambio está pendiente.
- Tarea 46 parcialmente implementada: el deslizador ofrece Pequeño/Normal/Grande (valores aproximados 85/100/120%), y la vista previa muestra tarjetas de ejemplo. Falta el rango porcentual acordado y vista previa real de Inicio y favoritos; los nombres de favoritos tampoco usan ese escalado.
- Tarea 30 parcialmente implementada: se puede editar el emoji y elegir el icono original, pero no hay una biblioteca de iconos con búsqueda/selección.
- Tarea 08 pendiente de validación visual: la cuadrícula usa tarjetas de altura fija y desplazamiento; los campos perPage/page no intervienen en el diseño. Comprobar el número visible en la pantalla de la madre y otros tamaños/orientaciones.
- Tareas 55 y 58: no se ha probado actualización sobre copia de la versión estable ni recuperación/downgrade. El identificador de aplicación se mantiene en com.familia.inicio y la firma de Actions se configura con los secretos existentes; la compatibilidad real de datos y clave aún requiere comprobación.
- Tareas 56–57: faltan pruebas en dispositivo de diseños, persistencia, permisos, llamadas, WhatsApp, clima sin red y actualizador. No se ha instalado esta compilación en el teléfono de producción.
- Tarea 52: los accesos a Android usan intents de Ajustes, incluido selector de launcher; falta confirmar el flujo y mostrar cuál es el launcher actual.
- Compilación 33 (53177337003), commit 3db7a7b: éxito; APK guardado como artefacto de Actions (881 KB); publicación omitida. Incluye el indicador de desplazamiento en Favoritos y Agenda. Sin instalación en el teléfono de producción.

- 01/01/2027: verificadas ejecuciones 19 (53157519762) y 34 (53180262312): éxito, firma preparada, APK guardado y publicación omitida. El usuario informa de discrepancia visual en el emulador Mac. Bloqueo de validación visual: falta captura y comparación con diseño aprobado; no dar por validadas tareas UI ni modificar diseño a ciegas. Sin prueba física ni publicación. Pausar avance automático hasta disponer de evidencia visual.

- 01/01/2027: tras comparar la captura del emulador con el boceto aprobado, se corrigió la composición de Inicio en los commits ed8a4e1 y d693ee4: fondo exterior oscuro, tarjeta clara con fecha/hora/clima integrados, clima fuera de la cuadrícula, tarjetas blancas e iconos en bloques de color. Compilación 35 (53192376641), commit d693ee4, rama desarrollo-v2: éxito; APK guardado como artefacto de Actions (905 KB), publicación omitida. Pendiente instalarlo en el emulador y revisar la captura antes de marcar las tareas visuales como validadas.

- 01/01/2027: captura real de #35 confirmó que el APK se instaló al corregir la extensión .apk, pero persistían márgenes oscuros, iconos originales y fondo crema en pantallas internas. Commit d3413e6: fondo claro a ancho completo y barras coherentes, iconos lineales y orden inicial según boceto (preservando personalizaciones), indicador inferior sin banda crema, clima pulsable, paleta común de Llamar/Contactos/Marcar/Tiempo/Ajustes y cabeceras secundarias. Compilación 36 (53196328010): éxito y artefacto inicio-facil-apk generado; publicación omitida. Pendiente cotejo visual en emulador de todas las pantallas con sus bocetos originales; no se marcan validadas ni se publica producción. Las imágenes originales de las pantallas secundarias no se han recuperado, solo sus decisiones textuales.
