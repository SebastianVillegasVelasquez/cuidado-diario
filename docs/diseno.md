# Diseño

El sistema de diseño completo, con las pantallas dibujadas, está en el
[artefacto Cuidado Diario](https://claude.ai/artifact/5SjbzVnWRqCC6iR4yWRy18) (privado). Este documento
resume lo que hace falta para programarlo.

## Principios

1. **Una pregunta por pantalla.** La alarma pregunta si ya la tomó; Hoy responde cuáles faltan.
2. **Cada color significa una cosa.** El verde es solo «Ya la tomé». Guardar no es verde.
3. **Nunca solo color.** Cada estado lleva color, icono y palabra.
4. **Todo a la vista.** Sin menús ocultos, deslizamientos ni pulsaciones largas.

## Pantallas

| Pantalla | Contenido | Acciones |
| --- | --- | --- |
| Alarma | Hora, «Es hora de la pastilla» y el nombre | Ya la tomé, Posponer 10 minutos |
| Hoy (principal) | Tomas del día en orden de hora, con su estado | Ya la tomé, Corregir (en las tomadas), Mis pastillas |
| Mis pastillas | Lista de nombre y hora | Agregar, cambiar, quitar, probar alarma, minutos para posponer |
| Agregar pastilla | Nombre, y hora con botones de más y menos | Guardar |

## Colores

| Token | Valor | Uso |
| --- | --- | --- |
| `fondo` | `#EEF3EF` | Fondo de pantalla |
| `superficie` | `#FFFFFF` | Filas y campos; texto sobre verde |
| `tinta` | `#12201A` | Texto principal; fondo de acciones neutras |
| `tinta-suave` | `#3C4A43` | Texto de apoyo |
| `borde` | `#66756D` | Contornos |
| `tomada` | `#075C33` | Ya la tomé |
| `tomada-tenue` | `#D5EADC` | Fila de una toma confirmada |
| `posponer` | `#FFB02E` | Posponer, siempre con contorno `tinta` |
| `sin-confirmar` | `#9B1C1C` | Sin confirmar; alarma que no puede sonar |

**Por qué naranja y no rojo para posponer.** Quien confunde rojo y verde no distinguiría los dos botones
más importantes. El verde oscuro y el naranja claro se diferencian también por luminosidad (4.4:1).
Además, el rojo se lee como peligro o cancelar, y posponer es una respuesta válida.

El color dinámico de Material (`dynamicColor`) va desactivado: reemplazaría estos colores por los del
fondo de pantalla del celular.

## Letra y tamaños

IBM Plex Sans (licencia OFL). Distingue 1, l e I, y su cero no lleva barra, que en «2:00» se puede leer
como un 8.

| Uso | Tamaño (sp) | Peso |
| --- | --- | --- |
| Hora en la alarma | 72 | 700 |
| Nombre de la pastilla en la alarma | 44 | 700 |
| Título | 34 | 700 |
| Botón | 30 | 700 |
| Fila y campo | 26 | 700 |
| Cuerpo (mínimo de la app) | 22 | 500 |

| Elemento | Medida (dp) |
| --- | --- |
| Alto de «Ya la tomé» en la alarma | 128 |
| Alto de los demás botones principales | 96 |
| Alto de campos y botones de más y menos | 72 |
| Separación entre botones de la alarma, y margen de pantalla | 24 |

Son alturas mínimas: crecen con la letra del sistema.

## Textos

- Trato de usted en los mensajes; primera persona en los botones de respuesta.
- El botón de posponer dice siempre los minutos.
- Hora en formato de 12 horas: «2:05 p. m.», sin partirse en dos líneas.
- «Sin confirmar», nunca «No tomada».
