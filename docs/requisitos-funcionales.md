# Requisitos funcionales

Prioridad: **MVP** o **Fase 2**.

## Lista de pastillas

| ID | Requisito | Prioridad |
| --- | --- | --- |
| RF-01 | Agregar una pastilla con nombre y hora. Los dos datos son obligatorios. | MVP |
| RF-02 | Ver la lista de pastillas ordenada por hora. | MVP |
| RF-03 | Cambiar el nombre o la hora de una pastilla. La alarma se reprograma al guardar. | MVP |
| RF-04 | Quitar una pastilla, con una pregunta de confirmación. Sus tomas ya registradas hoy se conservan. | MVP |
| RF-05 | Cada pastilla se repite todos los días a la misma hora. | MVP |

**Criterios de aceptación**

- Con pastillas a las 2:00, 4:00 y 6:00 p. m., suenan tres alarmas independientes.
- Si se agrega a las 3:00 p. m. una pastilla de las 2:00 p. m., la primera alarma es mañana y hoy no
  aparece como «Sin confirmar».
- No se puede guardar un nombre vacío. El mensaje dice qué falta.

## Alarma

| ID | Requisito | Prioridad |
| --- | --- | --- |
| RF-06 | A la hora de la toma se abre una pantalla completa si el celular está bloqueado o con la pantalla apagada. Si se está usando otra app, aparece un aviso emergente con las mismas dos respuestas. Si Cuidado Diario está abierta, también se abre la pantalla completa: el aviso taparía el nombre de la pastilla. | MVP |
| RF-07 | La pantalla muestra la hora, el nombre de la pastilla y dos botones: «Ya la tomé» y «Posponer». | MVP |
| RF-08 | El sonido empieza suave y sube hasta el máximo de la alarma. | MVP |
| RF-09 | Una voz en español dice la hora y el nombre de la pastilla, y lo repite mientras suena. | MVP |
| RF-10 | «Ya la tomé» apaga la alarma y registra la toma con la hora en que se confirmó. | MVP |
| RF-11 | «Posponer» apaga la alarma y la vuelve a sonar a los 10 minutos. En la configuración se puede cambiar a 15; no hay otros valores. | MVP |
| RF-12 | Una toma se puede posponer 3 veces como máximo (D-1). En el último aviso ya no aparece «Posponer». | MVP |
| RF-13 | Si nadie responde en 3 minutos, la alarma se pospone sola (D-2). Agotadas las posposiciones, la toma queda «Sin confirmar». | MVP |
| RF-14 | Si dos pastillas coinciden en la hora, se muestran una después de otra. Cada una se confirma por separado. | MVP |

La duración se elige en la configuración y no en la alarma: así la pantalla tiene siempre dos botones y
no obliga a decidir entre tres con el sonido encima.

**Lo que dice la voz**

> Son las dos de la tarde. Es hora de la pastilla: Vitamina D.

Con la una se usa el singular: «Es la una de la tarde».

**Criterios de aceptación**

- Con el celular bloqueado y la pantalla apagada, la pantalla se enciende y muestra la alarma sin
  desbloquear.
- Si se está usando otra app, la alarma suena y aparece un aviso emergente con «Ya la tomé» y «Posponer».
  Al tocarlo se abre la pantalla completa.
- Si no hay voz en español instalada, el sonido funciona igual.
- Al posponer a las 2:03 p. m., vuelve a sonar a las 2:13 p. m.
- El botón Atrás no apaga la alarma.

## Historia del día

| ID | Requisito | Prioridad |
| --- | --- | --- |
| RF-15 | La pantalla principal muestra todas las tomas de hoy con su estado. | MVP |
| RF-16 | Cada toma confirmada muestra la hora en que se tomó: «Tomada a las 2:05 p. m.». | MVP |
| RF-17 | Una toma pendiente, pospuesta o sin confirmar se puede marcar como tomada desde la historia, a partir de 60 minutos antes de su hora (D-3). Su alarma ya no suena. | MVP |
| RF-18 | Una confirmación hecha por error se puede deshacer, con una pregunta de confirmación. | MVP |
| RF-19 | A medianoche empieza un día nuevo. Los días anteriores se guardan, pero no se muestran. | MVP |

**Estados de una toma**

```mermaid
stateDiagram-v2
    [*] --> Pendiente
    Pendiente --> Sonando: llega la hora
    Pendiente --> Tomada: se marca antes
    Sonando --> Tomada: Ya la tomé
    Sonando --> Pospuesta: Posponer, o 3 min sin respuesta
    Pospuesta --> Sonando: 10 o 15 min
    Pospuesta --> Tomada: se marca antes
    Sonando --> SinConfirmar: último aviso sin respuesta
    SinConfirmar --> Tomada: se marca después
    Tomada --> SinConfirmar: deshacer, hora ya pasada
    Tomada --> Pendiente: deshacer, hora por venir
```

Una toma pospuesta que cruza la medianoche sigue perteneciendo al día en que estaba programada.

## Confianza en la alarma

| ID | Requisito | Prioridad |
| --- | --- | --- |
| RF-20 | Un botón «Probar alarma» la hace sonar como sonará de verdad, sin registrar una toma. | MVP |
| RF-21 | Si falta un permiso que impide que la alarma suene o se vea, la pantalla principal lo avisa y lleva al ajuste. | MVP |

## Condiciones médicas

| ID | Requisito | Prioridad |
| --- | --- | --- |
| RF-22 | Agregar a una pastilla una nota corta, por ejemplo «En ayunas» o «Después del desayuno». Se ve y se oye en la alarma. | Fase 2 |
| RF-23 | Agregar un recordatorio de medirse la presión antes, con la indicación escrita tal como la dio el médico. | Fase 2 |
| RF-24 | Responder «Hoy no la tomo» en las pastillas que tengan una condición. Queda registrado como un estado propio. | Fase 2 |

Reglas para esta fase:

- **La app no trae umbrales.** Un valor como 120 no es general: lo define el médico para cada persona y
  se copia de su indicación.
- **La app muestra la indicación, no la evalúa.** No dice «puede tomarla» ni «no la tome» a partir de una
  medición.
- RF-24 es necesario si existe RF-23: sin esa respuesta, quien sigue la indicación de no tomarla solo
  podría posponer o mentir.
