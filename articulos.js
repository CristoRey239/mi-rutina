// Artículos de Aprende. Solo contenido: la pantalla los dibuja en index.html (renderArticulo).
// Para agregar uno, copia la forma de los demás. En los textos sirven **negrita**, *cursiva* y [enlace](https://…).
// contenido: texto · {lista} · {pasos} · {tabla:{cab, filas}} · {cita} · {datos} · {preguntas} · {calculadora:'gtg'} · {faseActual:true} · {copiar:'prompt'|'ejemplo'|'ajuste'}
// Una sección con "abierta" se ve siempre completa; las demás se despliegan al tocarlas.
window.ARTICULOS = [
  {
    "id": "atr",
    "titulo": "¿Qué es ATR?",
    "resumen": "Acumular, transformar, realizar",
    "bajada": "Una forma de ordenar tu plan en bloques.",
    "simple": "Primero juntas base, después la conviertes en fuerza para tus elementos y al final bajas la carga para rendir. ATR son las iniciales de Acumulación, Transformación y Realización.",
    "fuentes": "Issurin (2010), *Sports Medicine* 40(3), [DOI](https://doi.org/10.2165/11319770-000000000-00000) · Issurin (2016), *Sports Medicine* 46(3), [DOI](https://doi.org/10.1007/s40279-015-0425-5) · Kiely (2010), carta crítica, *Sports Medicine* 40(9), [DOI](https://doi.org/10.2165/11535130-000000000-00000) · Mølmen y otros (2019), *Open Access Journal of Sports Medicine* 10, [DOI](https://doi.org/10.2147/OAJSM.S180408). Consultadas en PubMed. Las duraciones, series y descargas del ejemplo son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver en qué bloque estoy",
      "ir": "plan"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Un plan largo se divide en bloques de pocas semanas. Cada bloque se dedica a pocas cosas y prepara el siguiente. A ese plan completo se le llama **macrociclo**, y a cada bloque, **mesociclo**.",
          {
            "lista": [
              "**Acumulación (2 a 6 semanas).** Harto volumen, es decir, muchas series en total, con intensidad moderada. Buscas músculo, fuerza general y técnica en versiones fáciles.",
              "**Transformación (2 a 4 semanas).** Menos series y más difíciles. Trabajas la versión del elemento que quieres lograr, con descansos largos.",
              "**Realización (1 a 2 semanas).** Poco volumen y mucha calidad. Llegas fresco al test o a la competencia."
            ]
          }
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Mejorar todo a la vez es difícil, porque el cansancio de una cosa frena a la otra. Al concentrar cada bloque, le das al cuerpo una señal más clara. La idea también supone que lo ganado no se pierde al tiro: la fuerza de base duraría más que la puesta a punto, y por eso el bloque corto queda pegado al test."
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige un elemento principal y la fecha del test.",
              "Cuenta las semanas hacia atrás: primero ubica la Realización, luego la Transformación, y lo que queda es Acumulación.",
              "Haz un test inicial (T0) descansado.",
              "Deja una semana de **descarga** al final de los bloques largos: mismos ejercicios, cerca de la mitad de las series.",
              "Repite el mismo test al cerrar cada bloque."
            ]
          }
        ]
      },
      {
        "titulo": "Ejemplo: 12 semanas para front lever",
        "contenido": [
          "Punto de partida: 3 s de front lever full y 15 s de advanced tuck. El **RIR** son las repeticiones que te quedaban al parar. En un hold se cuentan segundos: «RIR 3 s» es soltar cuando aún podías aguantar 3 s más.",
          {
            "tabla": {
              "cab": ["Bloque", "Semanas", "Trabajo principal, 2 a 3 días por semana", "RIR"],
              "filas": [
                [
                  "Acumulación",
                  "1 a 5",
                  "Advanced tuck 5 × 10 s · remo en tuck 4 × 8 · dominadas 4 × 7",
                  "3 a 4 s en holds, 2 a 3 en reps"
                ],
                [
                  "Transformación",
                  "6 a 10",
                  "Half 5 × 5 s · full 4 × 2 s · dominadas con lastre 4 × 4",
                  "1 a 2 s en holds, 2 en reps"
                ],
                ["Realización", "11 y 12", "Full 4 × 2 s · half 2 × 4 s · dominadas 2 × 4", "1 s en holds, 3 en reps"]
              ]
            }
          },
          "Las semanas 5 y 10 son de descarga. Haces el test de full al final de ellas (T1 y T2) y otra vez al cerrar la 12 (T3), siempre después de 1 o 2 días suaves. En este ejemplo la Transformación dura 5 semanas porque incluye su descarga."
        ]
      },
      {
        "titulo": "Si pierdes una semana",
        "contenido": [
          {
            "lista": [
              "**Por viaje o trabajo:** retoma donde quedaste, con cerca de un tercio menos de series los primeros días. No recuperes las sesiones perdidas juntándolas.",
              "**Por enfermedad o dolor:** vuelve cuando estés bien y empieza más suave.",
              "**Si no puedes mover la fecha:** acorta la Acumulación, no la Realización."
            ]
          },
          "Esto es criterio de entrenadores, no una regla probada."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si ya entrenas con constancia, tienes una meta principal y una fecha. **No hace falta** si llevas pocos meses, porque con un plan simple y parejo se avanza bien. Tampoco calza si quieres mejorar muchas cosas al mismo tiempo."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Ir al fallo en Acumulación y llegar cansado al bloque siguiente.",
              "Agregar ejercicios en Realización porque te sientes bien.",
              "Saltarte la descarga o el test.",
              "Cambiar la forma de medir entre un test y otro."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Pierdo lo que no entreno en un bloque?", "Puede bajar un poco. Por eso se mantiene con 1 o 2 series por semana."],
              ["¿Puedo repetirlo?", "Sí. Después de unas semanas livianas partes otra vez, con el último test como nuevo T0."],
              ["¿Y si no mejoré?", "Revisa sueño, constancia y técnica antes de sumar más series."]
            ]
          }
        ]
      },
      {
        "titulo": "Qué dice la evidencia",
        "contenido": [
          "En deportes de resistencia, una revisión con metaanálisis encontró ventajas pequeñas frente al plan tradicional, pero con estudios chicos y de baja calidad. El autor que más ha difundido el modelo reporta beneficios también en fuerza. Otros investigadores critican que varias de sus bases, como cuánto dura cada ganancia, tienen poca prueba directa. No encontré estudios en front lever. Es una buena forma de ordenar, no la única."
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": [
          {
            "faseActual": true
          }
        ]
      }
    ]
  },
  {
    "id": "gtg",
    "titulo": "Método GTG",
    "resumen": "Practicar seguido sin cansarte",
    "bajada": "Grease the groove, o «engrasar el movimiento».",
    "simple": "Haces pocas reps, muchas veces en el día y siempre fresco. Practicas la fuerza como quien practica un instrumento.",
    "fuentes": "Tsatsouline, *The Naked Warrior* (2003) · [Breaking Muscle](https://breakingmuscle.com/learn/greasing-the-groove-how-to-make-it-work-for-you), guía de entrenadores · Grgic y otros (2018), *Sports Medicine* 48(5), [DOI](https://doi.org/10.1007/s40279-018-0872-x) · Ralston y otros (2018), *Sports Medicine - Open* 4, [DOI](https://doi.org/10.1186/s40798-018-0149-9). Los dos estudios, consultados en PubMed, son sobre frecuencia de entrenamiento. No encontré estudios que prueben el GTG directamente.",
    "boton": {
      "texto": "Ver mi plan",
      "ir": "plan"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Lo popularizó el entrenador Pavel Tsatsouline. En vez de una sesión larga que te deja cansado, repartes series cortas durante el día. Cada una queda lejos del **fallo**, que es el punto en que ya no puedes hacer otra repetición."
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Hay dos explicaciones:",
          {
            "lista": [
              "**Práctica.** La fuerza también es una habilidad. Repetir un gesto con buena técnica te ayudaría a coordinarlo mejor. Es la explicación de sus entrenadores.",
              "**Más volumen.** Al repartir, juntas más reps buenas en la semana. Los estudios sobre frecuencia van por aquí: entrenar más días se asocia a más fuerza, pero la ventaja casi desaparece cuando el total de trabajo es igual."
            ]
          }
        ]
      },
      {
        "titulo": "La receta base",
        "abierta": true,
        "contenido": [
          {
            "datos": [
              ["50 %", "de tu máximo por serie, hacia abajo"],
              ["4 a 8", "series en el día"],
              ["15 min", "o más entre series"]
            ]
          },
          "Son números de entrenadores, no de laboratorio. Lo importante es que cada serie salga limpia y rápida."
        ]
      },
      {
        "titulo": "Calculadora",
        "abierta": true,
        "contenido": [
          "Escribe tu máximo y cuántas series harás. No se guarda en tus registros.",
          {
            "calculadora": "gtg"
          }
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige **un** ejercicio; dos como máximo.",
              "Mide tu máximo un día descansado.",
              "Reparte las series en mañana, tarde y noche. Haz un calentamiento breve antes de la primera.",
              "Hazlo 4 o 5 días por semana, durante 2 a 4 semanas.",
              "Descansa 1 o 2 días y vuelve a medir."
            ]
          }
        ]
      },
      {
        "titulo": "Ejemplo 1: dominadas, 4 semanas",
        "contenido": [
          "Máximo inicial: 10 reps.",
          {
            "tabla": {
              "cab": ["Semana", "Días", "Series × reps", "Total al día"],
              "filas": [
                ["1", "4", "4 × 5", "20"],
                ["2", "5", "5 × 5", "25"],
                ["3", "5", "6 × 5", "30"],
                ["4", "3", "4 × 4", "16"]
              ]
            }
          },
          "Al final de la semana 4 descansas 2 días y mides de nuevo. Si ahora haces 12, tus próximas series son de 6. Si sigues en 10, no subas reps: revisa si llegabas cansado a las series.",
          "**Cómo subir.** Primero agrega series, después días y al final reps. Cambia una sola cosa por semana."
        ]
      },
      {
        "titulo": "Ejemplo 2: hold de front lever, 2 semanas",
        "contenido": [
          "Máximo: 4 s con la cadera alineada. Haces holds de 2 s.",
          {
            "lista": ["**Semana 1:** 4 días, 4 holds de 2 s.", "**Semana 2:** 4 días, 6 holds de 2 s."]
          },
          "Descansas 2 días y mides. Si la cadera cae antes de los 2 s, usa una versión más fácil."
        ]
      },
      {
        "titulo": "Cómo restarlo de tu sesión",
        "contenido": [
          "El GTG cuenta como volumen. Si haces GTG de dominadas, baja las dominadas de tu sesión. Una regla simple de partida: quita la mitad de sus series mientras dure el ciclo y deja igual el resto. Si llegas pesado al entrenamiento, el que sobra es el GTG."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** para subir reps de dominadas, fondos o flexiones, o para afinar un elemento que ya te sale, si tienes barra o paralelas a mano durante el día.",
          "**No lo uses** si:",
          {
            "lista": [
              "Tienes dolor de codo, hombro o muñeca.",
              "Estás en una semana de carga alta o cerca de un test.",
              "Todavía no te sale una rep con buena técnica. Trabaja primero una versión más fácil."
            ]
          }
        ]
      },
      {
        "titulo": "Señales para parar",
        "contenido": [
          {
            "lista": [
              "La rep sale más lenta que la primera del día: corta por hoy.",
              "Pierdes la técnica: corta por hoy.",
              "Dos días seguidos te sientes peor que al partir: descansa 2 días.",
              "Aparece dolor en una articulación: detén el ciclo. Si sigue, consulta a un profesional de la salud."
            ]
          }
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Convertir cada serie en un test.",
              "Hacer GTG de tres ejercicios a la vez.",
              "Juntar todas las series en media hora.",
              "No contarlo dentro de tu plan."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Sirve para ganar músculo?", "No es su foco. Para eso suelen convenir series más cercanas al fallo."],
              ["¿Y si mi máximo es 1 o 2?", "Haz series de 1. Si te cuesta mantener la técnica, usa una banda o haz bajadas lentas."],
              ["¿Puedo hacerlo siempre?", "Mejor por ciclos cortos: los codos y los hombros también necesitan pausas."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Mira qué fase te toca. Suele calzar mejor en semanas de carga media. Si tienes entrenador, cuéntale antes de sumarlo."]
      }
    ]
  },
  {
    "id": "objetivos",
    "titulo": "Entrenamiento con objetivos",
    "resumen": "Cómo elegir una meta y medirla",
    "bajada": "Una meta clara decide qué entrenas y qué dejas fuera.",
    "simple": "Elige pocas metas, ponles un número y una fecha, y mide siempre igual. Después concéntrate en lo que haces cada semana.",
    "fuentes": "Williamson y otros (2024), *International Review of Sport and Exercise Psychology* 17(2), [DOI](https://doi.org/10.1080/1750984X.2022.2116723). Los plazos, la frecuencia de los tests y el máximo de 3 metas son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver mi progreso",
      "ir": "progreso"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Entrenar con objetivos es decidir primero a dónde vas y armar el plan desde ahí. Hay tres tipos de meta, y se usan juntas:",
          {
            "lista": [
              "**De resultado:** ganar una competencia. Depende también de los demás.",
              "**De rendimiento:** tu propio número, como 6 s de front lever.",
              "**De proceso:** lo que controlas cada día, como hacer tus 3 sesiones o mantener los codos estirados."
            ]
          }
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Una meta te ayuda a elegir. Si vas por el front lever, ya sabes qué ejercicios van primero y cuáles pueden esperar. Además, te da con qué comparar.",
          "La investigación tiene un matiz importante. En una revisión de estudios en deporte, las metas de **proceso** fueron las que más ayudaron al rendimiento, bastante más que las de resultado. También encontró que una meta muy específica no fue claramente mejor que una más abierta. Por eso aquí el número sirve para **medir**, y el proceso, para **avanzar**."
        ]
      },
      {
        "titulo": "Meta difusa y meta clara",
        "abierta": true,
        "contenido": [
          {
            "lista": [
              "**Difusa:** «Quiero mejorar mi front lever». No sabes cuándo llegaste.",
              "**Clara:** «Front lever full de 6 s, con la cadera alineada, antes del 31 de marzo»."
            ]
          }
        ]
      },
      {
        "titulo": "Cómo armar la tuya",
        "contenido": [
          {
            "pasos": [
              "**Elemento:** uno principal y hasta dos secundarios.",
              "**Número:** segundos, reps o kilos.",
              "**Estándar:** qué cuenta como válido.",
              "**Fecha:** entre 8 y 14 semanas suele ser razonable.",
              "**Proceso:** 2 o 3 cosas que harás cada semana para llegar."
            ]
          },
          "**Plantilla para copiar**",
          {
            "cita": "Quiero lograr **[elemento]** de **[número]**, contando solo **[estándar]**, antes del **[fecha]**. Hoy estoy en **[tu T0]**. Cada semana voy a **[proceso]**."
          }
        ]
      },
      {
        "titulo": "Tres ejemplos",
        "contenido": [
          {
            "lista": [
              "**Skill:** «Handstand libre de 20 s, sin caminar con las manos, antes del 30 de abril. Hoy estoy en 8 s. Cada semana practico 4 días, 10 minutos».",
              "**Repeticiones:** «15 dominadas seguidas, desde brazos estirados y con el mentón sobre la barra, antes del 15 de mayo. Hoy hago 10. Cada semana hago 2 sesiones de tirón, sin llegar al fallo».",
              "**Lastre:** «Una dominada con 30 kg extra, sin impulso, antes del 30 de junio. Hoy levanto 20 kg. Cada semana hago un día pesado y uno liviano»."
            ]
          }
        ]
      },
      {
        "titulo": "De la meta al día a día: un ejemplo completo",
        "contenido": [
          "Meta: pasar de 4 a 6 s de front lever full en 12 semanas.",
          {
            "tabla": {
              "cab": ["Etapa", "Qué haces", "Qué revisas"],
              "filas": [
                ["Semana 0", "Test inicial (T0): 4 s", "Grabas de lado, a la altura del cuerpo"],
                ["Semanas 1 a 4", "Más series de half, 5 × 5 s", "¿Cumpliste 3 sesiones por semana?"],
                ["Semana 5", "Test (T1): 4,5 s", "Va bien: sigues igual"],
                ["Semanas 6 a 9", "Full en holds de 2 a 3 s", "¿La cadera se mantiene alineada?"],
                ["Semana 10", "Test (T2): 5 s", "Falta 1 s: no agregas ejercicios"],
                ["Semanas 11 y 12", "Menos series, más descanso", "Test final (T3)"]
              ]
            }
          },
          "Si llegas a 5,5 s, no fracasaste: subiste 1,5 s. Ese es tu nuevo T0."
        ]
      },
      {
        "titulo": "Por qué máximo 3",
        "contenido": [
          "Cada meta pide series, descanso y energía. Con muchas a la vez, el avance se reparte y cuesta notarlo. El número 3 es un criterio práctico de esta app, no un límite científico."
        ]
      },
      {
        "titulo": "Mide siempre igual",
        "contenido": [
          {
            "lista": [
              "Mismo calentamiento, mismo lugar y mismo ángulo de cámara.",
              "Un test cada 4 a 6 semanas, no en cada sesión.",
              "Deja de contar cuando se pierde el estándar."
            ]
          }
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si ya entrenas y sientes que haces de todo un poco. **Déjalo para después** si estás volviendo de una lesión o recién partiendo: ahí la mejor meta es de proceso, como entrenar 3 días por semana durante un mes. Si tienes dolor, la meta espera: para y consulta a un profesional de la salud."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Cambiar de meta cada dos semanas.",
              "Contar segundos con la técnica perdida.",
              "Poner una fecha sin saber tu punto de partida.",
              "Compararte con otro y no con tu T0."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Y si no llego a la fecha?", "Muévela o baja el número. Mira primero si cumpliste el proceso."],
              ["¿Puedo cambiar de meta?", "Sí, idealmente después de un test y no por un mal día."],
              ["¿Cuánto debería mejorar?", "Depende de tu nivel, tu constancia y el elemento. Nadie puede prometerte un número."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Tus metas están en tu ficha, donde puedes elegir hasta 3. En Progreso cada test aparece como T0, T1, T2, para ver si avanzas."]
      }
    ]
  },
  {
    "id": "flexibilidad",
    "titulo": "Flexibilidad",
    "resumen": "Cuándo y cómo trabajarla",
    "bajada": "Rango de movimiento que puedes usar y controlar.",
    "simple": "Movimientos dinámicos antes de entrenar. Estiramientos largos después o en otro momento.",
    "fuentes": "ACSM, Garber y otros (2011), *Medicine & Science in Sports & Exercise* 43(7), [DOI](https://doi.org/10.1249/MSS.0b013e318213fefb) · Kay y Blazevich (2012), misma revista, 44(1), [DOI](https://doi.org/10.1249/MSS.0b013e318225cb27) · Behm y otros (2016), *Applied Physiology, Nutrition, and Metabolism* 41(1), [DOI](https://doi.org/10.1139/apnm-2015-0235) · Chaabene y otros (2019), *Frontiers in Physiology* 10, [DOI](https://doi.org/10.3389/fphys.2019.01468). Consultadas en PubMed. Las zonas por elemento, las rutinas y el ejemplo son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver ejercicios de Movilidad",
      "ir": "movilidad"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          {
            "lista": [
              "**Flexibilidad (pasiva):** hasta dónde llega la articulación con ayuda. Por ejemplo, un pliegue hacia adelante empujándote con las manos.",
              "**Movilidad (activa):** hasta dónde llegas con tu propia fuerza. Por ejemplo, levantar las piernas en un L-sit."
            ]
          },
          "Un estiramiento **estático** se mantiene quieto. Uno **dinámico** entra y sale del rango con movimiento."
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Al estirar seguido, toleras mejor la sensación de tirantez y el músculo ofrece menos resistencia. El efecto de una sola sesión suele durar menos de 30 minutos, así que el cambio de verdad viene de repetirlo por semanas.",
          "En calistenia importa porque, si falta rango, el cuerpo compensa. Un handstand con hombros cerrados termina en espalda arqueada."
        ]
      },
      {
        "titulo": "Qué trabajar según tu elemento",
        "contenido": [
          {
            "tabla": {
              "cab": ["Elemento", "Zona principal", "Ejercicios de Movilidad"],
              "filas": [
                ["Handstand", "Hombros y muñecas", "Brazos sobre la cabeza en la pared · Apoyo adelante en cuadrupedia"],
                ["Planche", "Muñecas y escápulas", "Apoyo con dedos hacia atrás · Flexión escapular"],
                ["L-sit", "Isquios y compresión", "Pliegue hacia adelante sentado · Elevación de piernas sentado"],
                ["Front lever", "Hombros y escápulas", "Colgado pasivo en barra · Flexión escapular"]
              ]
            }
          },
          "Los **isquios** son los músculos de atrás del muslo. **Compresión** es la fuerza para acercar las piernas al tronco."
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige una o dos zonas según tu elemento.",
              "Mide tu punto de partida: una foto de lado, siempre igual.",
              "Estira esa zona 2 o 3 días por semana, o más si te recuperas bien.",
              "Aguanta 10 a 30 s cada vez, hasta sumar 60 s por músculo.",
              "Termina con unas reps que usen el rango nuevo."
            ]
          }
        ]
      },
      {
        "titulo": "Antes de entrenar: unos 6 minutos",
        "contenido": [
          {
            "pasos": [
              "Trote suave o saltos: 2 min.",
              "Círculos de muñecas con carga suave: 8 por lado.",
              "Dislocaciones con banda: 10.",
              "Flexión escapular: 10.",
              "Balanceo de piernas: 10 por lado.",
              "Una versión fácil de tu elemento: 2 series cortas."
            ]
          }
        ]
      },
      {
        "titulo": "Después de entrenar: unos 8 minutos",
        "contenido": [
          {
            "pasos": [
              "Brazos sobre la cabeza en la pared: 2 × 30 s.",
              "Pliegue hacia adelante sentado: 2 × 30 s.",
              "Zancada con cadera abajo: 2 × 30 s por lado.",
              "Mariposa: 2 × 30 s.",
              "Elevación de piernas sentado: 2 × 6."
            ]
          },
          "Busca una tirantez leve, nunca dolor."
        ]
      },
      {
        "titulo": "Ejemplo: 6 semanas para tu L-sit",
        "contenido": [
          "Partida: en el pliegue sentado te faltan 10 cm para tocarte los pies.",
          {
            "tabla": {
              "cab": ["Semanas", "Días", "Pliegue sentado", "Elevación de piernas"],
              "filas": [
                ["1 y 2", "3", "2 × 30 s", "2 × 6"],
                ["3 y 4", "3", "3 × 30 s", "3 × 6"],
                ["5 y 6", "4", "3 × 30 s", "3 × 8"]
              ]
            }
          },
          "Al final repites la foto. Si no cambió, revisa la constancia antes de estirar más fuerte. Si llegas más lejos pero el L-sit sigue igual, lo que falta es fuerza de compresión."
        ]
      },
      {
        "titulo": "¿Estirar quita fuerza?",
        "contenido": [
          "Depende de cuánto. Los estáticos cortos, de menos de 60 s por músculo y dentro de un calentamiento completo, casi no la cambian: cerca de 1 a 2 %. Los de más de 60 s la bajan más, alrededor de 4 a 7 %, por un rato. Por eso los largos van después."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si tu elemento pide un rango que no tienes o si compensas con la espalda. **No hace falta** perseguir más rango si ya te alcanza: ahí rinde más la fuerza. **No estires** una zona lesionada para «soltarla». Si hay dolor punzante, hormigueo o adormecimiento, para y consulta a un profesional de la salud."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Rebotar en frío.",
              "Aguantar la respiración.",
              "Estirar mucho un día y nada el resto del mes.",
              "Esperar cambios en una semana.",
              "Ganar rango y no usarlo con fuerza."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              [
                "¿Estirar evita lesiones?",
                "La evidencia no es clara. Una revisión no encontró efecto en el total de lesiones; otra sugiere que podría ayudar con las musculares. No lo tomes como un seguro."
              ],
              ["¿Estirar quita el dolor muscular?", "No cuentes con eso. Hazlo por el rango."],
              ["¿Puedo hacerlo todos los días?", "Sí, si es suave y no amaneces más adolorido."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Haz la rutina de antes junto con el calentamiento de tu sesión. Deja los estiramientos largos para el final o para tus días de descanso."]
      }
    ]
  },
  {
    "id": "ia",
    "titulo": "Crea tu entrenamiento con IA",
    "resumen": "Paso a paso, con el prompt listo para copiar",
    "bajada": "De tus datos a un plan que la app puede leer.",
    "simple": "Copias un prompt, respondes las preguntas de la IA, revisas su propuesta y pegas el resultado en la app. Mientras más concretas sean tus respuestas, mejor calza el plan contigo.",
    "fuentes": "Guía propia de Mi Rutina. Los criterios de entrenamiento del prompt combinan experiencia de entrenadores con los estudios citados en el artículo «RIR, RPE y otros conceptos».",
    "boton": { "texto": "Ir a cargar mi plan", "ir": "ajustes" },
    "secciones": [
      {
        "titulo": "Antes de empezar",
        "abierta": true,
        "contenido": [
          { "lista": [
            "**Completa tu ficha** en Ajustes → Mi ficha. Sus datos se agregan solos al prompt y la IA te pregunta menos.",
            "**Mide tus máximos** en un día descansado: dominadas, fondos y flexiones limpias, y los segundos de tus skills. Si no los tienes, el plan partirá con una semana de test.",
            "**Ten claro** cuántas semanas quieres y qué lunes partes."
          ] }
        ]
      },
      {
        "titulo": "Paso a paso",
        "abierta": true,
        "contenido": [
          { "pasos": [
            "Copia el prompt de abajo.",
            "Abre tu IA (Claude, ChatGPT, Gemini u otra), empieza un chat nuevo y pégalo.",
            "Responde **todas** las preguntas. Si no sabes algo, escribe «no lo sé»: es mejor que inventar.",
            "Revisa el resumen. Pide cambios hasta que te convenza y recién ahí escribe «dale».",
            "Copia **toda** la respuesta final, desde la primera llave { hasta la última }.",
            "En la app ve a Ajustes → Mi plan → **Pegar plan desde el portapapeles**. Verás una vista previa antes de cargarlo."
          ] }
        ]
      },
      {
        "titulo": "El prompt",
        "abierta": true,
        "contenido": [
          "Trae las preguntas, los criterios para armar el plan y el formato que lee la app.",
          { "copiar": "prompt" },
          "Te preguntará por dolores, lesiones y condiciones de salud, porque la ficha no lo hace. Respóndelo: cambia los ejercicios que te conviene hacer. Lo que escribas llega a la IA que uses, así que comparte solo lo que quieras."
        ]
      },
      {
        "titulo": "Cómo responder para que el plan sea bueno",
        "contenido": [
          { "tabla": { "cab": ["En vez de", "Escribe"], "filas": [
            ["«Quiero mejorar»", "«Pasar de 6 a 12 s de tuck front lever en 6 semanas»"],
            ["«Hago hartas dominadas»", "«12 dominadas limpias, la última con RIR 0»"],
            ["«Me molesta el codo»", "«Codo derecho por dentro, hace 3 semanas, solo en dominadas supinas»"],
            ["«Tengo poco tiempo»", "«Lunes, miércoles y viernes, 50 min con calentamiento»"],
            ["«Entreno en el parque»", "«Barra alta, paralelas y banda verde de 15 kg»"]
          ] } }
        ]
      },
      {
        "titulo": "Revisa el resumen antes de decir «dale»",
        "contenido": [
          { "lista": [
            "¿Lo más importante va al principio de la sesión?",
            "¿Los días y minutos son los que diste, con descansos incluidos?",
            "¿Hay días suaves entre los pesados y una semana de descarga?",
            "¿Las progresiones de skills son las que hoy controlas?",
            "¿Evita lo que te duele?",
            "¿La carga se parece a lo que ya haces? Un salto grande de una semana a otra es mala señal."
          ] },
          "Si algo no calza, dilo directo: «saca los fondos del jueves» o «baja a 4 días»."
        ]
      },
      {
        "titulo": "El formato JSON",
        "contenido": [
          "JSON es un texto ordenado con llaves y comillas. No tienes que escribirlo: el prompt ya se lo explica a la IA. Sirve conocerlo si quieres corregir algo a mano. Primero va tu ficha, con tus datos y marcas, y después el plan: semanas → días → ejercicios. Al cargarlo, la app te muestra qué cambia en tu ficha antes de guardarlo.",
          { "tabla": { "cab": ["Dato", "Cómo va"], "filas": [
            ["ficha", "Tus skills, disponibilidad y marcas con fecha"],
            ["fechaInicio", "\"2026-11-02\", siempre un lunes"],
            ["dias", "7 por semana, con los de descanso"],
            ["intensidad", "\"alta\", \"media\" o \"baja\""],
            ["series", "Número sin comillas: 4"],
            ["repeticiones", "\"8-10\", \"30s\", \"6 por lado\" o \"máx\""],
            ["descansoEntreSeries", "\"90s\", \"2 min\" o \"-\""],
            ["rir", "2, \"1-2\" o null"],
            ["categoria", "\"especifico\", \"fuerza-base\" o \"complementario\""]
          ] } },
          "Ejemplo que la app acepta, con lo principal y varios extras. Por espacio trae solo 2 días:",
          { "copiar": "ejemplo" },
          "Si la app dice que hay un error, copia ese mensaje y pégaselo a la IA: «corrige esto y entrégame el JSON completo»."
        ]
      },
      {
        "titulo": "Al terminar el bloque: ajusta con tus datos",
        "contenido": [
          "Aquí es donde el plan se vuelve realmente tuyo. Copia las filas de la planilla donde se guardan tus entrenamientos (pídesela a tu entrenador) y pégalas después de este segundo prompt, de preferencia en el mismo chat.",
          { "copiar": "ajuste" }
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          { "lista": [
            "Decir «dale» sin leer el resumen.",
            "Pedir 12 semanas de una vez: la IA tiende a cortar o repetir. Mejor bloques de 4 a 6.",
            "Inflar tus máximos.",
            "Cambiar de plan cada semana.",
            "Seguir la indicación de la IA aunque algo duela."
          ] }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          { "preguntas": [
            ["¿Qué hago si la respuesta se corta?", "Escribe «continúa exactamente donde quedaste» y junta las partes, o pide menos semanas."],
            ["¿Pierdo mis registros al cargar otro plan?", "No. Los registros y tests quedan guardados. Igual conviene exportar un respaldo antes, en Ajustes."],
            ["Ya tengo un plan en Word o PDF, ¿sirve?", "Sí. Pega el prompt, adjunta tu documento y pide: «conviértelo a este formato sin cambiar los ejercicios»."],
            ["¿Reemplaza a un entrenador?", "No. La IA no te ve entrenar ni puede corregir tu técnica, y a veces se equivoca. Úsala como apoyo."]
          ] }
        ]
      }
    ]
  },
  {
    "id": "conceptos",
    "titulo": "RIR, RPE y otros conceptos",
    "resumen": "El idioma de tu plan, explicado fácil",
    "bajada": "Lo que necesitas para entender y registrar tu entrenamiento.",
    "simple": "RIR es cuántas repeticiones te quedaban al parar. RPE es qué tan duro se sintió, del 1 al 10. Con esos dos datos sabes si te toca subir, mantener o bajar.",
    "fuentes": "Consultadas en PubMed: Helms y otros (2016), *Strength and Conditioning Journal* 38(4), [DOI](https://doi.org/10.1519/SSC.0000000000000218) · Halperin y otros (2022), *Sports Medicine* 52(2), [DOI](https://doi.org/10.1007/s40279-021-01559-x) · Grgic y otros (2022), *Journal of Sport and Health Science* 11(2), [DOI](https://doi.org/10.1016/j.jshs.2021.01.007) · Grgic y otros (2018), *Sports Medicine* 48(1), [DOI](https://doi.org/10.1007/s40279-017-0788-x) · Foster y otros (2001), *Journal of Strength and Conditioning Research* 15(1), [PubMed](https://pubmed.ncbi.nlm.nih.gov/11708692/). El RIR en isométricos, los rangos de ejemplo y las reglas para ajustar son experiencia de entrenadores.",
    "boton": { "texto": "Ver mi plan", "ir": "plan" },
    "secciones": [
      {
        "titulo": "RIR: repeticiones en reserva",
        "abierta": true,
        "contenido": [
          "Es cuántas repeticiones **limpias** más podrías haber hecho cuando paraste. Si hiciste 8 y podías hacer 10, fue RIR 2.",
          { "tabla": { "cab": ["RIR", "Cómo se siente"], "filas": [
            ["0", "No salía ni una más"],
            ["1", "Quedaba una, con mucho esfuerzo"],
            ["2", "Quedaban dos; la última ya fue lenta"],
            ["3", "Exigente, pero con control"],
            ["4 o más", "Cómodo: calentamiento o técnica"]
          ] } },
          "Cuenta solo las repeticiones con buena técnica. Si la siguiente saldría con impulso, no vale."
        ]
      },
      {
        "titulo": "RPE: qué tan duro se sintió",
        "abierta": true,
        "contenido": [
          "Es una nota de esfuerzo del 1 al 10. Se usa de dos maneras:",
          { "lista": [
            "**En una serie** es el espejo del RIR: RPE 10 es RIR 0, RPE 9 es RIR 1 y RPE 8 es RIR 2.",
            "**En la sesión completa** resume todo el entrenamiento. Es la que te pide la app al final del día, si tu plan la trae."
          ] },
          { "tabla": { "cab": ["RPE de la sesión", "Significa"], "filas": [
            ["1 a 3", "Muy fácil"], ["4 a 5", "Moderada"], ["6 a 7", "Exigente"], ["8 a 9", "Muy dura"], ["10", "Máxima"]
          ] } },
          "Si multiplicas el RPE por los minutos, tienes la carga del día. Una sesión de 60 min con RPE 7 son 420 puntos. Sirve para comparar tus propias semanas, no para compararte con otros."
        ]
      },
      {
        "titulo": "Cómo aprender a calcular tu RIR",
        "contenido": [
          "Nadie acierta siempre. En los estudios, las personas creían estar más cerca del fallo de lo que estaban, por cerca de una repetición. La estimación mejora cerca del fallo y en series cortas.",
          { "pasos": [
            "En un ejercicio seguro, como flexiones, detente cuando creas tener RIR 2.",
            "Anota tu estimación y sigue hasta que no salga otra limpia.",
            "Compara. Si hiciste 4 más, tu «RIR 2» era un RIR 4.",
            "Repítelo cada algunas semanas, solo en la última serie."
          ] },
          "No lo hagas en muscle up, handstand, HSPU ni nada donde fallar signifique caer."
        ]
      },
      {
        "titulo": "RIR en front lever, planche y otros isométricos",
        "contenido": [
          "Aquí se cuentan segundos en vez de repeticiones. Si tu máximo limpio es 12 s y paras a los 9, dejaste 3 s en reserva. Como guía práctica, suma 1 de RIR por cada 2 segundos que te quedaban.",
          "El límite es la forma, no el tiempo colgado: el reloj se detiene cuando se doblan los codos o cae la cadera."
        ]
      },
      {
        "titulo": "Fallo: ¿hay que llegar siempre?",
        "contenido": [
          "**Fallo** es cuando ya no sale otra repetición. **Fallo técnico** es cuando ya no sale otra *limpia*, y llega antes.",
          "No hace falta para progresar: al comparar entrenar hasta el fallo o sin llegar a él, las ganancias de fuerza y músculo fueron parecidas en promedio. En personas entrenadas hubo una ventaja pequeña del fallo para ganar músculo. En skills, repetir con fatiga suele enseñar mala técnica."
        ]
      },
      {
        "titulo": "Volumen, intensidad y frecuencia",
        "contenido": [
          { "tabla": { "cab": ["Concepto", "Qué es", "Ejemplo"], "filas": [
            ["Volumen", "Cuánto trabajo haces", "12 series de tirón a la semana"],
            ["Intensidad", "Qué tan difícil es cada serie", "Pasar de tuck a advanced tuck, o sumar lastre"],
            ["Frecuencia", "Cuántas veces a la semana", "Front lever lunes y jueves"]
          ] } },
          "Si subes una, cuida las otras dos. Subir las tres juntas es la forma más rápida de estancarse."
        ]
      },
      {
        "titulo": "Sobrecarga progresiva y descarga",
        "contenido": [
          "**Sobrecarga progresiva** es pedirle al cuerpo un poco más con el tiempo. En calistenia puedes sumar repeticiones, segundos, series o lastre, usar menos banda o pasar a una progresión más difícil.",
          "**Descarga** es una semana más liviana, por ejemplo con la mitad de las series, para recuperarte. No es perder tiempo: es parte del plan."
        ]
      },
      {
        "titulo": "Descanso entre series",
        "contenido": [
          "Si ya entrenas, descansar más de 2 minutos parece ayudar a ganar más fuerza. Si estás empezando, entre 60 y 120 segundos suele bastar. En skills descansa hasta sentirte fresco."
        ]
      },
      {
        "titulo": "Otras palabras de tu plan",
        "contenido": [
          { "lista": [
            "**Serie y repetición:** 4 × 8 son 4 series de 8 repeticiones.",
            "**Isométrico o hold:** sostener una posición sin moverte.",
            "**Concéntrica y excéntrica:** subir y bajar. Una **negativa** es hacer solo la bajada, lenta.",
            "**Tempo:** la velocidad. «Bajada 3 s» es bajar contando hasta 3.",
            "**Progresión:** versión más fácil de un elemento, como tuck antes de straddle.",
            "**Superserie:** dos ejercicios seguidos. **Alternado:** uno y uno, con descanso entre ambos. **Circuito:** varios en ronda.",
            "**Microciclo:** una semana. **Mesociclo:** un bloque de varias. **Macrociclo:** el plan completo.",
            "**Test:** el día en que mides tu máximo para comparar después.",
            "**Autorregulación:** ajustar el día según cómo llegas."
          ] }
        ]
      },
      {
        "titulo": "Usa tus datos para decidir",
        "abierta": true,
        "contenido": [
          { "tabla": { "cab": ["Lo que ves", "Qué hacer"], "filas": [
            ["RIR real 2 puntos sobre el plan, dos sesiones seguidas", "Sube un poco"],
            ["RIR real igual al plan", "Sigue igual"],
            ["RIR real bajo el plan, un día", "Mira sueño y estrés; mantén"],
            ["RIR real bajo el plan, varios días", "Quita series o adelanta la descarga"],
            ["Dolor en una articulación", "Detén ese ejercicio. Si sigue, consulta a un profesional de la salud"]
          ] } }
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          { "lista": [
            "Anotar el RIR del plan en vez del real.",
            "Confundir agujetas con dolor de articulación. Las agujetas están en el músculo y pasan en unos días.",
            "Entrenar siempre en RIR 0.",
            "Entrenar siempre en RIR 5 y esperar cambios."
          ] }
        ]
      }
    ]
  }
];

// Textos para crear el plan con una IA. Los usan el botón "Crear un plan con IA" y el artículo "Crea tu entrenamiento con IA".
// Si cambia lo que acepta la app, hay que cambiarlos junto con FORMATO_RUTINA.md.
window.PLAN_IA = {
  "inicio": `Actúa como un entrenador de calistenia con experiencia en fuerza, skills y prevención de lesiones. Vas a armar mi plan para cargarlo en la app «Mi Rutina», que solo lee un archivo JSON con el formato que te doy más abajo.

Trabajaremos en 3 pasos, en este orden. No te saltes ninguno:
PASO 1. Me haces las preguntas y esperas mis respuestas. No armes nada todavía.
PASO 2. Me muestras un resumen corto del plan y esperas a que te diga «dale».
PASO 3. Me entregas solo el JSON.`,

  // Solo se preguntan si no hay ficha.
  "preguntasBase": `Sobre mí
- Edad, peso, estatura y cuánto tiempo llevo entrenando calistenia sin pausas largas.
- Objetivo principal y, si tengo, uno o dos secundarios. ¿Hay una competencia o fecha límite?
- Skills que ya domino y en qué progresión (tuck, advanced tuck, straddle, full…), y cuáles quiero lograr.
- Qué días puedo entrenar, dónde (parque, casa, gimnasio) y cuántos minutos tengo por sesión.
- Qué equipamiento hay en cada lugar: barra alta y baja, paralelas, anillas, bandas y su resistencia, lastre y cuántos kilos.`,

  "preguntas": `Salud (pregúntalo siempre, aunque yo no lo mencione)
- ¿Tengo algún dolor o molestia hoy? ¿Dónde, de qué lado, desde cuándo, con qué ejercicio aparece y se va al terminar?
- ¿He tenido lesiones u operaciones? ¿Tengo alguna condición de salud (presión alta, asma, diabetes, embarazo o posparto, otra)? ¿Algún profesional me prohibió algo?

Mi nivel real hoy
- Máximo de repeticiones limpias, en una serie, de dominadas, fondos en paralelas, flexiones, flexiones de pica y muscle up. Si no los sé, la primera semana debe ser de test.
- Para cada skill que quiero: progresión más difícil que sostengo 3 segundos o más, cuántos segundos exactos y qué falla primero (fuerza, equilibrio, técnica o miedo).
- ¿Hago bien la técnica básica? Codos estirados en los isométricos, hombros activos, recorrido completo.

Cómo entreno
- Mi semana actual: qué días, qué ejercicios principales y cuántas series. ¿Qué me ha funcionado y qué no?
- ¿Sé usar el RIR (repeticiones que me quedan en reserva)? Si no, explícamelo en una frase y parte más conservador.
- ¿Entreno pierna y core? ¿Quiero que vayan en este plan, y cuántos días?
- ¿Los minutos por sesión incluyen el calentamiento? ¿Puedo sumar sesiones cortas en casa?

Mi vida fuera del entrenamiento
- Horas de sueño, estrés del 1 al 5 y si mi trabajo o estudio es físico. ¿Hago otro deporte? ¿Qué días?
- ¿Con qué frecuencia falto? ¿Qué día es el que más se me cae?

Cómo quiero el plan
- Cuántas semanas (recomiéndame entre 4 y 6 por bloque) y qué lunes parto.
- Ejercicios que disfruto, ejercicios que no quiero hacer y si prefiero series tradicionales, superseries o circuitos.
- Movilidad de hombros, muñecas y compresión: ¿bien, a medias o me cuesta?`,

  "criterios": `CÓMO ARMAR EL PLAN
1. Lo primero del día, después del calentamiento, es la skill o el ejercicio más importante. Después la fuerza base y al final lo complementario.
2. Máximo 2 o 3 skills por bloque. Si me falta la base de una, trabaja primero esa base y dímelo.
3. Isométricos (front lever, planche, L-sit…): series de 5 a 15 segundos en una progresión que controle, sin llegar al fallo. Si no sostengo 3 segundos limpios, baja una progresión.
4. Fuerza: casi todas las series con RIR 1 a 3. Deja el fallo solo para los tests.
5. Descansos: 2 a 4 minutos en fuerza y skills; 60 a 90 segundos en lo complementario.
6. No pongas dos días seguidos de carga alta para la misma articulación, sobre todo codos, muñecas y hombros en trabajo con codos estirados.
7. Sube una sola cosa a la vez: segundos, repeticiones, series o progresión. Incluye una semana de descarga cada 3 a 5 semanas, con cerca de la mitad de las series.
8. Equilibra tirón y empuje en la semana. Usa solo el equipamiento del lugar de ese día y respeta mis minutos, contando los descansos.
9. Cada ejercicio lleva una indicación técnica concreta (posición, recorrido, tempo) y el error que debo evitar. Nada de «hazlo con buena técnica».
10. Si algo me duele, cámbialo por una variante sin dolor. Si el dolor es fuerte, lleva más de 3 meses o empeora, dime que consulte a un profesional de la salud. No diagnostiques.
11. No inventes datos míos. Si algo no lo sé, usa una opción prudente y avísame en el resumen.

RESUMEN DEL PASO 2 (corto): objetivo de cada semana, qué se entrena cada día, series semanales de tirón, empuje, skills y pierna, cómo progresa, y qué supusiste por falta de datos.`,

  "formato": `FORMATO DEL PASO 3
Responde SOLO con el JSON: sin texto antes ni después, sin comentarios y sin «…» ni «repetir semana 1». Escribe todas las semanas y todos los días completos. Si no cabe en una respuesta, avísame antes y haz un plan de menos semanas. Este es un ejemplo del formato (muestra 2 días; tú escribe 7 por semana):`,

  "ejemplo": `{
  "ficha": {
    "datos": { "nombre": "Ana", "edad": 25, "pesoKg": 62.5, "estaturaCm": 165 },
    "objetivo": {
      "tipos": ["skills", "fuerza"],
      "principal": "skills",
      "skills": [{ "id": "front-lever", "nivel": "tuck" }]
    },
    "experiencia": {
      "tiempoEntrenando": "1-2a",
      "skillsActuales": [{ "id": "handstand", "nivel": "libre-10" }]
    },
    "disponibilidad": {
      "dias": [{ "dia": "lunes", "lugar": "parque" }],
      "minutosPorSesion": 60,
      "equipamientoPorLugar": { "parque": ["barra-alta", "bandas"] },
      "bandas": [{ "color": "Verde", "resistenciaKg": 15 }]
    },
    "marcas": [
      { "id": "dominadas-max", "valor": 8, "unidad": "reps", "fecha": "2026-10-30" },
      { "id": "skill-front-lever", "nivel": "tuck", "valor": 10, "unidad": "s", "fecha": "2026-10-30" }
    ]
  },
  "programa": "Fuerza base y front lever",
  "fechaInicio": "2026-11-02",
  "manual": {
    "microciclo": {
      "aplicaDesde": 1,
      "dias": [
        { "dia": "Lunes", "carga": "media", "foco": "Tirón y front lever" },
        { "dia": "Martes", "carga": "descanso", "foco": "Descanso" }
      ]
    },
    "autorregulacion": {
      "principio": "Se ajustan las series, no la técnica.",
      "grupos": [
        {
          "titulo": "Según cómo llegues",
          "reglas": [
            { "condicion": "Dormiste menos de 5 horas", "accion": "Quita una serie a cada ejercicio" }
          ]
        }
      ]
    },
    "bandas": [
      { "id": "verde", "nombre": "Verde", "resistencia": "15 kg" }
    ],
    "registro": { "rpeSesion": true },
    "notas": ["Si aparece dolor en una articulación, detén ese ejercicio."]
  },
  "semanas": [
    {
      "semana": 1,
      "fase": "Bloque 1 · Base",
      "tipo": "carga",
      "objetivo": "Fijar la técnica y medir el punto de partida",
      "dias": [
        {
          "dia": 1,
          "nombre": "Lunes — Tirón",
          "descanso": false,
          "intensidad": "media",
          "objetivo": "Test de dominadas y front lever",
          "duracionEstimada": "60 min",
          "material": ["Barra alta", "Banda verde"],
          "calentamiento": ["Movilidad de hombros — 5 min", "Scapula pull-ups — 2 × 8"],
          "ejercicios": [
            {
              "nombre": "TEST Dominadas",
              "series": 1,
              "repeticiones": "máx",
              "descansoEntreSeries": "3 min",
              "rir": 0,
              "descripcion": "Una serie al máximo, reps limpias",
              "tecnica": "Parte con los brazos estirados y pasa la barbilla. No cuentes las reps con impulso.",
              "categoria": "fuerza-base",
              "test": { "id": "dominadas-max", "etiqueta": "S1", "unidad": "reps" }
            },
            {
              "nombre": "A1. Tuck front lever",
              "series": 4,
              "repeticiones": "8-10s",
              "descansoEntreSeries": "2 min",
              "rir": 2,
              "descripcion": "Isométrico con codos estirados",
              "tecnica": "Hombros abajo, codos estirados y cadera a la altura de los hombros.",
              "categoria": "especifico",
              "bloque": { "id": "A", "orden": 1, "modo": "alternado", "descansoEntreEjercicios": "90s" },
              "progresion": "S1: 4×8s → S2: 4×10s → S3: 5×10s",
              "cortes": ["Se doblan los codos", "Cae la cadera"],
              "banda": { "registrar": true, "permiteCombinar": false, "sugerida": "verde" }
            },
            {
              "nombre": "A2. Pike push-up",
              "series": 4,
              "repeticiones": "6-8",
              "descansoEntreSeries": "2 min",
              "rir": "1-2",
              "descripcion": "Base de empuje vertical",
              "tecnica": "Lleva la cabeza por delante de las manos. Baja en 2 segundos.",
              "categoria": "fuerza-base",
              "bloque": { "id": "A", "orden": 2, "modo": "alternado", "descansoEntreEjercicios": "90s" }
            },
            {
              "nombre": "Hollow body",
              "series": 3,
              "repeticiones": "20-30s",
              "descansoEntreSeries": "60s",
              "rir": 2,
              "descripcion": "Core en posición de gimnasia",
              "tecnica": "Zona lumbar pegada al suelo. Si se despega, flexiona las rodillas.",
              "categoria": "complementario"
            }
          ]
        },
        { "dia": 2, "nombre": "Martes", "descanso": true }
      ]
    }
  ]
}`,

  // Los id válidos se agregan solos desde la app (idsFicha en index.html).
  "ficha": `LA FICHA (VA PRIMERO EN EL JSON)
Empieza el JSON con "ficha", antes de "programa". Con ella la app completa o actualiza mi ficha de atleta.
- Escribe solo lo que sabes de mí. Lo que no sepas, omítelo: no inventes ni pongas null.
- "experiencia.skillsActuales": las skills que ya logro, con mi nivel de hoy. "objetivo.skills": las que quiero lograr (máximo 3, en orden de prioridad), también con mi nivel de hoy.
- "disponibilidad.dias": todos los días que entreno, cada uno con su lugar.
- "marcas": mis máximos, cada uno con "id", "valor", "unidad" ("reps" o "s") y la "fecha" real en que lo hice. Ids: dominadas-max, fondos-max, flexiones-max, pike-max, mu-max, sentadillas-max (reps), hollow-max y lsit-max (s). Para una skill usa "skill-" y su id, más "nivel". Si no sé la fecha exacta, pregúntame. No pongas marcas estimadas.
- No incluyas datos de salud en "ficha".
- Usa estos valores tal cual:`,

  "reglas": `REGLAS DEL JSON
1. Cada semana trae 7 días seguidos, de lunes a domingo, incluidos los de descanso ("descanso": true, sin ejercicios). "fechaInicio" (AAAA-MM-DD) es el lunes de la semana 1.
2. "semana" y "dia" son números enteros. "series" es un entero, o null si no hay series fijas.
3. Obligatorios en cada ejercicio: "nombre", "series", "repeticiones" y "descansoEntreSeries". Incluye siempre también "rir", "descripcion" (menos de 70 caracteres), "tecnica" y "categoria".
4. "repeticiones" es texto: "8-10", "30s", "6-8 por lado" o "máx". Con "s" la app anota segundos; con "por lado", cada lado.
5. "descansoEntreSeries" lleva unidad: "90s", "2 min", o "-" si no hay descanso.
6. "rir" es un número, un rango entre comillas ("1-2") o null.
7. "intensidad" en cada día de entrenamiento: "alta", "media" o "baja". Los días de test, descarga y técnica son "media" o "baja". Si el día es de pierna y core, agrega "tipo": "pierna-core".
8. "tipo" de semana: "carga", "descarga", "test", "realizacion", "taper", "competencia" o "transicion".
9. "categoria": "especifico", "fuerza-base" o "complementario". Todo en minúsculas y sin tildes.
10. "bloque" solo para superseries ("superserie"), ejercicios alternados ("alternado") o circuitos ("circuito"). Los del mismo bloque van seguidos y con el mismo "id".
11. "test" solo en ejercicios de test: el mismo "id" cada vez que se repite ese test y "etiqueta" con la semana ("S1", "S5").
12. "banda" solo si se usa una; su "sugerida" debe existir en "manual.bandas". Si no hay bandas, omite las dos cosas.
13. Si un ejercicio va con metrónomo, agrega "metronomo": { "bpm": 60, "subida": 1, "bajada": 1 }. Para calcular las repeticiones desde un test suma "porcentaje", "testRef" (el "id" del test) y "etiquetaRef" (su etiqueta).
14. Comillas dobles, números y true/false sin comillas, sin comas finales. Antes de responder, revisa que el JSON sea válido y que cada semana tenga 7 días.
15. El orden es: "ficha", "programa", "fechaInicio", "manual" y "semanas".`,

  "ajuste": `Terminé un bloque del plan que hiciste para la app «Mi Rutina» y quiero que prepares el siguiente.

Te pego abajo mi registro (columnas: fecha, semana, día, nombre del día, ejercicio, series, repeticiones, descanso y RIR del plan, completado, repeticiones reales, RIR real, notas, banda, RPE de la sesión y motivo sin completar).

1. Dime en pocas líneas qué subió, qué se estancó y qué no completé, con números de mi registro. No saques conclusiones de un solo día.
2. Compara el RIR del plan con el RIR real. Si me sobraron 2 o más repeticiones en dos sesiones seguidas, sube ese ejercicio; si llegué antes al fallo o anoté dolor, bájalo o cámbialo.
3. Pregúntame lo que falte: dolores nuevos, cambios de horario, sueño y si mantengo el objetivo.
4. Muéstrame un resumen del bloque nuevo y espera mi «dale».
5. Entrega SOLO el JSON completo, con el mismo formato del plan anterior y la nueva "fechaInicio". Usa los mismos "id" en los tests para poder comparar.
6. Empieza el JSON con "ficha" y pon lo nuevo: las skills que desbloqueé o en las que subí de nivel, y mis nuevos máximos en "marcas", con la fecha del registro en que los hice.

MI REGISTRO:
`
};
